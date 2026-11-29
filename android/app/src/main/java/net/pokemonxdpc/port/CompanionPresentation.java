package net.pokemonxdpc.port;

import android.annotation.SuppressLint;
import android.app.Presentation;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** The bottom-screen companion: one WebView showing companion.html from the game's overlay folder. */
final class CompanionPresentation extends Presentation {
    private final String url;
    private final java.io.File folder;
    private WebView web;

    CompanionPresentation(Context outer, Display display, String url, java.io.File folder) {
        super(outer, display);
        this.url = url;
        this.folder = folder;
    }

    /** window.XDNative in the page: tells the game which Pokemon's 3D models to draw next (companion_want.txt). */
    final class Bridge {
        @JavascriptInterface
        public void want(String rows) {
            if (rows == null || rows.length() > 4000 || !rows.matches("[0-9,]*")) return;
            java.io.File tmp = new java.io.File(folder, "companion_want.txt.part");
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(tmp)) {
                out.write(rows.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            } catch (Exception e) {
                return;
            }
            tmp.renameTo(new java.io.File(folder, "companion_want.txt"));
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        if (w != null) {
            // Touch works on the bottom screen, but the controller's buttons keep going to the game on the top screen.
            w.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            w.setBackgroundDrawableResource(android.R.color.black);
        }
        web = new WebView(getContext());
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowFileAccessFromFileURLs(true);      // party.js, ui/, font/ and faces/ beside the page
        s.setAllowUniversalAccessFromFileURLs(true); // the game's letters (font/*.ttf) load as file:// fonts
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "XDNative");
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        setContentView(web);
        web.loadUrl(url);
    }

    @Override
    public void dismiss() {
        if (web != null) { web.stopLoading(); web.destroy(); web = null; }
        super.dismiss();
    }
}
