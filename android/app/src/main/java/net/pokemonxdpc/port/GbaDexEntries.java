package net.pokemonxdpc.port;

import java.nio.charset.StandardCharsets;

/**
 * Pokédex entries (text, category, height, weight) read from the player's own Pokémon Emerald ROM, for the companion's
 * ENTRY tab. Nothing from the ROM is shipped: the player picks their ROM, this reads it once and writes entries.js into
 * the companion folder.
 *
 * Emerald keeps one 0x20-byte record per National Dex number (decomp: struct PokedexEntry): category name (12 bytes),
 * height in decimetres (u16), weight in hectograms (u16), a pointer to the entry text, then sizes for the size screen.
 * The table is found by two records' heights and weights (Bulbasaur 7/69, Pikachu 4/60), so it works for every
 * Western-language Emerald without known addresses.
 */
final class GbaDexEntries {
    private GbaDexEntries() { }

    static final int COUNT = 386;

    /** entries.js for the page, or throws with a message the player can read. */
    static String read(byte[] rom) {
        if (rom == null || rom.length < 0x400000 || rom.length > 0x2000000) throw new IllegalArgumentException("That file isn't a GBA ROM.");
        String title = new String(rom, 0xA0, 12, StandardCharsets.US_ASCII);
        String code = new String(rom, 0xAC, 4, StandardCharsets.US_ASCII);
        if (!code.startsWith("BPE")) {
            throw new IllegalArgumentException(title.trim().isEmpty() ? "That file isn't a GBA ROM." : "That ROM is " + title.trim() + ", not Pokémon Emerald.");
        }
        if (code.charAt(3) == 'J') throw new IllegalArgumentException("The Japanese Emerald isn't supported yet (its text is stored differently).");
        int table = find(rom);
        if (table < 0) throw new IllegalArgumentException("The Pokédex wasn't found in this ROM (is it changed by a hack?).");
        StringBuilder js = new StringBuilder(220_000);
        js.append("window.XDEntries&&XDEntries({\"game\":\"Emerald\",\"lang\":\"").append(code.charAt(3)).append("\",\"e\":{");
        for (int n = 1; n <= COUNT; n++) {
            int at = table + n * 0x20;
            String cat = text(rom, at, 12);
            int h = u16(rom, at + 12), w = u16(rom, at + 14);
            String body = text(rom, ptr(rom, at + 16), 400);
            if (n > 1) js.append(',');
            js.append('"').append(n).append("\":[").append(json(cat)).append(',').append(h).append(',').append(w).append(',').append(json(body)).append(']');
        }
        return js.append("}});\n").toString();
    }

    static int find(byte[] rom) {
        for (int base = 0; base + (COUNT + 1) * 0x20 <= rom.length; base += 4) {
            int b = base + 0x20, p = base + 25 * 0x20;
            if (u16(rom, b + 12) != 7 || u16(rom, b + 14) != 69 || u16(rom, p + 12) != 4 || u16(rom, p + 14) != 60) continue;
            if (ptr(rom, b + 16) < 0 || ptr(rom, p + 16) < 0 || ptr(rom, base + COUNT * 0x20 + 16) < 0) continue;
            return base;
        }
        return -1;
    }

    private static int u16(byte[] d, int at) { return (d[at] & 0xFF) | (d[at + 1] & 0xFF) << 8; }

    /** a ROM pointer (0x08xxxxxx) as a file offset, or -1 */
    private static int ptr(byte[] d, int at) {
        long v = (d[at] & 0xFFL) | (d[at + 1] & 0xFFL) << 8 | (d[at + 2] & 0xFFL) << 16 | (d[at + 3] & 0xFFL) << 24;
        long off = v - 0x08000000L;
        return off >= 0 && off < d.length ? (int) off : -1;
    }

    /* the Western Gen 3 character set (decomp: charmap.txt); line breaks and prompts become spaces */
    private static final String[] CH = new String[256];
    static {
        String low = " ÀÁÂÇÈÉÊËÌ\u0000ÎÏÒÓÔŒÙÚÛÑßàá\u0000çèéêëì\u0000îïòóôœùúûñºª\u0000&+";
        for (int i = 0; i < low.length(); i++) if (low.charAt(i) != 0) CH[i] = String.valueOf(low.charAt(i));
        CH[0x34] = "Lv"; CH[0x35] = "="; CH[0x36] = ";"; CH[0x51] = "¿"; CH[0x52] = "¡"; CH[0x5A] = "Í"; CH[0x5B] = "%";
        CH[0x5C] = "("; CH[0x5D] = ")"; CH[0x68] = "â"; CH[0x6F] = "í"; CH[0x85] = "<"; CH[0x86] = ">";
        for (int i = 0; i < 10; i++) CH[0xA1 + i] = String.valueOf((char) ('0' + i));
        String mid = "!?.-·…“”‘’♂♀$,×/";
        for (int i = 0; i < mid.length(); i++) CH[0xAB + i] = String.valueOf(mid.charAt(i));
        for (int i = 0; i < 26; i++) { CH[0xBB + i] = String.valueOf((char) ('A' + i)); CH[0xD5 + i] = String.valueOf((char) ('a' + i)); }
        CH[0xEF] = "▶"; CH[0xF0] = ":"; CH[0xF1] = "Ä"; CH[0xF2] = "Ö"; CH[0xF3] = "Ü"; CH[0xF4] = "ä"; CH[0xF5] = "ö"; CH[0xF6] = "ü";
        CH[0xFA] = " "; CH[0xFB] = " "; CH[0xFE] = " ";
    }

    static String text(byte[] d, int at, int max) {
        if (at < 0) return "";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < max && at + i < d.length; i++) {
            int c = d[at + i] & 0xFF;
            if (c == 0xFF) break;
            if (c == 0xFC || c == 0xFD) { i++; continue; } // a control code with one argument (colours, names): skipped
            String t = CH[c];
            if (t != null) s.append(t);
        }
        return s.toString().replaceAll(" {2,}", " ").trim();
    }

    private static String json(String s) {
        StringBuilder o = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\\') o.append('\\').append(c);
            else if (c == '<') o.append("\\u003c");
            else if (c >= 0x20) o.append(c);
        }
        return o.append('"').toString();
    }
}
