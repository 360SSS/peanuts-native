package dev.peanuts.ui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * What each row of a game's page does, for the bottom screen's explanation of the row the focus is on (GamePage; the game's page in areas). Keyed by the
 * row's title as upstream builds it (GameAreas has the same titles). For this game only: a value set on the page wins over Settings for this game.
 * Plain Java, no Android: tests/test_game_page.py runs GameHelpJvmTest on it.
 */
public final class GameHelp {
    private GameHelp() {}

    private static final Map<String, String> ALL;

    static {
        Map<String, String> m = new HashMap<>();
        // Graphics
        m.put("GPU 驱动", "该游戏运行所用的 Vulkan 驱动。此处选择的驱动仅用于该游戏；“默认”遵循设置。");
        m.put("分辨率", "游戏绘制的尺寸。越高越清晰，对 GPU 要求也越高。下次启动时生效。");
        m.put("窗口", "游戏窗口的大小，与其 3D 场景分开设置。供测试者使用。");
        m.put("3D 场景", "游戏 3D 场景在其窗口内的大小。菜单和文字保持清晰。下次启动时生效。");
        m.put("主机模式", "底座模式像在电视上一样绘制，最高 1080p。掌机模式像在 Switch 自身屏幕上一样绘制，更轻量，并启用其触摸屏。");
        m.put("分辨率缩放", "以游戏所要求尺寸的倍数绘制游戏画面。高于 1x 更清晰但更耗性能，低于 1x 更轻量。下次启动时生效。");
        m.put("升频器", "游戏画面如何放大到屏幕。FSR 和 SGSR 还会锐化它。在运行中的游戏里立即生效。");
        m.put("运动清晰度", "超分器保留多少之前的帧。「稳定」隐藏闪烁，「清晰」减少拖影。");
        m.put("锐度", "升频器锐化画面的强度。数值越高越清晰，也可能出现生硬的边缘。");
        m.put("时域锐度", "升频器锐化画面的强度。数值越高越清晰，也可能出现生硬的边缘。");
        m.put("FSR 锐度", "控制 FSR 的锐化强度。数值越高，边缘越清晰，也可能出现过度锐化。");
        m.put("显示", "适应：保持游戏形状并在两侧留边；拉伸：填满屏幕；填充：让能按此屏幕形状绘制的游戏填满它。");
        m.put("宽高比", "在游戏能绘制时提供更宽的画面。从下次启动起生效。");
        m.put("帧率上限", "此游戏运行的最高帧率。较低的上限可省电并让设备更凉爽。在运行中的游戏里立即生效。");
        m.put("锁定 60 fps", "帧迟到时让游戏保持 60，而不是降到 30。");
        m.put("完整游戏速度", "帧率下降时让游戏保持正常速度。关闭时，它会随帧率变慢，如在主机上一样。");
        m.put("动态分辨率", "场景繁重时让游戏以更小尺寸绘制，以保持帧率。");
        m.put("帧生成", "在游戏自身的帧之间绘制帧，动作更流畅，输入延迟略有增加。ZeroFG 为内置。LSFG 使用你自己的 Lossless.dll。默认跟随「设置」。");
        // Game options
        m.put("Switch 2 版", "点“启动”时启动哪个版本：Switch 版还是 Switch 2 版。两者共用一份存档。");
        m.put("完整植被", "全部草和植被，或减少一些以减轻 GPU 负担。");
        m.put("隐藏图层关闭", "跳过反正被画面遮住的图层。更快；若画面缺失内容请关闭。");
        m.put("联机游玩", "可与托管游戏的电脑联机游玩。");
        m.put("游戏语言", "游戏启动时使用的语言。默认跟随手机语言（若游戏有该语言）。");
        // Controls
        m.put("振动", "让此游戏使控制器振动；未连接控制器时则使手机振动。");
        m.put("按键映射", "你的控制器哪个按钮对应哪个 Switch 按钮，仅用于该游戏。“默认”遵循设置。");
        m.put("屏幕控制器", "此游戏的触摸按钮：其自身的显示、大小、摇杆和布局。此处未设置的跟随“设置”。");
        m.put("控制器布局", "此游戏使用哪种触控布局：所有游戏共用的、你为它自制的，或其构建包带来的。构建包的布局绝不更改；编辑它会使它成为你的。");
        m.put("体感灵敏度", "手机陀螺仪转动瞄准的幅度。从下次启动起生效。");
        m.put("amiibo", "让此游戏能在 Peanuts 自己的支架上找到你的 amiibo。关闭后找不到，和以前一样。默认跟随「设置 › 用户 › amiibo」。从下次启动起生效。");
        // Companion
        m.put("副屏界面", "为此游戏制作、运行时显示的页面：可安装、更新或退回旧版本。");
        m.put("显示伴侣界面", "游戏运行时，伴侣界面是否显示在第二屏、电视或游戏旁边。");
        // Saves
        m.put("备份存档", "将存档复制为可恢复的备份。游戏及其存档保持不变。");
        m.put("恢复存档", "恢复一个备份。你现在的存档会先备份。");
        m.put("导入存档", "从 .zip 或文件夹导入存档。你现有的存档会先备份。");
        m.put("复制到另一用户", "将此存档给此设备的另一个用户。会先备份他们的存档。");
        m.put("删除存档数据", "先备份存档，然后删除它，这样游戏从头开始。");
        // Build: the area's rows of upstream's Prepare
        m.put("重新准备", "根据转储文件重新生成游戏包，以适配不再兼容的内容。");
        m.put("正在准备", "当前正在运行的此游戏准备工作：忘记它，或删除其文件。");
        m.put("导出包…", "将游戏的包保存为一个 .zip，放在你选择的文件夹中。");
        m.put("导入构建包…", "从 .zip 或文件夹获取 pack。替换任何内容前会先检查它。");
        m.put("文件夹", "游戏文件、游戏包和存档所在的位置。");
        m.put("添加到主屏幕", "手机主屏幕上的快捷方式，可启动该游戏。");
        // Help
        m.put("游玩时长", "你在这个应用里游玩此游戏的时间，仅在运行时计算。");
        m.put("重试", "你关于此游戏的报告在你拥有的版本中标记为已修复：玩一下，然后说已修复或仍有问题。");
        m.put("分享日志…", "发送此游戏最近一次运行或构建的日志，用于错误报告。");
        m.put("分享日志", "发送此游戏最近一次运行的日志，用于报告问题。");
        m.put("分享构建日志", "把该游戏构建的日志打包成一个 .zip 发送，用于报告问题。");
        m.put("报告运行情况…", "编写一份测试报告，包含你的手机、GPU、驱动和版本，供拥有相同 GPU 的人参考。由你自行发送。");
        // Advanced
        m.put("GPU 计时", "游戏的 GPU 时间戳测量什么。「按段」可让其动态分辨率看到真实的 GPU 时间。");
        m.put("实例化绘制", "将重复的网格合并绘制，减轻 GPU 负担。供测试使用。");
        m.put("经典渲染通道", "以动态渲染之前的方式进行渲染通道：使用高通驱动时 CPU 负担更小。用于测试。");
        m.put("后台管线", "在后台创建游戏的管线：以短暂的突然出现代替卡顿。");
        m.put("RAM 节省", "将纹理数据保存在文件中，而不是压缩内存中。需要数 GB 可用空间。");
        m.put("使用高性能核心", "让游戏最忙的线程避开小核。更快，也稍热一点。");
        m.put("返回时暂停", "当你从另一个应用回到游戏时，它会暂停等待点按。");
        m.put("高级开关", "应用主机为此游戏提供的每个开关，按区域分组，可搜索。每个都从「自动」开始。");
        m.put("额外环境变量", "供测试人员使用的游戏环境设置行。");
        ALL = Collections.unmodifiableMap(m);
    }

    /** Rows that do something (a backup, a build, a share), whose value line says what they do rather than how they are set: the second screen shows no "当前状态" for them */
    private static final java.util.Set<String> ACTIONS = new java.util.HashSet<>(java.util.Arrays.asList(
            "备份存档", "恢复存档", "导入存档", "复制到另一用户", "删除存档数据", "重新准备", "正在准备",
            "导出包…", "导入构建包…", "从文件安装", "文件夹", "添加到主屏幕", "重试", "分享日志…", "分享日志", "分享构建日志", "报告运行情况…"));

    /** Whether the row does something rather than hold a setting */
    public static boolean action(String title) { return title != null && ACTIONS.contains(title.trim()); }

    /** What the row does, null for a row this table does not know */
    public static String of(String title) { return title == null ? null : ALL.get(title.trim()); }

    /** Every title with help, for the test */
    static java.util.Set<String> titles() { return ALL.keySet(); }
}
