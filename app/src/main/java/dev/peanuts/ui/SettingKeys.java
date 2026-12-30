package dev.peanuts.ui;

/** Stable settings keys and the English names accepted by existing commands. */
public final class SettingKeys {
    public static final String FRAME_RATE_CAP = "graphics.frame_rate_cap";
    public static final String FRAME_GEN_OPTIONS = "graphics.frame_gen_options";
    static final String HAPTICS = "app.haptics";
    static final String MOTION = "app.motion";
    static final String SOUNDS = "app.sounds";
    static final String MIX_AUDIO = "app.mix_audio";

    static final String HOME = "app.home_view", THEME = "app.theme", LANGUAGE = "app.language";

    // These aliases are also accepted by existing command clients. The display title comes from Android.
    private static final String[][] COMMANDS = {
            {"library.game_folder", "游戏文件夹"},
            {"library.update_and_dlc_folder", "更新与 DLC 文件夹"},
            {"library.build_folder", "构建文件夹"},
            {"library.saves_folder", "存档文件夹"},
            {"library.frontend_pictures", "前端图片"},
            {"library.frontend_folder", "前端文件夹"},
            {"library.add_folder", "添加文件夹"},
            {"library.folders", "文件夹"},
            {"library.rescan", "重新扫描"},
            {"library.only_while_charging", "仅在充电时构建"},
            {"library.overnight", "夜间构建"},
            {"library.ignore_pcs", "忽略电脑"},
            {"library.direct_load", "直接读取 NSP / XCI"},
            {"library.free_up_space", "释放空间"},
            {"library.storage", "存储"},
            {"library.played", "游玩时长"},
            {"console.keys", "密钥"},
            {"console.firmware", "固件"},
            {"console.console_language", "主机语言"},
            {"console.time_of_day", "时间"},
            {"graphics.gpu_driver", "GPU 驱动"},
            {"graphics.console_mode", "主机模式"},
            {"graphics.resolution", "分辨率"},
            {"graphics.resolution_scale", "分辨率缩放"},
            {"graphics.upscaler", "升频器"},
            {"graphics.fsr_sharpness", "FSR 锐度"},
            {"graphics.crt_filter", "CRT 滤镜"},
            {"graphics.bottom_crt", "底屏 CRT 滤镜"},
            {"graphics.dynamic_resolution", "动态分辨率"},
            {FRAME_RATE_CAP, "帧率上限"},
            {"graphics.frame_generation", "帧生成"},
            {FRAME_GEN_OPTIONS, "帧生成选项"},
            {"graphics.use_fast_cores", "使用高性能核心"},
            {"graphics.learn_shaders", "在游玩时学习着色器"},
            {"graphics.overlay", "游戏内叠加层"},
            {"controls.controllers", "控制器"},
            {"controls.on_screen_controller", "屏幕控制器"},
            {"controls.controller_in_game_panel", "控制器：游戏内面板"},
            {"controls.quick_menu_button", "快捷菜单按钮"},
            {"screens.bottom_screen", "底屏"},
            {"screens.games_without_a_companion", "没有副屏界面的游戏"},
            {"screens.swap_screens", "交换屏幕"},
            {"screens.match_main_screen_brightness", "匹配主屏亮度"},
            {"screens.companion_beside_the_game", "并排显示副屏界面"},
            {"screens.companion_on_a_tv", "在电视上显示副屏界面"},
            {"screens.dual_screen_companions", "双屏游戏伴侣"},
            {"screens.tv_and_monitors", "电视与显示器"},
            {"screens.screen_rotation", "屏幕旋转"},
            {"screens.arrange_screens", "排列屏幕"},
            {"screens.stay_awake", "准备游戏时保持屏幕常亮"},
            {"users.users", "用户"},
            {"users.miis", "Mii"},
            {"users.amiibo", "amiibo"},
            {"users.amiibo_pictures", "amiibo 图片"},
            {HOME, "主页视图"},
            {THEME, "主题"},
            {LANGUAGE, "应用语言"},
            {HAPTICS, "触感反馈"},
            {MOTION, "动效"},
            {SOUNDS, "音效"},
            {"app.pop_ups", "弹窗"},
            {"app.place_in_games", "游戏内位置"},
            {"app.pop_up_time", "弹窗时长"},
            {"app.pop_up_size", "弹窗大小"},
            {"app.pop_ups_at_once", "同时显示的弹窗数"},
            {"app.pop_up_sound", "弹窗声音"},
            {"app.mods_tab", "模组标签页"},
            {"app.app_update", "应用更新"},
            {"app.check_for_updates", "检查更新"},
            {"app.changelog", "更新日志"},
            {"app.beta_updates", "测试版更新"},
            {"app.build_kits", "构建套件"},
            {"app.mod_kits", "模组套件"},
            {"app.site_link", "peanuts-native.dev"},
            {"app.my_reports", "我的报告"},
            {"app.report_updates", "报告更新"},
            {"app.smooth_experience", "流畅体验"},
            {"app.start_screen", "启动画面"},
            {"app.preparing_graphics_notice", "图形准备提示"},
            {"app.graphics_driver_notice", "图形驱动提示"},
            {MIX_AUDIO, "与其他应用的声音一起播放"},
            {"help.readiness_check", "运行环境检查"},
            {"help.graphics_self_test", "图形自检"},
            {"help.questions_and_answers", "常见问题"},
            {"help.share_log", "分享日志"},
            {"help.send_log", "发送日志"},
            {"developer.advanced", "高级设置"},
            {"developer.tester_settings", "测试者设置"},
            {"developer.adb_control", "ADB 控制（调试）"},
            {"developer.developer_view", "开发者视图"},
    };

    private static final java.util.Map<String, String> commands = new java.util.HashMap<>();
    private static final java.util.Map<String, String> aliases = new java.util.HashMap<>();
    static {
        for (String[] row : COMMANDS) {
            commands.put(row[0], row[0]);
            commands.put(row[1].toLowerCase(java.util.Locale.ROOT), row[0]);
            aliases.put(row[0], row[1]);
        }
    }

    private SettingKeys() {}

    static String commandKey(String name) {
        return name == null ? null : commands.get(name.toLowerCase(java.util.Locale.ROOT));
    }

    static String id(String name) {
        String key = commandKey(name);
        return key != null ? key : name;
    }

    static String alias(String key) {
        return aliases.getOrDefault(key, key);
    }
}
