package dev.peanuts.local;

/**
 * Peanuts Local's texts (CONTRACT C8, DESIGN 6, the canvas boards P1 to P10, T3 and T4), in one place for the Play together sheet, its pages, the rooms list and
 * the in-game Players tab. Where the shown words differ from the reach sentence's, the shown ones are used. Plain Java: LocalTextJvmTest.
 */
public final class LocalText {
    private LocalText() {}

    public static final String PLAY_TOGETHER = "一起玩";
    /** The game page's tile (GamePage), after the game's areas, and what the bottom screen says about it */
    public static final String TILE = "Peanuts 本地联机", TILE_LINE = "在此 Wi-Fi 上一起玩",
            TILE_TEXT = "与同一 Wi-Fi 下的其他人一起玩此游戏。用「游玩」启动并使用游戏自身的本地联机，或在此创建/加入房间。"
                    + "每台设备用自己的存档游玩自己的副本。";
    public static final String HOST = "创建房间", HOST_LINE = "同一 Wi-Fi 上的其他人加入你";
    public static final String JOIN = "加入房间";
    public static final String START = "开始游戏";
    public static final String IN_GAME = "在游戏中打开其本地联机。其他人从各自设备上的 Peanuts 加入。";
    public static final String NO_ROOMS = "此 Wi-Fi 上尚无房间";
    public static final String HOTSPOT = "有些 Wi-Fi 网络会隔离设备，访客和公共网络常如此。手机热点可以：一名玩家开启它，并且 "
            + "everyone else connects to it.";
    public static final String REACH = "两台设备需要连接同一个 Wi-Fi。有些 Wi-Fi 网络会隔离设备，访客网络尤其如此。手机热点也可以。";
    public static final String UNREACHABLE = "无法连接房间。" + REACH;
    public static final String FULL = "房间已满（8 名玩家）。";
    public static final String REMOVED = "已被房主移除。";

    /** A room of the list that cannot be reached: "无法连接到 Lena 的房间" (C3) */
    public static String unreachable(String hostName) { return "无法连接到 " + room(hostName); }

    /** "Lena's room" */
    public static String room(String hostName) { return hostName + " 的房间"; }

    // ---- P1: the sheet ----

    /** Under the sheet's title: "马里奥赛车 8 豪华版，在此 Wi-Fi 上" */
    public static String where(String game) { return game + "，在此 Wi-Fi 上"; }

    public static final String READY_NOTE = "每台设备都需要游戏就绪并有自己的存档。通过互联网游玩稍后推出。";
    public static final String LINK_PLAY = "从这里启动的游戏，Link Play 保持关闭。";

    /** Under the sheet's rows: Play alone is enough (a ready start, LocalGame); not said while Link Play is set, which then keeps the start */
    public static final String PLAY_ALONE = "或者直接按「游玩」，然后在游戏中创建或加入房间。";
    public static final String CLOSE = "关闭", BACK = "返回", TRY_AGAIN = "重试";

    /** The Join row's line: this title's rooms on the network (RoomBrowser.nearby), null for none */
    public static String nearby(int rooms) { return rooms <= 0 ? null : rooms == 1 ? "1 room nearby" : rooms + " rooms nearby"; }

    // ---- P2 and T4: Host a room ----

    public static final String ROOM_CODE = "房间代码";
    public static final String CODE_LINE = "其他人在“加入房间”下选择你的房间，或输入此代码。仅限同一 Wi-Fi。";
    public static final String CODE_LINE_WIDE = "其他人在“加入房间”下选择你的房间，或输入此代码。";
    public static final String YOUR_NAME = "你的名称", CHANGE = "更改", RENAME = "重命名";
    public static final String GAME_VERSION = "游戏版本", MODS = "模组", PLAYERS = "玩家", UP_TO = "最多 8 人";
    public static final String SAME_NEEDED = "其他人需要相同游戏版本和相同 Mod。";
    public static final String READY_TO_HOST = "准备好开房";
    public static final String KEEP_ON = "其他人游玩时请保持屏幕常亮。此游戏停止时，房间对所有人结束。";

    /** "Address " and the host's LAN address (small, under the code) */
    public static String address(String host) { return "Address " + host; }

    /** The mods and cheats on for a start: "None on", "2 on" */
    public static String modsOn(int n) { return n <= 0 ? "None on" : n + " on"; }

    /**
     * How a game names its local play, for the steps: {its short name, the mode, where the player's name shows}, e.g. {"Mario Kart", "Wireless Play",
     * "race"} (LdnGames.play); null: the general words
     */
    private static String mode(String[] play) { return play == null ? "its local play" : play[1]; }

    /** "在马里奥赛车中打开“无线游玩”"; "在游戏中，打开其本地游玩" */
    private static String open(String[] play) { return play == null ? "在游戏中，打开其本地游玩" : "In " + play[0] + "，打开 " + play[1]; }

    /** P2: what the host does after Start game */
    public static String hostSteps(String[] play) {
        return "游戏启动后，打开其本地联机。" + (play == null ? "" : " In " + play[0] + ": " + play[1] + ".")
                + " 只要游戏在运行，房间就保持开放。如果此屏幕熄灭，所有人都会离开房间。";
    }

    /** T4: the same beside the code on a wide screen */
    public static String hostNow(String[] play) {
        return "游戏启动后，打开 " + mode(play) + " 并创建房间。游戏一运行，玩家就能在 Peanuts 中看到它。";
    }

    // ---- P3, P4 and T3: Join a room ----

    public static final String JOIN_SUB = "此 Wi-Fi 上的房间";
    public static final String OTHER_GAMES = "其他游戏";
    public static final String LOOKING = "正在查找更多房间";
    public static final String CODE_FIELD = "房间代码或地址";
    public static final String CODE_HINT = "房主在游戏快捷菜单的「玩家」下、以及「开房」下能看到代码。";
    public static final String JOIN_BUTTON = "加入", CODE_BUTTON = "用代码或地址加入", CODE_SHORT = "代码";
    public static final String NOT_OPEN = "房间尚未开放";

    /** Under "此 Wi-Fi 上尚无房间" */
    public static String empty(String game) { return "当有人创建 " + game + " 在此 Wi-Fi 上开房，他们的房间会显示在这里。"; }

    /** A room's players: "2 of 8 players"; "房间尚未开放" while the host's game has not opened it */
    public static String players(int count, int max) { return max <= 0 ? NOT_OPEN : count + " of " + max + " players"; }

    /** The list's state for another version: "Other version: 4.0.0. Yours: 4.0.1" when both are known and differ, else "其他版本" */
    public static String otherVersion(String theirs, String ours) {
        return theirs != null && ours != null && !theirs.equals(ours) ? "其他版本：" + theirs + "。你的：" + ours : "其他版本";
    }

    /** Why a room of the list cannot be joined, for its tap (P6): what stands in the way, and what to do */
    public static final class Why {
        public final String title, text;
        public final boolean again;   // a failed reach: Try again
        Why(String title, String text, boolean again) { this.title = title; this.text = text; this.again = again; }
    }

    /**
     * The explanation of a room's state. compat: RoomCompat's; host: the host's name; game: the room's game by name (null when not known); inLibrary and
     * built: that game here; theirs and ours: the display versions (null when not known); count and max: its players; newer: the room speaks a newer
     * protocol. Null when nothing stands in the way
     */
    public static Why why(RoomCompat compat, String host, String game, boolean inLibrary, boolean built, String theirs, String ours, int count, int max,
                          boolean newer) {
        String room = room(host), what = game != null ? game : "此游戏";
        switch (compat) {
            case OTHER_PROTOCOL:
                return newer ? new Why(room + " 需要更新版本的 Peanuts", "更新此设备上的 Peanuts，然后加入。", false)
                        : new Why(room + " 运行的是较旧版本的 Peanuts", "房主需要先更新 Peanuts。", false);
            case OTHER_GAME:
                if (!inLibrary) return new Why(game != null ? game + " is not in your games" : room + " 正在游玩你没有的游戏",
                        "房间里的每个人都需要这个游戏。把它添加到你的游戏并构建，然后加入。", false);
                if (!built) return notBuilt(room, what);
                return new Why(room + " plays " + what, "Open " + what + " 的「一起玩」加入此房间。", false);
            case NOT_BUILT:
                return notBuilt(room, what);
            case OTHER_VERSION: {
                boolean both = theirs != null && ours != null && !theirs.equals(ours);
                return new Why(both ? room + " plays version " + theirs : room + " plays another version",
                        (both ? "你的是 " + ours + ". " : "") + "房间里的每个人都需要相同版本的游戏。在两台设备上导入相同的更新，"
                                + "then build again.", false);
            }
            case OTHER_MODS:
                return new Why(room + " has other mods on", "房间里的所有人都需要相同的模组和金手指。请开启与房主相同的，或者在两台设备上都将它们"
                        + "off on both devices.", false);
            default:
                return max > 0 && count >= max ? new Why(room + " is full", count + " of " + max + " 名玩家。有人离开时，房间会重新显示为开放。",
                        false) : null;
        }
    }

    private static Why notBuilt(String room, String game) {
        return new Why("Build " + game + " first", room + " plays " + game + "。在其游戏页面构建它，然后加入。", false);
    }

    /** A room the probe could not reach (P6's join failed): Try again */
    public static Why unreached(String host) { return new Why(host == null ? "无法到达房间" : unreachable(host), REACH, true); }

    // ---- P7 and T3: a room ----

    public static final String SAME_GAME = "同一游戏", READY = "就绪", SAME_VERSION = "相同版本", SAME_MODS = "相同的模组";
    public static final String REACHED = "已到达房间", JUST_NOW = "刚刚";

    /** In place of "已到达房间" for a room the host's game has not opened: nothing answers there yet, and the start does not wait for it */
    public static String notOpen(String[] play, String host) {
        return host + " has not created the room in " + (play == null ? "游戏的本地游玩" : play[1]) + " 还没有。你现在可以开始：它会出现在你的 "
                + "game as soon as " + host + " does.";
    }
    public static final String START_AND_JOIN = "开始游戏并加入";
    public static final String CHECKED_AT_JOIN = "加入时，游戏会检查版本和模组。";
    public static final String HERE = "在此处开始游戏。";

    /** A room joined by its code, before the list knows it: "Room C1CH2" */
    public static String codeRoom(String code) { return "Room " + code; }

    /** P7's second and third steps; host: the host's name (null: a room joined by its code); me: the player's name */
    public static String[] joinSteps(String[] play, String host, String me) {
        String where = play == null ? "game" : play[2];
        return new String[] {
            HERE,
            open(play) + " and look for rooms.",
            "Pick " + (host == null ? "the host" : host) + " 的会话。你在 " + where + " is " + me + "."};
    }

    /** T3: the same in one sentence beside the list */
    public static String joinNow(String[] play, String host) {
        return "游戏启动后，打开 " + mode(play) + " and pick " + (host == null ? "the host" : host) + " 的会话中。";
    }

    // ---- The quick menu's Players tab before a room, in a run started without choosing (LocalGame) ----

    /** The start's toast while it reads the mods' files (the first start after a mod changed): local play compares them between the devices */
    public static final String CHECKING_MODS = "正在检查此游戏用于本地游玩的 Mod";

    /** The card on top: ready, nothing to choose first; the game's own local play makes the room or finds one */
    public static final String READY_TITLE = "已准备好本地联机", READY_LINE = "在游戏的本地游玩中创建或加入房间。";
    public static final String NO_WIFI_TITLE_SHORT = "无 Wi-Fi";
    public static final String ROOMS_NEARBY = "附近的房间";
    public static final String CODE_SUB = "用于列表未显示的房间";
    public static final String SAME_WIFI = "每个人都需要同一个 Wi-Fi。如果房间没有出现，手机热点也可以。";

    /** A room's mark in the list: it shows up in the game (Open), or why not */
    public static final String MARK_OPEN = "打开", MARK_FULL = "完整", MARK_NOT_OPEN = "未开放";

    /** The mark of a room this device cannot join (RoomCompat other than OK) */
    public static String mark(RoomCompat k) {
        switch (k) {
            case OTHER_MODS: return "其他模组";
            case OTHER_VERSION: return "其他版本";
            case OTHER_PROTOCOL: return "其他 Peanuts";
            case OTHER_GAME: return "其他游戏";
            case NOT_BUILT: return "请先构建";
            default: return null;
        }
    }

    /** A room typed as its code or address: the game's room list shows it from now on */
    public static String codeAdded(String code) { return codeRoom(code) + " 已添加。游戏查找房间时会显示。"; }

    /** The host's room code in the tab: what it is for */
    public static final String CODE_FOR = "你的房间代码。其他人在“加入房间”下输入它。";

    // ---- P10: Play without Wi-Fi ----

    public static final String NO_WIFI_TITLE = "无 Wi-Fi 游玩";
    public static final String NO_WIFI_INTRO = "在火车上或朋友家：一部手机开热点，其他手机连上它。不使用互联网。";
    public static final String[][] NO_WIFI_STEPS = {
        {"一名玩家开启热点", "在 Android 设置中打开“网络”→“热点”。移动数据可以保持关闭。"},
        {"其他所有人都连接它", "和任何 Wi-Fi 一样，有名称和密码。"},
        {"任何人都可以开房间", "热点手机或任何其他手机。如果房间没出现，输入其代码。"}};
    public static final String NO_WIFI_NOTE = "热点更耗电。如果房主的手机同时也是热点，长时间游玩请插上电源。";
}
