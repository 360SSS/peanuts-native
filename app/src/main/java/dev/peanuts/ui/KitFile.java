package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import dev.peanuts.PeanutsPrefs;
import dev.peanuts.build.Kits;
import dev.peanuts.build.OldKit;
import dev.peanuts.build.PnkFeedClient;
import dev.peanuts.build.PnkImporter;
import dev.peanuts.build.PnkStore;
import dev.peanuts.companion.CompanionFile;
import dev.peanuts.companion.CompanionImport;

/**
 * Import a file: a .pnk kit, an older .zip kit or a companion's .dsmod.zip from this device. What the file is, is read from what it holds, never from its name,
 * so a companion picked on the Build kits page is still installed. Each way ends in a dialog that says what is true now: in place, already here, or why the file
 * cannot be used. A kit nobody signed asks each time, and a signed one of the same game is offered first.
 */
final class KitFile {
    static final int REQ = 97;
    private static final long MAX_BYTES = 512L << 20;   // the largest companion is a few MB, a kit is refused above 64 MB by its own reader
    private static final String PREFS = "kit_file", TITLE = "title_id";
    private static Runnable after;

    private KitFile() {}

    /** Opens Android's file picker. titleId: only a kit or companion of that game (null: any); then: runs once something changed */
    static void pick(Activity a, boolean companions, String titleId, Runnable then) {
        after = then;
        a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(TITLE, titleId).apply();   // Android may end the app while its picker shows
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, companions ? new String[] {"application/zip", "application/x-zip-compressed", "application/x-zip", "application/octet-stream"}
                        : new String[] {"application/octet-stream", "application/zip", "*/*"});
        try { a.startActivityForResult(i, REQ); }
        catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, "此设备没有文件选择器。", Toast.LENGTH_LONG).show(); }
    }

    /** An activity's onActivityResult: true when the request was this picker's */
    static boolean result(Activity a, int request, int result, Intent data) {
        if (request != REQ) return false;
        Runnable then = after;
        after = null;
        String id = a.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TITLE, null);
        if (result == Activity.RESULT_OK && data != null && data.getData() != null) new Import(a, id, then).read(data.getData());
        return true;
    }

    /** A picked file whose picker was another's (Use a kit file) */
    static void take(Activity a, Uri u, Runnable then) { new Import(a, null, then).read(u); }

    /** What a file holds */
    enum What { PNK, OLD_KIT, MOD_KIT, COMPANION, DAMAGED, OTHER }

    static What what(File f) {
        try {
            if (PnkStore.isRawProfileMagic(f)) return What.OTHER;
            if (!zip(f)) return What.OTHER;
        } catch (IOException e) { return What.DAMAGED; }
        try (ZipFile z = new ZipFile(f)) {
            boolean pnk = false, tsv = false, companion = false;
            for (Enumeration<? extends ZipEntry> en = z.entries(); en.hasMoreElements(); ) {
                String n = en.nextElement().getName();
                if (n.equals("kit.toml")) pnk = true;
                else if (n.equals("kit.tsv")) tsv = true;
                else if (n.equals("dualscreen/manifest.json")) companion = true;
            }
            return pnk ? What.PNK : companion ? What.COMPANION : !tsv ? What.OTHER : OldKit.titleId(f) != null ? What.OLD_KIT : What.MOD_KIT;
        } catch (IOException | RuntimeException e) { return What.DAMAGED; }   // RuntimeException: an entry name that is not UTF-8
    }

    private static boolean zip(File f) throws IOException {
        try (InputStream in = new java.io.FileInputStream(f)) { return in.read() == 'P' && in.read() == 'K'; }
    }

    /** One file on its way in */
    private static final class Import {
        private final Activity a;
        private final Context app;
        private final String wanted;
        private final Runnable then;
        private String fileName = "";
        private File file;
        private Steps steps;
        private volatile boolean stopped;

        Import(Activity a, String wanted, Runnable then) { this.a = a; app = a.getApplicationContext(); this.wanted = wanted; this.then = then; }

        // ---- The parts every way shares ----

        /** A question about the file: whichever way it closes without a yes, the file is dropped */
        private KitAsk ask(String icon, String title, String sub) { return new KitAsk(a, icon, title, sub).gone(this::drop); }
        private void ui(Runnable r) { a.runOnUiThread(() -> { if (a.isFinishing() || a.isDestroyed()) drop(); else r.run(); }); }
        private void drop() { File f = file; file = null; if (f != null) new Thread(() -> PnkStore.deleteQuietly(f), "kit-file-drop").start(); }
        private void step(int n) { ui(() -> { if (steps != null && !steps.closed()) steps.to(n); }); }
        private void work(Work w) {
            new Thread(() -> {
                try { w.run(); }
                catch (PnkImporter.PnkException e) { ui(() -> cannot(e)); }
                catch (IOException | RuntimeException | LinkageError e) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + e);
                    if (!stopped) ui(() -> { closeSteps(); drop(); Feel.refused(a); ask("warning", "未使用该文件", fileName).say(KitWork.words(e)).note(NOTHING).show("确定", null, null, null, null, null); });
                }
            }, "kit-file").start();
        }
        private interface Work { void run() throws IOException, PnkImporter.PnkException; }
        private void closeSteps() { if (steps != null) steps.close(); steps = null; }
        private void open(String icon, String title, String sub, String note, boolean cancel, String... s) { closeSteps(); steps = new Steps(a, icon, title, sub, note, cancel ? () -> { stopped = true; drop(); } : null, s); }

        private static final String NOTHING = "此设备上没有任何更改。";

        private void no(String title, String sub, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", title, sub).say(say).note(NOTHING).show("确定", null, null, null, null, null);
        }

        /** The file itself is no good: another one can be picked at once */
        private void pickAnother(String title, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", title, fileName).say(say).note(NOTHING).show("选择另一个文件", () -> pick(a, false, wanted, then), null, null, "确定", null);
        }

        private void cannot(PnkImporter.PnkException e) {
            android.util.Log.w("peanuts", "kit file " + fileName + " [" + e.code + "]: " + e.getMessage());
            if (stopped) return;
            if ("code".equals(e.code)) no("此构建包无法使用", fileName, "它包含代码。构建包只能带来数据表和设置。");
            else no("此文件无法使用", fileName, KitImportUi.userErrorMessage(e.code, e.getMessage(), e));
        }

        /** The kit or companion is in place: Home, the pages and the feed's answers are read again */
        private void changed(boolean kit) {
            if (kit) { KitsUi.kitChanged(); Library.rescan(a, then); } else if (then != null) then.run();
        }

        // ---- Reading ----

        void read(Uri u) {
            String shown = CompanionImport.displayName(a, u);
            fileName = shown == null ? "所选文件" : shown;
            open("folder", "正在检查文件", fileName, null, true, "正在读取文件", "正在检查它的每个部分", "正在查找此游戏的已签名构建包");
            work(() -> {
                File f = new File(PnkStore.stagingDir(app), "import-" + System.nanoTime() + ".tmp");
                file = f;
                try (InputStream in = app.getContentResolver().openInputStream(u)) {
                    if (in == null) throw new IOException("The file could not be opened.");
                    PnkStore.stageStream(in, f, MAX_BYTES);
                } catch (SecurityException e) { throw new IOException("The app may not read this file."); }
                if (stopped) { drop(); return; }
                step(1);
                What w = what(f);
                switch (w) {
                    case PNK: kit(f); break;
                    case OLD_KIT: older(f, OldKit.titleId(f)); break;
                    case MOD_KIT: mod(f); break;
                    case COMPANION: companion(f, false); break;
                    case DAMAGED: ui(() -> pickAnother("此文件已损坏", "无法读到文件末尾。请重新复制或下载。")); break;
                    default: ui(() -> pickAnother("这不是构建包或伴侣界面", "构建包以 .pnk 结尾，旧版以 .zip 结尾，伴侣包以 .dsmod.zip 结尾。"));
                }
            });
        }

        private boolean another(String id, String name) {
            if (wanted == null || wanted.equalsIgnoreCase(id)) return false;
            String want = name(wanted);
            ui(() -> no("这是给另一个游戏的", fileName, "它适用于 " + name + "，不适用于 " + want + "."));
            return true;
        }

        private static String name(String id) {
            String[] s = Library.scannedGame(id.toUpperCase(Locale.ROOT));
            return s != null && s.length > 0 && !s[0].isEmpty() ? s[0] : Upstream.profiles().getOrDefault(id.toUpperCase(Locale.ROOT), id);
        }

        // ---- A .pnk kit ----

        private void kit(File f) throws IOException, PnkImporter.PnkException {
            if (f.length() > PnkStore.MAX_PNK_BYTES) throw new IOException("It is larger than any kit can be.");
            PnkImporter.ProbeResult p = new PnkImporter().probeKit(f);
            String id = p.titleId.toUpperCase(Locale.ROOT);
            if (another(id, p.name)) return;
            boolean signed = p.tier.level < 2;
            if (!signed) {
                String why = Kits.pnkCodeProblem(app, f, id, p.tier.level);
                if (why != null) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + why);
                    ui(() -> no("此构建包无法使用", p.name + "，构建包 " + p.version, "它会修改游戏代码。只有签名套件才能这样做。"));
                    return;
                }
            }
            step(2);
            PnkStore.InstalledKit now = PnkStore.installedMeta(app, id);
            PnkFeedClient.FeedEntry e = PnkFeedClient.entryFor(app, id);
            String sha = PnkStore.sha256File(f);
            ui(() -> { closeSteps(); ask(p, signed, now, e, sha); });
        }

        private void ask(PnkImporter.ProbeResult p, boolean signed, PnkStore.InstalledKit now, PnkFeedClient.FeedEntry e, String sha) {
            String sub = p.name + "，构建包 " + p.version;
            if (now != null && sha.equalsIgnoreCase(now.archiveSha256)) {
                drop();
                ask("check", "你已经有这个构建包了", sub).say("该文件与正在使用的构建包相同。未做任何更改。").show("确定", null, null, null, null, null);
            } else if (!p.missing.isEmpty()) {
                PnkFeedClient.KitVersion w = e == null ? null : e.waiting();
                String app = w != null && w.version.equals(p.version) ? w.minAppVersion : null;
                boolean keep = w != null && w.version.equals(p.version);
                ask("warning", "此构建包需要较新版本的应用", sub).say(app == null || app.isEmpty() ? "它使用了此应用尚不具备的功能。" : "它适用于应用 " + app + " or newer.")
                        .note(keep ? "已保留供以后使用，它会留在此设备上，并在应用更新后使用。" : NOTHING)
                        .show("更新应用", () -> { drop(); UpdatePage.open(a); }, keep ? "留待以后使用" : null, () -> { drop(); KitWork.ahead(a, e.titleId, w); if (then != null) then.run(); }, "取消", null);
            } else if (signed && now != null && now.tierLevel < 2 && PnkStore.compareVersions(p.version, now.version) < 0) {
                ask("kit", "此构建包较旧", p.name).say("你使用的是 " + now.version + "，该文件是 " + p.version + ".")
                        .note(now.version + " 会留在此设备上，你可以在其版本列表中返回使用它。")
                        .show("Use " + p.version, () -> put(p, false, now.version), null, null, "取消", null);
            } else if (signed) {
                ask("kit", p.name, "构建包 " + p.version).say("其签名正确。")
                        .card(true, "由 peanuts-kits 签名", "已由项目检查，且自那以后未更改。").show("使用此套件", () -> put(p, false, null), null, null, "取消", null);
            } else if (e != null && e.newest() != null) {
                PnkFeedClient.KitVersion v = e.newest();
                ask("kit", "有一个已签名的构建包", p.name + "，你的文件是 " + p.version).say("你的文件未签名。peanuts-kits 有一个签名套件 " + v.version + " for the same game.")
                        .card(true, "签名构建包 " + v.version, "已由项目检查，并会自动获取更新。")
                        .show("Get " + v.version, () -> signedInstead(p.name, e.titleId, v), "使用我的文件", () -> unsigned(p, "使用你的文件？", "签名套件是更安全的选择。你可以随时切换到它。", v.version), "取消", null);
            } else unsigned(p, "此套件未签名", e == null && nothingRead() ? "没有网络，应用无法确认是否有签名构建包。只有信任来源时才使用该文件。"
                    : "该游戏尚无已签名构建包，因此项目中无人检查过此文件。仅在信任提供者时使用。", null);
        }

        /** Whether the feed was never read: a signed kit may be there all the same */
        private static boolean nothingRead() { return KitsUi.fetchedAt() <= 0; }

        private void unsigned(PnkImporter.ProbeResult p, String title, String say, String keepOver) {
            ask("warning", title, p.name + "，构建包 " + p.version).say(say).card(false, "它能做什么", KitAsk.UNSIGNED).trust()
                    .show("使用此套件", () -> put(p, true, keepOver), null, null, "取消", null);
        }

        private void signedInstead(String name, String id, PnkFeedClient.KitVersion v) {
            drop();
            KitWork.kit(a, id, v, x -> {
                if (a.isFinishing() || a.isDestroyed() || x instanceof KitWork.Stopped) return;
                if (x == null) done(name, id, v.version, false); else ask("warning", "构建包未下载", name + "，构建包 " + v.version).say(KitWork.words(x)).show("确定", null, null, null, null, null);
                if (then != null) then.run();
            });
            KitAsk.fetching(a, "正在获取签名套件", name + "，构建包 " + v.version, "k:" + id);
        }

        /** held: the version that is not offered again now, because the player just chose this file over it */
        private void put(PnkImporter.ProbeResult p, boolean unsigned, String held) {
            File f = file;
            if (f == null) return;
            open("kit", "正在安装套件", p.name + "，构建包 " + p.version, "你现有的构建包会继续使用，直到这个构建包完整为止。", false, "正在解包构建包", "正在准备其设置");
            work(() -> {
                String id = p.titleId.toUpperCase(Locale.ROOT);
                KitWork.put(app, f, p, unsigned);
                step(1);
                PnkFeedClient.hold(app, id, held);
                ui(() -> { closeSteps(); drop(); Feel.accepted(a); changed(true); done(p.name, id, p.version, unsigned); });
            });
        }

        private void done(String name, String id, String version, boolean file) {
            LibraryScanner.Title t = KitShelf.titleOf(app, id);
            String sub = "0.0.0".equals(version) ? "来自较旧 .zip 的构建包" : "构建包 " + version + (file ? "，来自文件" : "");
            if (t == null) {
                ask("check", "套件正在等待其游戏", name + ", " + sub.toLowerCase(Locale.ROOT)).say(name + " 尚未进入你的游戏库。添加游戏后会使用该构建包。").show("确定", null, null, null, null, null);
                return;
            }
            KitAsk q = ask("check", "构建包已就绪", sub).say(" 的下一次构建" + name + (file ? " uses the kit from the file." : " uses kit " + version + "."));
            if (file) q.note("应用会继续查找已签名的构建包，有了会通知你。未经询问，它绝不会替换你的文件。");
            q.show("构建游戏", () -> KitAsk.build(a, id), null, null, "稍后", null);
        }

        // ---- An older .zip kit, and a mod kit ----

        private void older(File f, String id) {
            String name = name(id);
            if (another(id, name)) return;
            step(2);
            PnkFeedClient.FeedEntry e = PnkFeedClient.entryFor(app, id);
            PnkFeedClient.KitVersion v = e == null ? null : e.newest();
            ui(() -> {
                closeSteps();
                KitAsk q = ask("kit", "较旧的套件文件", name);
                if (v != null) q.say("Peanuts Native 现在使用 .pnk 构建包，且该游戏已有签名构建包。").card(true, "更好：已签名的构建包 " + v.version, "已由项目检查，包含此后所做的修复。")
                        .show("Get " + v.version, () -> signedInstead(e.name, id, v), "转换旧文件", () -> trust(f, name, v.version), "取消", null);
                else if (nothingRead()) q.say("没有网络，因此应用无法查看是否有签名套件。你可以重试，或现在就更换此文件。")
                        .show("重试", () -> lookAgain(f, id, name), "更换文件", () -> trust(f, name, null), "取消", null);
                else q.say("该游戏尚无签名构建包。应用可以在此设备上把此文件转换成 .pnk。").card(false, "那时它未签名", KitAsk.UNSIGNED).trust()
                        .note("你的 .zip 留在原处。有签名构建包发布时应用会告诉你。").show("转换并使用", () -> convert(f, name, null), null, null, "取消", null);
            });
        }

        private void lookAgain(File f, String id, String name) {
            open("folder", "较旧的套件文件", name, null, true, "正在查找此游戏的签名套件");
            work(() -> {
                PnkFeedClient.syncFeedManual(app, null);
                if (stopped) { drop(); return; }
                older(f, id);
            });
        }

        private void trust(File f, String name, String held) {
            ask("warning", "更换旧文件？", name).say("应用在此设备上由它制作 .pnk。你的 .zip 保持原样。").card(false, "那时它未签名", KitAsk.UNSIGNED).trust()
                    .show("转换并使用", () -> convert(f, name, held), null, null, "取消", null);
        }

        private void convert(File zip, String name, String held) {
            open("folder", "正在更换旧构建包", name, null, true, "正在读取其设置和着色器列表", "正在检查新的 .pnk", "正在放置它");
            work(() -> {
                File pnk;
                try { pnk = OldKit.toPnk(zip, PnkStore.stagingDir(app)); } finally { PnkStore.deleteQuietly(zip); }
                file = pnk;
                if (stopped) { drop(); return; }
                step(1);
                PnkImporter.ProbeResult p = new PnkImporter().probeKit(pnk);
                String id = p.titleId.toUpperCase(Locale.ROOT), why = Kits.pnkCodeProblem(app, pnk, id, p.tier.level);
                if (why != null) {
                    android.util.Log.w("peanuts", "kit file " + fileName + ": " + why);
                    ui(() -> {
                        closeSteps();
                        drop();
                        Feel.refused(a);
                        ask("warning", "这个较旧的套件无法使用", name).say("它会更改游戏代码。只有签名构建包可以这样做。").note("你可以在 peanuts-kits 上请求已签名构建包。 " + NOTHING)
                                .show("确定", null, "打开 peanuts-kits", () -> page(), null, null);
                    });
                    return;
                }
                step(2);
                KitWork.put(app, pnk, p, true);
                PnkFeedClient.hold(app, id, held);
                ui(() -> { closeSteps(); drop(); Feel.accepted(a); changed(true); done(name, id, p.version, true); });
            });
        }

        private void page() {
            try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/davdxpx/peanuts-kits"))); }
            catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, "本设备上没有能打开网页的应用。", Toast.LENGTH_LONG).show(); }
        }

        private void mod(File f) {
            ui(() -> {
                closeSteps();
                ask("folder", "这是一个模组套件", fileName).say("它属于某个模组，不属于游戏。应用会把它放到该模组下。")
                        .show("添加到 Mod", () -> work(() -> addMod(f)), null, null, "取消", null);
            });
        }

        private void addMod(File f) throws IOException {
            Kits.Taken t;
            try (InputStream in = new java.io.FileInputStream(f)) { t = Kits.importFile(app, in); }
            ui(() -> {
                closeSteps();
                drop();
                if (t.mod == null) return;
                ask("check", "模组包已添加", fileName).say("Version " + t.mod.version + " 现已与其 Mod 在一起。游戏的“Mod 与作弊”会提供它。").show("确定", null, null, null, null, null);
                if (then != null) then.run();
            });
        }

        // ---- A companion ----

        private void companion(File f, boolean allowOlder) throws IOException {
            CompanionFile.Info info;
            try { info = CompanionFile.read(f, fileName); }
            catch (CompanionFile.Refused e) {
                boolean damaged = CompanionFile.Refused.DAMAGED.equals(e.code);
                ui(() -> { if (damaged) pickAnother("此文件已损坏", e.getMessage()); else if (CompanionFile.Refused.NEEDS_NEWER_APP.equals(e.code)) newerApp(fileName, e.getMessage()); else no("此伴侣无法使用", fileName, e.getMessage()); });
                return;
            }
            String id = info.titleId.toUpperCase(Locale.ROOT);
            CompanionImport.Target t = CompanionImport.target(app, id);
            String name = t.inLibrary ? t.name : name(id);
            if (another(id, name)) return;
            step(2);
            String sha = PnkStore.sha256File(f);
            java.util.Map<String, List<CompanionPort.Item>> all = KitShelf.catalog(false);
            List<CompanionPort.Item> releases = all == null ? null : all.get(id);
            CompanionPort.Item same = null;
            if (releases != null) for (CompanionPort.Item r : releases) if (sha.equalsIgnoreCase(r.sha256)) same = r;
            CompanionPort.Item known = same;
            String newest = releases == null || releases.isEmpty() ? null : releases.get(0).version;
            ui(() -> {
                closeSteps();
                String sub = name + "，伴侣 " + info.version;
                if (known != null) ask("companion", name, "Companion " + info.version).say("该文件与目录中的文件相同。").card(true, "已检查", "每个部分都与目录校验和相符。")
                        .show("安装", () -> install(f, name, info.version, newest, false, known), null, null, "取消", null);
                else ask("warning", "此副屏伴侣未经检查", sub).say("目录中没有此文件。伴侣会作为应用的一部分运行，因此仅当你信任其来源时才安装。").trust()
                        .show("安装", () -> install(f, name, info.version, newest, false, null), null, null, "取消", null);
            });
        }

        private void newerApp(String sub, String say) {
            closeSteps();
            drop();
            Feel.refused(a);
            ask("warning", "此伴侣需要更新的应用", sub).say(say).note(NOTHING).show("更新应用", () -> UpdatePage.open(a), null, null, "取消", null);
        }

        /** A running game keeps its companion's files open: installed as soon as it is closed */
        private void waitForGame(Runnable then) {
            ask("warning", "请先关闭游戏", fileName).say("游戏正在运行。关闭游戏后才能更换伴侣。").show("关闭时安装", () -> {
                open("companion", "请先关闭游戏", fileName, "在此之前请保持应用打开。", true, "正在等待游戏关闭");
                work(() -> {
                    while (!stopped && dev.peanuts.companion.Installer.gameRunning(app)) try { Thread.sleep(1000); } catch (InterruptedException e) { stopped = true; }
                    if (stopped) drop(); else ui(then);
                });
            }, null, null, "取消", null);
        }

        private void install(File f, String name, String version, String newest, boolean older, CompanionPort.Item known) {
            if (dev.peanuts.companion.Installer.gameRunning(app)) { waitForGame(() -> install(f, name, version, newest, older, known)); return; }
            open("companion", "正在安装伴侣", name + "，伴侣 " + version, "你现有的伴侣会保留，直到这个完整为止。", false, "正在检查每个部分", "正在放到游戏旁边");
            work(() -> {
                CompanionImport.Done d;
                if (known != null) {   // the catalog's own release: installed as the catalog does, so it counts as checked and gets its updates
                    CompanionImport.Target t = CompanionImport.target(app, known.titleId);
                    CompanionPort.install(known, t.root, app.getCacheDir(), (what, n, total) -> { if ("extract".equals(what)) step(1); }, null, app);
                    ui(() -> installed(name, version, true, t));
                    return;
                }
                try { d = CompanionImport.install(app, f, fileName, wanted, older, (what, n, total) -> { if (!"verify".equals(what)) step(1); }); }
                catch (CompanionFile.Refused e) {
                    ui(() -> {
                        if (CompanionFile.Refused.OLDER.equals(e.code)) {
                            closeSteps();
                            ask("companion", "此伴侣包较旧", name).say(e.getMessage()).note("你拥有的那个留在此设备上，你可以在其版本中退回它。")
                                    .show("Install " + version, () -> install(f, name, version, newest, true, known), null, null, "取消", null);
                        } else if (CompanionFile.Refused.NEEDS_NEWER_APP.equals(e.code)) newerApp(name + "，伴侣 " + version, e.getMessage());
                        else no("此伴侣无法使用", name + "，伴侣 " + version, e.getMessage());
                    });
                    return;
                }
                if (newest != null) PeanutsPrefs.companionKept(app, d.info.titleId.toUpperCase(Locale.ROOT), newest);   // the player just chose the file over it
                ui(() -> installed(name, version, d.result.changed(), d.target));
            });
        }

        private void installed(String name, String version, boolean changed, CompanionImport.Target t) {
            closeSteps();
            drop();
            Feel.accepted(a);
            changed(false);
            ask("check", !changed ? "你已有此伴侣" : t.inLibrary && t.built ? "伴侣已安装" : "伴侣正在等待其游戏", name + "，伴侣 " + version)
                    .say(!changed ? "没有任何更改。" : !t.inLibrary ? "该游戏尚未加入你的游戏库。添加并构建后，伴侣包才会显示。"
                            : !t.built ? name + " 尚未构建。构建游戏后副屏伴侣才会显示。" : "下次启动游戏时，它会显示在第二屏上。")
                    .show("确定", null, null, null, null, null);
        }
    }
}
