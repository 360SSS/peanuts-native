package dev.peanuts.ui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * What each row of Settings does and its app default, for the bottom screen's explanation of the row the focus is on (SettingsPage, BottomPanel's
 * explanation page). Keyed by the row's title as Settings builds it (SettingsSections has the same titles). The default is the words the row's value
 * shows on a fresh install; null for a row that opens a page or does something (Rescan, Share log), and for a default that depends on the device.
 * Plain Java, no Android: tests/test_settings_explain.py runs SettingsHelpJvmTest on it.
 */
public final class SettingsHelp {
    private SettingsHelp() {}

    /** A row's explanation and its default (null: none to name) */
    public static final class Help {
        public final String text, deflt;
        Help(String text, String deflt) { this.text = text; this.deflt = deflt; }
    }

    private static final Map<String, Help> ALL;

    private static void put(Map<String, Help> m, String title, String text, String deflt) { m.put(title, new Help(text, deflt)); }

    static {
        Map<String, Help> m = new HashMap<>();
        // Library
        put(m, "游戏文件夹", "扫描此文件夹中的游戏（NSP、NSZ、XCI、XCZ、.nup 及转储文件夹）并显示在主页上。移除文件夹只会将它从列表中移除，原文件仍会保留。", null);
        put(m, "更新与 DLC 文件夹", "按游戏 ID 匹配此目录中的更新和 DLC（NSP 或 NSZ 文件）。移除目录不会删除文件。", null);
        put(m, "构建文件夹", "选择构建文件的存放位置。默认使用第一个文件夹，也可在游戏页面单独指定。", null);
        put(m, "前端图片", "你的前端（如 ES-DE 或 Cocoon）存放刮削到的封面和图片的文件夹。每个游戏从那里取封面和横幅，也仍可在「游戏选项 › 图片」中另选。应用只读取该文件夹。", null);
        put(m, "存档文件夹", "所有游戏的存档放在同一个文件夹里，每个游戏一个以其 title ID 命名的文件夹，这样 Syncthing 等同步应用或存档编辑器就能访问它们，卸载应用后也会保留。设置后会把你的存档复制到那里；若某游戏在两处有不同的存档，会询问保留哪一个；不会删除任何东西。有自己存档文件夹的游戏会保留那个。打开它可选择其他文件夹或关闭此功能。", null);
        put(m, "前端文件夹", "为已经可以运行的游戏创建前端启动文件。应用只维护自己创建的文件。", null);
        put(m, "添加文件夹", "添加存放游戏（可含更新和 DLC）、构建产物、存档、前端图片的文件夹，或供前端使用的文件夹：会先询问里面是什么，再打开文件夹选择器。可以连续添加多个，手机和 SD 卡上都可以。", null);
        put(m, "文件夹", "单个游戏的文件夹：它的游戏文件、构建包和存档所在位置。游戏多于一个时，会先问是哪个游戏。", null);
        put(m, "重新扫描", "重新读取目录，检查应用打开后新增或移除的游戏。", null);
        put(m, "直接读取 NSP / XCI", "直接读取未压缩的 NSP 和 XCI，可节省副本占用的空间。原文件和密钥必须保留，NSZ 和 XCZ 仍会导入为 .nup。", "关闭");
        put(m, "释放空间", "删除已构建游戏的原始文件。游戏仍可从构建包启动，但日后更新需要原文件。", null);
        put(m, "存储", "查找并移除勾选的残留文件和过期文件，列表不含存档。", null);
        put(m, "游玩时长", "你在这个应用里游玩所有游戏的时间，仅在游戏运行时计算。每个游戏自己的时间在其页面和第二屏卡片上。", null);
        put(m, "仅在充电时构建", "只在充电时启动新构建。拔掉电源后，正在运行的构建会继续，后续任务等待充电。", "关闭");
        put(m, "夜间构建", "只在晚上 11 点至次日早上 7 点启动新构建。已开始的任务可继续运行。", "关闭");
        put(m, "忽略电脑", "忽略通过 ADB 连接的电脑写入的构建信息。ADB 命令仍然有效。", "关闭");
        // Console
        put(m, "密钥", "你主机的 prod.keys。应用需要它来读取 NSP 和 XCI 文件内部并构建游戏。它们只留在应用内。", null);
        put(m, "固件", "你的主机固件，来自文件夹或 .zip。应用从中取字体和 Mii 部件。请使用与你的密钥相同的版本。", null);
        put(m, "主机语言", "每个游戏启动时使用的默认语言和地区（如英语、西班牙语或日语）。设置后，每个游戏的「默认」将跟随此语言而非手机语言，游戏自身的「游戏语言」设置仍可用任何固定语言覆盖它。", "手机语言");
        put(m, "时间", "设置游戏下次启动时使用的时钟。", "手机时钟");
        // Graphics
        put(m, "GPU 驱动", "游戏运行所用的 Vulkan 驱动：手机自带的，或你安装的。每个游戏可以有自己的驱动。", "跟随系统");
        put(m, "主机模式", "底座模式按电视画面渲染，最高 1080p。掌机模式按 Switch 自带屏幕渲染，最高 720p，更省资源。未设置时，每个游戏使用自己的模式。", "每个游戏自己的");
        put(m, "分辨率", "设置支持分辨率选项的游戏的渲染尺寸。", "手机 1080p");
        put(m, "分辨率缩放", "按游戏所要求尺寸的倍数绘制游戏画面。高于 1x 更清晰、更耗 GPU，低于 1x 更轻量。从下次启动起生效。", "1x");
        put(m, "升频器", "游戏画面如何放大到屏幕。FSR 和 SGSR 还会锐化画面，普通滤镜只负责缩放。", "SGSR 1");
        put(m, "FSR 锐度", "控制 FSR 的锐化强度。数值越高，边缘越清晰，也可能出现过度锐化。", "默认");
        put(m, "CRT 滤镜", "模拟 CRT 显示器的扫描线等效果。", "关闭");
        put(m, "底屏 CRT 滤镜", "在底部屏幕的游戏伴侣屏上也实时绘制相同的 CRT 滤镜效果。需要 Android 13 或更高版本；游戏旁的伴侣屏不适用。", "关闭");
        put(m, "动态分辨率", "允许游戏在负载较高时降低渲染分辨率，帮助维持帧率。", "40%");
        put(m, "帧率上限", "游戏运行的最高帧率。降低上限可省电并让设备更凉快。", "60 fps");
        put(m, "帧生成", "在游戏自身的帧之间补帧，画面更流畅，但输入延迟稍增。ZeroFG 为内置；LSFG 使用你自己的 Lossless.dll。", "关闭");
        put(m, "帧生成选项", "目标帧率、为每个游戏帧添加的帧数，以及 LSFG 的运动估计尺寸。选择 Lossless.dll 也在这里。", "固定，2x");
        put(m, "使用高性能核心", "让游戏最忙的线程避开处理器小核。更快，也稍热一点。", "关闭");
        put(m, "在游玩时学习着色器", "记住游戏运行时使用的效果，并在下次启动前准备好。从第二次启动起，物体不会因此延迟显示。可在游戏内菜单的 Peanuts 标签页为单个游戏设置。", "开启");
        put(m, "游戏内叠加层", "在画面上显示帧率等信息。点按可选择显示项目。", "开启");
        // Controls
        put(m, "控制器", "为每位玩家配置手柄、按键映射、摇杆和振动。", null);
        put(m, "屏幕控制器", "调整触屏按键的布局、显示条件、大小、透明度和振动。", null);
        put(m, "控制器：游戏内面板", "按下指定按键打开游戏菜单，长按打开快捷菜单。也可从左侧或右侧边缘向内滑动。", "Home，或同时按住 − 和 +");
        put(m, "快捷菜单按钮", "指定直接打开快捷菜单的按键。", "未设置");
        // Screens
        put(m, "底屏", "在副屏显示选中的游戏和启动按钮。关闭后由 Android 管理该屏幕。", "开启");
        put(m, "没有副屏界面的游戏", "玩没有副屏伴侣的游戏时，第二屏显示什么：Android 自带屏幕、游戏实时数据，或游戏封面。数据页的齿轮可选择显示内容及其 OLED 保护。", "性能数据");
        put(m, "交换屏幕", "对调游戏和副屏界面的显示位置，下次启动游戏时生效。", "关闭");
        put(m, "匹配主屏亮度", "伴侣显示时，其屏幕亮度跟随主屏。关闭则各屏亮度交给 Android，第二屏保持自己的亮度。从下次启动游戏起生效。", "关闭");
        put(m, "游戏伴侣", "伴侣是为某个游戏制作的页面，游玩时显示，如地图、物品或数据：在第二块屏幕上、游戏旁或从游戏内菜单打开。在此安装、更新或移除它们，也可以离线从 .dsmod.zip 文件安装。", null);
        put(m, "并排显示副屏界面", "在单屏设备上连接手柄后并排显示游戏和副屏界面。可在游戏菜单中调整布局。未连接手柄时游戏全屏显示。", "关闭；在自带控制的掌机上开启");
        put(m, "在电视上显示副屏界面", "在该设备上游玩时，通过有线或无线连接的电视/显示器会显示游戏的伴侣界面。使用“在电视上玩”时，游戏转到电视，伴侣界面留在该设备上。", "关闭");
        put(m, "电视与显示器", "选择让 Android 管理外接屏幕，或直接在电视上全屏运行游戏。", "跟随系统");
        put(m, "屏幕旋转", "选择游戏窗口的横屏方向或跟随设备自动旋转。", "横屏");
        put(m, "排列屏幕", "游戏画面出现黑边时的位置：拖到你想要的位置。按每种屏幕形状分别保存，适用于所有游戏。在游戏中且伴侣屏在旁边时，“排列屏幕”可同时移动和调整两者大小。", "居中");
        put(m, "准备游戏时保持屏幕常亮", "主页显示游戏准备进度时阻止屏幕自动熄灭。", "开启");
        // Users
        put(m, "用户", "主机的用户，各自有自己的存档，以及游戏启动时使用的用户。", "玩家");
        put(m, "Mii", "制作你自己的 Mii。需要 Mii 的游戏会把它们列为主机的 Mii。", null);
        put(m, "amiibo", "让游戏能在 Peanuts 自己的支架上找到你的 amiibo，无需手办或密钥。关闭后，游戏找不到任何 amiibo，和以前一样。游戏自身「游戏选项」中的 amiibo 开关优先。从下次启动起生效。", "关闭");
        put(m, "amiibo 图片", "开启后，当页面显示 amiibo 时，会从 GitHub 上的 AmiiboAPI（raw.githubusercontent.com）下载每只 amiibo 的图片（amiibo 功能开启期间），并保存在此设备上。关闭后，应用不会为 amiibo 下载任何内容，只显示自带的卡片。", "关闭");
        // App
        put(m, "主页视图", "主页如何展示游戏：网格、行、紧凑、轮播或封面。主页的“视图”按钮也能切换；长按可选择。", "网格");
        put(m, "触感反馈", "应用的触感反馈。系统：跟随 Android 设置；关闭：关闭应用自身的反馈。", "跟随系统");
        put(m, "应用语言", "选择应用界面语言。游戏保持其自身语言。", "跟随系统");
        put(m, "主题", "应用的外观：双屏上的背景和颜色。游戏不受影响。", "经典");
        put(m, "动效", "应用的动画和动态背景。「跟随系统」跟随 Android 的设置，「减少动态」只保留淡入淡出和进度。", "跟随系统");
        put(m, "音效", "应用和游戏内菜单中，每一步操作、选择和开始游戏都有轻柔音效。当 Android 触摸音效关闭或手机静音时，不会发声。", "关闭");
        put(m, "弹窗", "在应用和游戏画面上显示简短的状态提示。", "开启");
        put(m, "游戏内位置", "选择游戏中弹窗出现的位置。", "顶部居中");
        put(m, "弹窗时长", "弹窗停留多久后消失。警告停留时间再延长一半。开启 TalkBack 时，按 Android 无障碍超时设置。", "3 秒");
        put(m, "弹窗大小", "弹窗文字的大小，弹窗也随之缩放。", "标准");
        put(m, "同时显示的弹窗数", "限制同时显示的弹窗数量，其他提示依次等待。", "最多四个");
        put(m, "弹窗声音", "弹出窗口出现时菜单柔和的打开音效。仅在音效开启时。", "开启");
        put(m, "模组标签页", "快捷菜单的「作弊」和「模组」标签：游戏运行时的作弊与模组，有内容时才显示对应标签。游戏自己的「模组与作弊」页可为该游戏隐藏它们。", "开启");
        put(m, "应用更新", "查看应用新版本的更新说明、下载和安装选项。", null);
        put(m, "检查更新", "检查 GitHub 上是否有更新版本。", null);
        put(m, "测试版更新", "在发布首日即可获取预发布版本。", null);
        put(m, "更新日志", "你所用应用版本带来的新内容。它从 GitHub 上的应用发布版获取一次并保存，之后无网络也能显示。", null);
        put(m, "构建套件", "构建套件是应用构建游戏所需了解的信息：游戏的设置、着色器列表和修复。新游戏和修复会以新套件形式提供，无需更新应用。每个套件都有签名，应用使用前会先检查。来自文件且无人签名的套件，每次都会征求你的同意。", null);
        put(m, "模组套件", "Mod 构建包会把整个 Mod（如 CTGP Deluxe）转换成适用于你的游戏版本的格式。应用自带 Mod 构建包。开启下载后，会在 GitHub 发布中查找更新版本；已安装的 Mod 只有在你于该游戏的“Mod 与作弊”中更新时才会变化。", "关闭");
        put(m, "流畅体验", "游戏启动和游玩时不显示技术细节：用一颗花生和游戏封面代替日志行，游戏上方也不显示图形工作通知。开启时各部分会显示在其下方。日志仍保留全部细节。", "开启");
        put(m, "启动画面", "流畅体验的一部分：在游戏出现前，用游戏封面和一颗花生代替日志行。", "开启");
        put(m, "图形准备提示", "隐藏后台准备图形资源的提示。首次运行时部分画面可能会短暂缺失。", "开启");
        put(m, "图形驱动提示", "隐藏驱动遗漏部分画面内容时的提示。", "开启");
        put(m, "与其他应用的声音一起播放", "关闭时，启动游戏会暂停音乐或视频，和大多数游戏一样。开启时，它们会在游戏旁继续播放，视频也可画中画，来电仍会暂停游戏声音。从下次启动游戏起生效。", "关闭");
        // Help
        put(m, "运行环境检查", "检查此设备能否运行你的游戏：Android、内存、文件访问、GPU 及其驱动，以及每个游戏的需求。", null);
        put(m, "图形自检", "无需运行游戏即可绘制测试画面并检查图像功能。", null);
        put(m, "常见问题", "在浏览器中打开常见问题和故障排查说明。", null);
        put(m, "分享日志", "分享最近一次运行或构建日志，便于报告问题。", null);
        put(m, "发送日志", "说明游戏运行情况后，将报告和最新的游戏运行日志发送到 peanuts-native.dev。尚未关联的用户需先登录一次完成关联。", null);
        put(m, "我的报告", "查看你在 peanuts-native.dev 提交的报告、审核结果、回复和修复版本。当前版本包含修复时会提示你重试。仅支持网站关联的版本显示此项。", null);
        put(m, "报告更新", "每天检查一次报告，有回复、审核结果或修复时通知你。开启时会请求通知权限。", "关闭");
        put(m, "peanuts-native.dev", "在 peanuts-native.dev 上确认代码，将此用户关联到网站账号，即可发送报告和日志。解除关联会同时移除手机和网站上的关联。", "未关联");
        // Developer
        put(m, "高级设置", "应用宿主提供的所有开关，按区域分类，带搜索。每个都从“自动”开始，不写入任何设置。", "自动");
        put(m, "测试者设置", "显示游戏设置中用于测试的行：高级分辨率、Upscaler 和动态分辨率。", "关闭");
        put(m, "ADB 控制（调试）", "允许 ADB 命令添加游戏、启动准备任务和安装 GPU 驱动，仅在使用时开启。", "关闭");
        put(m, "开发者视图", "显示只有测试者需要的消息，如未知开关或被忽略的 adb 命令，以及游戏内菜单的工具用语。关闭时，这些消息只进日志，游戏内菜单用大白话说明。在此版本之前安装的应用默认开启，新安装默认关闭。", null);
        ALL = Collections.unmodifiableMap(m);
    }

    /** The row's help, null for a row this table does not know */
    public static Help of(String title) { return title == null ? null : ALL.get(SettingKeys.alias(title)); }

    /** Every title with help, for the test */
    static java.util.Set<String> titles() { return ALL.keySet(); }

    /** The line under a row's title on the explanation: its section, and for the game defaults whose a game can override, that they are for every game */
    public static String place(SettingsSections.Section s) {
        if (s == null) return "";
        return s.key.equals("graphics") || s.key.equals("controls") ? s.label + "，适用于所有游戏" : s.label;
    }
}
