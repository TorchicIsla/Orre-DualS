package net.pokemonxdpc.port;

import java.nio.charset.StandardCharsets;

/**
 * Pokédex entries (text, category, height, weight) read from the player's own Gen 3 ROM (Emerald, Ruby, Sapphire, FireRed or
 * LeafGreen), for the companion's
 * ENTRY tab, and the Emerald extras: where each Pokémon is found in Emerald (wild encounter tables + map names), its egg
 * moves and move tutors (with the moves' names, types and power), and the ribbon descriptions. Nothing from the ROM is shipped: the player picks their ROM, this reads it once and writes entries.js into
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
        final String game = gameOf(code);
        if (game == null) {
            throw new IllegalArgumentException(title.trim().isEmpty() ? "That file isn't a GBA ROM." : "That ROM is " + title.trim() + ", not a Gen 3 Pokémon game.");
        }
        if (code.charAt(3) == 'J') throw new IllegalArgumentException("Japanese " + game + " isn't supported yet (its text is stored differently).");
        final boolean emerald = game.equals("Emerald"), twoPages = game.equals("Ruby") || game.equals("Sapphire");
        final int size = emerald ? 0x20 : 0x24; // Ruby, Sapphire, FireRed and LeafGreen keep a second text pointer in each record
        int table = find(rom, size);
        if (table < 0) throw new IllegalArgumentException("The Pokédex wasn't found in this ROM (is it changed by a hack?).");
        StringBuilder js = new StringBuilder(220_000);
        js.append("window.XDEntries&&XDEntries({\"game\":\"").append(game).append("\",\"lang\":\"").append(code.charAt(3)).append("\",\"e\":{");
        for (int n = 1; n <= COUNT; n++) {
            int at = table + n * size;
            String cat = text(rom, at, 12);
            int h = u16(rom, at + 12), w = u16(rom, at + 14);
            String body = text(rom, ptr(rom, at + 16), 400);
            if (twoPages) { // Ruby and Sapphire split each entry over two pages
                String more = text(rom, ptr(rom, at + 20), 400);
                if (!more.isEmpty()) body = body.isEmpty() ? more : body + " " + more;
            }
            if (n > 1) js.append(',');
            js.append('"').append(n).append("\":[").append(json(cat)).append(',').append(h).append(',').append(w).append(',').append(json(body)).append(']');
        }
        js.append('}');
        if (!emerald) return js.append("});\n").toString(); // where-found, egg moves, tutors and ribbons come from Emerald only
        try {
            extras(rom, js);
        } catch (RuntimeException e) {
            js.append(",\"extrasError\":").append(json(String.valueOf(e.getMessage()))); // the entries still work
        }
        return js.append("});\n").toString();
    }

    /* ---- the Emerald extras; each table is found by its contents (no fixed addresses) ---- */

    private static int u32(byte[] d, int at) { return (d[at] & 0xFF) | (d[at + 1] & 0xFF) << 8 | (d[at + 2] & 0xFF) << 16 | (d[at + 3] & 0xFF) << 24; }

    /** gBattleMoves: 12-byte records; Pound 40/Normal/100/35, Karate Chop 50/Fighting/100/25, Tackle 35/../95/35 */
    static int findBattleMoves(byte[] d) {
        for (int b = 0; b + 12 * 360 < d.length; b += 4) {
            int p = b + 12, k = b + 24, t = b + 33 * 12;
            if ((d[p + 1] & 0xFF) == 40 && d[p + 2] == 0 && (d[p + 3] & 0xFF) == 100 && d[p + 4] == 35 && (d[k + 1] & 0xFF) == 50 && d[k + 2] == 1
                    && (d[k + 3] & 0xFF) == 100 && d[k + 4] == 25 && d[t + 1] == 35 && (d[t + 3] & 0xFF) == 95) return b;
        }
        return -1;
    }

    /** gMoveNames: 355 names of 13 bytes, each ended by 0xFF and made of text */
    static int findMoveNames(byte[] d) {
        for (int b = 0; b + 13 * 355 < d.length; b++) {
            boolean ok = true;
            for (int n = 1; n < 355 && ok; n++) {
                int at = b + 13 * n, end = -1;
                for (int i = 0; i < 13; i++) if ((d[at + i] & 0xFF) == 0xFF) { end = i; break; }
                if (end < 2) { ok = false; break; }
                for (int i = 0; i < end && ok; i++) if (CH[d[at + i] & 0xFF] == null) ok = false;
                for (int i = end + 1; i < 13 && ok; i++) if (d[at + i] != 0 && (d[at + i] & 0xFF) != 0xFF) ok = false;
            }
            if (ok) return b;
        }
        return -1;
    }

    /** species (game order) -> National Dex number: starts 1,2,3 and has Treecko (species 277) at 252 */
    static int findNational(byte[] d) {
        for (int b = 0; b + 2 * 412 < d.length; b += 2)
            if (u16(d, b) == 1 && u16(d, b + 2) == 2 && u16(d, b + 4) == 3 && u16(d, b + 2 * 250) == 251 && u16(d, b + 2 * 276) == 252) return b;
        return -1;
    }

    /** gEggMoves: species + 20000, its moves, the next species; Bulbasaur (20001) then Charmander (20004) */
    static int findEggMoves(byte[] d) {
        for (int b = 0; b + 40 < d.length; b += 2) {
            if (u16(d, b) != 20001) continue;
            for (int k = 1; k < 12; k++) if (u16(d, b + 2 * k) == 20004) return b;
        }
        return -1;
    }

    /** gTutorMoves (30 moves: Mega Punch, Swords Dance, Mega Kick, Body Slam, Double-Edge, ...), the learnsets follow */
    static int findTutors(byte[] d) {
        for (int b = 0; b + 60 + 4 * 412 < d.length; b += 2)
            if (u16(d, b) == 5 && u16(d, b + 2) == 14 && u16(d, b + 4) == 25 && u16(d, b + 6) == 34 && u16(d, b + 8) == 38 && u32(d, b + 60) == 0) return b;
        return -1;
    }

    private static boolean infoOk(byte[] d, int p, int n) {
        if (p < 0 || p + 8 > d.length || (d[p] & 0xFF) > 100) return false;
        int m = ptr(d, p + 4);
        if (m < 0 || m + 4 * n > d.length) return false;
        for (int k = 0; k < n; k++) {
            int lo = d[m + 4 * k] & 0xFF, hi = d[m + 4 * k + 1] & 0xFF, sp = u16(d, m + 4 * k + 2);
            if (lo < 1 || lo > 100 || hi < lo || hi > 100 || sp < 1 || sp > 411) return false;
        }
        return true;
    }

    static final int[] SLOTS = {12, 5, 5, 10};

    private static boolean headerOk(byte[] d, int a) {
        if (d[a + 2] != 0 || d[a + 3] != 0) return false;
        boolean any = false;
        for (int k = 0; k < 4; k++) {
            if (u32(d, a + 4 + 4 * k) == 0) continue;
            any = true;
            if (!infoOk(d, ptr(d, a + 4 + 4 * k), SLOTS[k])) return false;
        }
        return any;
    }

    /** gWildMonHeaders: map group, map number, then land / water / rock smash / fishing tables; ends with group 0xFF */
    static int findWild(byte[] d) {
        for (int b = 0; b + 20 * 130 < d.length; b += 4) {
            boolean ok = true;
            for (int k = 0; k < 40 && ok; k++) ok = headerOk(d, b + 20 * k);
            if (ok) return b;
        }
        return -1;
    }

    private static boolean mapHeaderOk(byte[] d, int h) { return h >= 0 && h + 0x20 < d.length && ptr(d, h) >= 0 && (d[h + 0x14] & 0xFF) < 0xD5; }

    /** gMapGroups: 34 groups, each a list of map headers (byte 0x14: the region map section) */
    static int findMapGroups(byte[] d) {
        for (int b = 0; b + 4 * 34 < d.length; b += 4) {
            boolean ok = true;
            for (int g = 0; g < 34 && ok; g++) {
                int p = ptr(d, b + 4 * g);
                ok = p >= 0 && p + 8 < d.length && mapHeaderOk(d, ptr(d, p)) && mapHeaderOk(d, ptr(d, p + 4));
            }
            if (ok) return b;
        }
        return -1;
    }

    /** gRegionMapEntries: x, y, width, height, name, for each region map section */
    static int findRegionMap(byte[] d) {
        for (int b = 0; b + 8 * 213 < d.length; b += 4) {
            boolean ok = true;
            for (int k = 0; k < 60 && ok; k++) {
                int e = b + 8 * k;
                ok = (d[e] & 0xFF) < 30 && (d[e + 1] & 0xFF) < 20 && d[e + 2] >= 1 && d[e + 2] <= 8 && d[e + 3] >= 1 && d[e + 3] <= 8 && ptr(d, e + 4) >= 0;
            }
            if (ok) return b;
        }
        return -1;
    }

    /** the ribbon descriptions: 25 pairs of lines; the four contest ranks repeat the same lines for each contest */
    static int findRibbons(byte[] d) {
        for (int b = 0; b + 8 * 25 < d.length; b += 4) {
            if (ptr(d, b) < 0 || ptr(d, b + 4) < 0) continue;
            boolean ok = true;
            for (int k = 1; k <= 4 && ok; k++) {
                int e = b + 8 * k;
                ok = ptr(d, e) >= 0 && u32(d, e) == u32(d, b + 8) && ptr(d, e + 4) >= 0;
                for (int c = 1; c < 5 && ok; c++) ok = u32(d, e + 4) == u32(d, e + 4 + 32 * c) && u32(d, e) != u32(d, e + 32 * c);
            }
            if (ok && ptr(d, b + 8 * 24) >= 0) return b;
        }
        return -1;
    }

    static final String[] METHOD = {"walking", "surfing", "rock smash", "old rod", "good rod", "super rod"};
    static final int[][] ODDS = {{20, 20, 10, 10, 10, 10, 5, 5, 4, 4, 1, 1}, {60, 30, 5, 4, 1}, {60, 30, 5, 4, 1}, {70, 30, 60, 20, 20, 40, 40, 15, 4, 1}};

    private static void extras(byte[] d, StringBuilder js) {
        int nat = findNational(d), bm = findBattleMoves(d), mn = findMoveNames(d);
        if (nat < 0 || bm < 0 || mn < 0) throw new IllegalStateException("the move or Pokémon tables weren't found");
        java.util.function.IntUnaryOperator natOf = sp -> sp >= 1 && sp <= 411 ? u16(d, nat + 2 * (sp - 1)) : 0;
        java.util.TreeSet<Integer> used = new java.util.TreeSet<>();
        /* egg moves */
        java.util.Map<Integer, java.util.List<Integer>> egg = new java.util.TreeMap<>();
        int em = findEggMoves(d);
        if (em >= 0) {
            java.util.List<Integer> cur = null;
            for (int a = em; a + 2 <= d.length; a += 2) {
                int v = u16(d, a);
                if (v == 0xFFFF) break;
                if (v > 20000) {
                    int n = natOf.applyAsInt(v - 20000);
                    cur = n >= 1 && n <= COUNT ? egg.computeIfAbsent(n, x -> new java.util.ArrayList<>()) : null;
                } else if (cur != null && v > 0 && v < 355) {
                    cur.add(v);
                    used.add(v);
                }
                if (a - em > 0x2000) break;
            }
        }
        /* move tutors */
        java.util.Map<Integer, java.util.List<Integer>> tut = new java.util.TreeMap<>();
        int tm = findTutors(d);
        if (tm >= 0) {
            for (int sp = 1; sp <= 411; sp++) {
                int bits = u32(d, tm + 60 + 4 * sp), n = natOf.applyAsInt(sp);
                if (bits == 0 || n < 1 || n > COUNT) continue;
                java.util.List<Integer> l = tut.computeIfAbsent(n, x -> new java.util.ArrayList<>());
                for (int k = 0; k < 30; k++) if ((bits >> k & 1) != 0) { int mv = u16(d, tm + 2 * k); l.add(mv); used.add(mv); }
            }
        }
        /* wild Pokémon by place: [place, method, lowest level, highest level, % of encounters] */
        java.util.Map<Integer, java.util.LinkedHashMap<String, int[]>> wild = new java.util.TreeMap<>();
        int wh = findWild(d), mg = findMapGroups(d), rm = findRegionMap(d);
        if (wh >= 0 && mg >= 0 && rm >= 0) {
            for (int k = 0; k < 400; k++) {
                int a = wh + 20 * k, g = d[a] & 0xFF, num = d[a + 1] & 0xFF;
                if (g == 0xFF) break;
                int groupList = ptr(d, mg + 4 * g), mh = groupList >= 0 ? ptr(d, groupList + 4 * num) : -1;
                int sec = mh >= 0 ? d[mh + 0x14] & 0xFF : 0xFF;
                String place = sec < 0xD5 ? text(d, ptr(d, rm + 8 * sec + 4), 20) : "";
                if (place.isEmpty()) continue;
                for (int t = 0; t < 4; t++) {
                    int info = u32(d, a + 4 + 4 * t) != 0 ? ptr(d, a + 4 + 4 * t) : -1;
                    if (info < 0) continue;
                    int mons = ptr(d, info + 4);
                    for (int s = 0; s < SLOTS[t]; s++) {
                        int lo = d[mons + 4 * s] & 0xFF, hi = d[mons + 4 * s + 1] & 0xFF, n = natOf.applyAsInt(u16(d, mons + 4 * s + 2));
                        if (n < 1 || n > COUNT) continue;
                        int method = t < 3 ? t : 3 + (s < 2 ? 0 : s < 5 ? 1 : 2);
                        String key = place + "|" + method;
                        int[] r = wild.computeIfAbsent(n, x -> new java.util.LinkedHashMap<>()).computeIfAbsent(key, x -> new int[] {lo, hi, 0, -1, 0});
                        r[0] = Math.min(r[0], lo);
                        r[1] = Math.max(r[1], hi);
                        r[2] += ODDS[t][s];
                        if (r[3] != k) { r[3] = k; r[4]++; } // one more map of this place with this method
                    }
                }
            }
        }
        /* the moves used above: name, type (0-17, the games' order), power, accuracy */
        js.append(",\"mv\":{");
        boolean first = true;
        for (int mv : used) {
            int r = bm + 12 * mv;
            js.append(first ? "" : ",").append('"').append(mv).append("\":[").append(json(text(d, mn + 13 * mv, 13))).append(',').append(d[r + 2] & 0xFF)
              .append(',').append(d[r + 1] & 0xFF).append(',').append(d[r + 3] & 0xFF).append(']');
            first = false;
        }
        js.append("},\"egg\":").append(lists(egg)).append(",\"tut\":").append(lists(tut)).append(",\"wild\":{");
        first = true;
        for (java.util.Map.Entry<Integer, java.util.LinkedHashMap<String, int[]>> e : wild.entrySet()) {
            js.append(first ? "" : ",").append('"').append(e.getKey()).append("\":[");
            boolean f2 = true;
            for (java.util.Map.Entry<String, int[]> w : e.getValue().entrySet()) {
                String[] pm = w.getKey().split("\\|");
                int[] r = w.getValue();
                int pct = Math.round((float) r[2] / Math.max(1, r[4])); // a place with several maps (floors, rooms): their average
                js.append(f2 ? "" : ",").append('[').append(json(pm[0])).append(',').append(json(METHOD[Integer.parseInt(pm[1])])).append(',')
                  .append(r[0]).append(',').append(r[1]).append(',').append(pct).append(']');
                f2 = false;
            }
            js.append(']');
            first = false;
        }
        js.append('}');
        /* ribbon descriptions: 0 champion, 1-20 contests (cool, beauty, cute, smart, tough; normal-master), 21 LV50, 22 open level, 23 artist, 24 effort */
        int rb = findRibbons(d);
        if (rb >= 0) {
            js.append(",\"rib\":[");
            for (int k = 0; k < 25; k++)
                js.append(k > 0 ? "," : "").append('[').append(json(text(d, ptr(d, rb + 8 * k), 40))).append(',').append(json(text(d, ptr(d, rb + 8 * k + 4), 40))).append(']');
            js.append(']');
        }
    }

    private static String lists(java.util.Map<Integer, java.util.List<Integer>> m) {
        StringBuilder o = new StringBuilder("{");
        for (java.util.Map.Entry<Integer, java.util.List<Integer>> e : m.entrySet()) {
            if (o.length() > 1) o.append(',');
            o.append('"').append(e.getKey()).append("\":").append(e.getValue().toString().replace(" ", ""));
        }
        return o.append('}').toString();
    }

    /** the game a GBA game code is, or null: Emerald BPE, Ruby AXV, Sapphire AXP, FireRed BPR, LeafGreen BPG */
    static String gameOf(String code) {
        if (code == null || code.length() < 4) return null;
        switch (code.substring(0, 3)) {
            case "BPE": return "Emerald";
            case "AXV": return "Ruby";
            case "AXP": return "Sapphire";
            case "BPR": return "FireRed";
            case "BPG": return "LeafGreen";
            default: return null;
        }
    }

    static int find(byte[] rom) { return find(rom, 0x20); }

    static int find(byte[] rom, int size) {
        for (int base = 0; base + (COUNT + 1) * size <= rom.length; base += 4) {
            int b = base + size, p = base + 25 * size;
            if (u16(rom, b + 12) != 7 || u16(rom, b + 14) != 69 || u16(rom, p + 12) != 4 || u16(rom, p + 14) != 60) continue;
            if (ptr(rom, b + 16) < 0 || ptr(rom, p + 16) < 0 || ptr(rom, base + COUNT * size + 16) < 0) continue;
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
