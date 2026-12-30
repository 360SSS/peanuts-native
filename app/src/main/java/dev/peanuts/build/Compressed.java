package dev.peanuts.build;

import java.io.File;
import java.util.Locale;

/**
 * Compressed game files, .nsz and .xcz (issue #149): what the build says about them. The importer (engine/peanuts/import, nx_ncz.c) does the work: it unpacks a
 * solid file into a temporary file beside the .nup and checks every compressed NCA against its SHA-256 before it writes, reporting those as the steps
 * "unpack/&lt;file&gt;" and "check/&lt;file&gt;" ahead of the writer's own. Plain Java (JVM-tested: tests/test_compressed.py).
 */
public final class Compressed {
    private Compressed() {}

    /** An .nsz or .xcz file: imported like an .nsp or .xci, rebuilt and checked on the way */
    public static boolean is(File f) {
        if (f == null) return false;
        String n = f.getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".nsz") || n.endsWith(".xcz");
    }

    /** The type in the game sheet's words: "NSZ", "XCZ", "XCI", or "" for an NSP */
    public static String kind(File f) {
        String n = f == null ? "" : f.getName().toLowerCase(Locale.ROOT);
        return n.endsWith(".nsz") ? "NSZ" : n.endsWith(".xcz") ? "XCZ" : n.endsWith(".xci") ? "XCI" : "";
    }

    static boolean prep(String step) { return step != null && (step.startsWith("unpack/") || step.startsWith("check/")); }

    /**
     * The card's detail for an importer step: "Unpacking Game.nsz: 37 %", "Checking Game.xcz: 12 %", "正在读取游戏文件" (probe), else "Importing the game
     * files: 25 %". The writer's own steps (base/romfs, update/&lt;v&gt;/exefs, addon/&lt;id&gt;/romfs, toc) take turns as it writes, so they share one sentence
     */
    public static String stepText(String step, long done, long total) {
        String pct = total > 0 ? String.format(Locale.ROOT, ": %d %%", Math.min(100, done * 100 / total)) : "";
        if (step != null && step.startsWith("unpack/")) return "Unpacking " + step.substring(7) + pct;
        if (step != null && step.startsWith("check/")) return "Checking " + step.substring(6) + pct;
        if ("probe".equals(step)) return "正在读取游戏文件" + pct;
        return "正在导入游戏文件" + pct;
    }

    /**
     * Where the import is on the bar (0 to end - 1): unpacking and checking first, in proportion to their bytes against the .nup's (nupBytes, the probe's
     * size; 0 unknown: they then take a third), then the writer. The writer's own done/total count only its bytes, so the two parts never meet in the middle.
     */
    public static int percent(String step, long done, long total, long prepBytes, long nupBytes, int end) {
        int last = end - 1;
        int share = prepBytes <= 0 ? 0 : nupBytes <= 0 ? last / 3 : (int) Math.min(last - 1, Math.max(1, last * prepBytes / (prepBytes + nupBytes)));
        long frac = total > 0 ? Math.max(0, Math.min(total, done)) : 0, of = Math.max(1, total);
        if (prep(step)) return (int) (share * frac / of);
        if ("probe".equals(step)) return 0;   // before anything: the bar starts at its start
        if (total <= 0) return share;
        return share + (int) ((last - share) * frac / of);
    }

    /** What the importer's messages about a game file whose bytes do not match its own checksums say after the file and its part (nx_verify.c, nximport.c) */
    static final String DAMAGED = " is damaged: ";

    /**
     * An importer error about a compressed file, or about a game file that was cut off, is damaged or is no dump at all, in a player's words (what did not finish, that nothing
     * changed when unchanged, what to do), or null when it is not one. The importer's own message goes to the log as it is.
     */
    public static String failure(String message, String name, boolean unchanged) {
        if (message == null) return null;
        String m = message.toLowerCase(Locale.ROOT), file = fileIn(message);
        String game = name == null || name.isEmpty() ? "游戏本体" : name, same = unchanged ? " 未做任何更改。" : "";
        // any game file shorter than the contents its own table lists (nx_nca.c): Retry cannot help, a new copy does (issues #488, #674)
        if (m.contains("lies outside its file"))
            return fileIn(message, "A game file") + " is cut off, so " + game + " was not imported." + same
                    + " 该文件比其自身内容所述的要短，因此没有复制或下载完整。请重新复制该文件，然后重新构建游戏。";
        // #1524: a file that does not begin as a dump does (nx_nca.c: no PFS0, XCI or NCA header, "<path>: not an NSP, XCI or NCA"): the same file
        // stops the same way at every Retry, and the card said only "Tap Retry". The importer names the file by its path; the card by its name
        if (m.contains(": not an nsp, xci or nca")) {
            return fileIn(message, "A game file") + " is not a game dump the app can read, so " + game + " was not imported." + same
                    + " 它的开头与 NSP、XCI 或 NCA 文件不同：它可能是另一个同名的文件，或是尚未下载完成的文件。"
                    + " 请从你自己的转储中重新复制该文件，然后重新构建游戏。";
        }
        // #1662, #2559, #2682: an NCA with a rights id whose ticket the file does not have (nx_nca.c, nx_direct.c): the same file stops the same way at
        // every Retry, and only a dump with its ticket helps. A personalized one is the console's own, which no other device can use
        if (m.contains("personalized"))
            return fileIn(message, "A game file") + " has a ticket that works only on the console it was made for, so " + game + " was not imported." + same
                    + " 请用 common ticket 从你的主机重新转储该文件，然后重新构建游戏。";
        if (m.contains("no ticket for its rights id"))
            return fileIn(message, "A game file") + " has no ticket in it, so " + game + " was not imported." + same
                    + " 应用需要 ticket 才能读取游戏数据，而制作该文件时遗漏了它。请从你的主机重新转储该文件，并带上其"
                    + " ticket, then build the game again.";
        boolean compressed = m.contains(".ncz") || m.contains(".nsz") || m.contains(".xcz") || m.contains("compressed");
        // an uncompressed game file whose bytes do not match the checksums its own hash layers hold ("<file>: the update v<n> is damaged: <why>", issue #561):
        // the same file stops the same way at every Retry
        if (!compressed && m.contains(DAMAGED))
            return fileIn(message, "A game file") + " is damaged, so " + game + " was not imported." + same
                    + " 其内容与内部校验和不匹配，因此在复制或下载时发生了变化。请重新复制该文件，或从"
                    + " your console, then build the game again.";
        // #1697, #1745, #1750: a title's meta NCA that does not read as an NCA, which the importer tells apart by the file's other NCAs (nx_nca.c
        // meta_not_nca). The card said "Tap Retry", which never helps; one whose keys read none of the file's NCAs is Compressed.keys'
        if (m.contains("does not read as an nca") && m.contains("other ncas read with the same keys"))
            return fileIn(message, "A game file") + " is damaged, so " + game + " was not imported." + same + " 其中一部分无法读作游戏数据，而其"
                    + " 其他部分能用你的密钥读取，所以你的密钥没有问题。它很可能在复制或下载时发生了变化。请重新复制该文件，或重新转储"
                    + " from your console, then build the game again.";
        if (m.contains("does not read as an nca") && m.contains("header is not encrypted"))
            return fileIn(message, "A game file") + " was changed by a tool after it was dumped, so " + game + " was not imported." + same + " 其各部分以"
                    + " 解密形式存储，而应用只读取主机转储形式的游戏文件。请从你的主机重新转储游戏，然后重新构建。";
        if (!compressed) return null;
        if (m.contains("keys inside"))
            return file + " does not match your keys, so " + game + " was not imported." + same + " 请从你自己的转储重新压缩游戏，或用未压缩文件构建。";
        if (m.contains("zstd window") || m.contains("ncz layout") || m.contains("block layout") || m.contains("blocks, more than"))
            return file + " was compressed with settings the app cannot read, so " + game + " was not imported." + same + " 请用 nsz 的默认设置重新压缩，或用未压缩文件构建。";
        if (m.contains("checksum") || m.contains("cut off") || m.contains("damaged") || m.contains("does not decompress") || m.contains("not a compressed nca"))
            return file + " is damaged or incomplete, so " + game + " was not imported." + same + " 请重新复制或压缩该文件，或用未压缩文件构建。";
        return null;
    }

    /**
     * An importer error about a game file the player's prod.keys cannot open ("&lt;file&gt;: &lt;nca&gt;: prod.keys has no key_area_key_application_0c", issue #1427) in a
     * player's words, or null when it is not one. The same keys stop the same way at every Retry: new keys mend it, then Retry
     */
    public static String keys(String message, String name, boolean unchanged) {
        if (message == null) return null;
        // #1697, #1745, #1750: no NCA of the file reads with the keys' header key (nx_nca.c meta_not_nca): the keys, or a file that is no dump.
        // A player whose keys build other games has the second; new keys mend the first, then Retry
        if (message.contains("(wrong header key, or not a dump?)")) {
            String game = name == null || name.isEmpty() ? "游戏本体" : name;
            return fileIn(message, "A game file") + " does not open with your keys, so " + game + " was not imported." + (unchanged ? " 未做任何更改。" : "")
                    + " 它的任何部分都无法用你的密钥读取。如果这些密钥能构建你的其他游戏，那么该文件不是应用能"
                    + " 读取的转储，请从你的主机重新转储游戏。如果没有任何游戏能构建，请从你的主机重新转储密钥，在「设置 › 主机 ›"
                    + " Keys, then tap Retry.";
        }
        int k = message.indexOf("prod.keys has no ");
        if (k < 0) return null;
        String key = message.substring(k + 17).split("[\\s(]", 2)[0], game = name == null || name.isEmpty() ? "游戏本体" : name;
        return fileIn(message, "A game file") + " needs a key your prod.keys does not have (" + key + "), so " + game + " was not imported." + (unchanged ? " 未做任何更改。" : "")
                + " 你的密钥来自比该文件所需版本更旧的固件。请更新主机后重新转储密钥，在「设置 › 主机 › 密钥」中选择它们，"
                + " then tap Retry.";
    }

    /**
     * The importer's "the update v262144 that was picked is not in the game's files" in a player's words, or null when it is another message (GitHub issue #2816).
     * No Retry mends it: the picked file holds another title's update (another region's), or was replaced since it was picked
     */
    public static String notItsUpdate(String message, String name, boolean unchanged) {
        if (message == null || !message.contains("that was picked is not in the game's files")) return null;
        String game = name == null || name.isEmpty() ? "游戏本体" : name;
        return "为 " + game + " is not an update of this game, so " + game + " was not imported." + (unchanged ? " 未做任何更改。" : "")
                + " 其文件可能包含另一个地区或版本的更新（title ID 不同），或此后已被替换。请在游戏页面点「更新」，选择"
                + " 该游戏自己的更新，或选择「无更新」，然后重新构建。";
    }

    /** The file an importer message names first (its messages start "<file name>: " or "<file name> is"), else "压缩的游戏文件" */
    static String fileIn(String message) { return fileIn(message, "压缩的游戏文件"); }

    /** The same, with another name for a file it cannot name. "<nca> in <path>: ..." (nximport.c) names the file by its path: its own name is taken */
    static String fileIn(String message, String otherwise) {
        int c = message.indexOf(": "), s = message.indexOf(" is ");
        int end = c < 0 ? s : s < 0 ? c : Math.min(c, s);
        String f = end > 0 ? message.substring(0, end).trim() : "";
        f = f.substring(Math.max(f.lastIndexOf('/'), f.lastIndexOf('\\')) + 1);
        String l = f.toLowerCase(Locale.ROOT);
        return l.endsWith(".nsz") || l.endsWith(".xcz") || l.endsWith(".nsp") || l.endsWith(".xci") ? f : otherwise;
    }
}
