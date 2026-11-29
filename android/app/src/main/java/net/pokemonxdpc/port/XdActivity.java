package net.pokemonxdpc.port;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.system.Os;
import android.util.Log;
import android.view.Display;

import dev.encounter.borealis.BorealisActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * The game's activity (dual-screen fork). The game itself runs on this activity's screen (the Thor's top screen);
 * when the device has a second screen, the companion (companion/index.html) is shown there in a {@link CompanionPresentation}.
 *
 * Data: the game's stream overlay writer (games/xd/src/stream_overlay.cpp) runs while XD_COMPANION=1 and tells us its folder
 * in XD_COMPANION_DIR. The page is copied into that folder, so party.js, ui/, font/ and faces/ (made from the player's disc)
 * sit next to it, exactly as for the PC drop-in.
 */
public final class XdActivity extends BorealisActivity implements DisplayManager.DisplayListener {
    private static final String TAG = "XDcompanion";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private DisplayManager displays;
    private CompanionPresentation companion;
    private boolean pageCopied;

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            update();
            handler.postDelayed(this, companion == null ? 500 : 3000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        displays = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        try {
            if (secondDisplay() != null) {
                Os.setenv("XD_COMPANION", "1", true);
                Os.setenv("XD_STREAM_OVERLAY_MOVING", "0", true); // moving pictures start a second program: not on a phone
            }
        } catch (Exception e) {
            Log.w(TAG, "setenv failed", e);
        }
        super.onCreate(savedInstanceState);
        displays.registerDisplayListener(this, handler);
        handler.post(poll);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(poll);
        if (displays != null) displays.unregisterDisplayListener(this);
        hide();
        super.onDestroy();
    }

    /** The first screen that is not this activity's own: the Thor's bottom screen. */
    private Display secondDisplay() {
        Display own = getWindowManager().getDefaultDisplay();
        Display[] pres = displays.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
        for (Display d : pres) if (d.getDisplayId() != own.getDisplayId()) return d;
        for (Display d : displays.getDisplays()) if (d.getDisplayId() != own.getDisplayId()) return d;
        return null;
    }

    private void update() {
        String dir = null;
        try { dir = Os.getenv("XD_COMPANION_DIR"); } catch (Exception ignored) { }
        Display d = secondDisplay();
        if (dir == null || d == null || isFinishing()) { if (d == null) hide(); return; }
        if (!pageCopied) pageCopied = copyPage(new File(dir, "companion.html"));
        if (companion != null && companion.getDisplay().getDisplayId() != d.getDisplayId()) hide();
        if (companion == null && pageCopied) {
            try {
                companion = new CompanionPresentation(this, d, "file://" + new File(dir, "companion.html").getAbsolutePath(), new File(dir));
                companion.show();
                Log.i(TAG, "companion on display " + d.getDisplayId() + " (" + d.getName() + ")");
            } catch (Exception e) {
                Log.e(TAG, "companion could not open on display " + d.getDisplayId(), e);
                companion = null;
            }
        }
    }

    private void hide() {
        if (companion != null) {
            try { companion.dismiss(); } catch (Exception ignored) { }
            companion = null;
        }
    }

    /** assets/companion/index.html -> <overlay folder>/companion.html (every start, so a new APK brings its new page). */
    private boolean copyPage(File to) {
        try (InputStream in = getAssets().open("companion/index.html"); OutputStream out = new FileOutputStream(to)) {
            byte[] buf = new byte[16384];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "copying the companion page failed", e);
            return false;
        }
    }

    @Override public void onDisplayAdded(int displayId) { update(); }
    @Override public void onDisplayRemoved(int displayId) { update(); }
    @Override public void onDisplayChanged(int displayId) { }
}
