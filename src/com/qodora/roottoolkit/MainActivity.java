package com.qodora.roottoolkit;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Qodora Root Toolkit - a legitimate admin utility for a phone the user
 * OWNS that is already rooted (e.g. with Magisk).
 *
 * It does NOT root any phone and contains no exploit, privilege-escalation,
 * bootloader/FRP/security bypass, credential theft, spyware or remote-access
 * code. Root actions run only after an explicit user tap, through the
 * system's own "su" prompt, on the user's own device.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF0B1220;
    private static final int CARD = 0xFF162033;
    private static final int CARD2 = 0xFF1C2A42;
    private static final int ACCENT = 0xFF2DD4BF;
    private static final int TEXT = 0xFFF1F5F9;
    private static final int MUTED = 0xFF94A3B8;
    private static final int WARN = 0xFFFBBF24;
    private static final int DANGER = 0xFFF87171;
    private static final int GREEN = 0xFF4ADE80;

    /** Packages that must never be disabled from this app. */
    private static final Set<String> CRITICAL = new HashSet<>();
    static {
        String[] c = {
            "android", "com.android.systemui", "com.android.phone",
            "com.android.settings", "com.android.providers.settings",
            "com.android.packageinstaller", "com.google.android.packageinstaller",
            "com.android.permissioncontroller",
            "com.google.android.permissioncontroller",
            "com.android.launcher", "com.android.launcher3",
            "com.google.android.apps.nexuslauncher",
            "com.sec.android.app.launcher", "com.miui.home",
            "com.oneplus.launcher", "com.oppo.launcher", "com.vivo.launcher",
            "com.huawei.android.launcher", "com.transsion.hilauncher",
            "com.android.inputmethod.latin", "com.google.android.inputmethod.latin",
            "com.samsung.android.honeyboard",
            "com.coloros.launcher", "com.bbk.launcher2", "com.hihonor.android.launcher",
            "com.motorola.launcher3", "com.motorola.launcher", "com.nothing.launcher",
            "com.sonymobile.home", "com.asus.launcher", "com.tct.launcher",
            "com.realme.launcher", "com.oppo.launcher", "com.vivo.launcher",
            "com.touchtype.swiftkey", "com.baidu.input", "com.iflytek.inputmethod",
            "com.topjohnwu.magisk", "me.weishu.kernelsu", "me.bmax.apatch",
            "com.qodora.roottoolkit"
        };
        Collections.addAll(CRITICAL, c);
    }

    private FrameLayout content;
    private TextView rootBadge;
    private final List<Button> tabButtons = new ArrayList<>();
    private String currentTab = "Dashboard";

    // Cached state
    private String rootState = "Unknown"; // Rooted / Not rooted / Root denied / Unknown
    private String terminalLog = "";
    private List<AppItem> allApps = null;
    private String dashboardText = null;
    private String rootCheckText = null;

    private static class AppItem {
        String label, pkg, version;
        boolean system, enabled;
        String sourceDir;
    }

    // ---------- lifecycle / shell of UI ----------

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(8));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = tv("Qodora Root Toolkit", 21, TEXT, true);
        TextView sub = tv("v1.1.1 - Universal Phone Support (Android 8.0+)", 12, MUTED, false);
        titles.addView(title);
        titles.addView(sub);
        header.addView(titles, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        rootBadge = tv("ROOT: ?", 12, BG, true);
        rootBadge.setPadding(dp(10), dp(5), dp(10), dp(5));
        rootBadge.setBackground(round(WARN, dp(20)));
        header.addView(rootBadge);
        root.addView(header);

        // Tabs
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(10), dp(4), dp(10), dp(10));
        String[] names = {"Dashboard", "Root Check", "Terminal", "Apps", "System Tools", "Phone Support", "About"};
        for (final String n : names) {
            Button b = new Button(this);
            b.setText(n);
            b.setAllCaps(false);
            b.setTextSize(13);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(40));
            lp.setMargins(dp(3), 0, dp(3), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> showTab(n));
            tabButtons.add(b);
            tabs.addView(b);
        }
        hsv.addView(tabs);
        root.addView(hsv);

        content = new FrameLayout(this);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        showTab("Dashboard");
        // Passive (non-su) root detection for the badge; never prompts.
        new Thread(() -> {
            boolean su = suBinaryPresent();
            runOnUiThread(() -> {
                if ("Unknown".equals(rootState)) {
                    rootState = su ? "su found" : "Not rooted";
                    updateBadge();
                }
            });
        }).start();
    }

    private void updateBadge() {
        if (rootBadge == null) return;
        int col = WARN;
        if ("Rooted".equals(rootState)) col = GREEN;
        else if ("Not rooted".equals(rootState) || "Root denied".equals(rootState)) col = DANGER;
        rootBadge.setText("ROOT: " + rootState.toUpperCase(Locale.US));
        rootBadge.setTextColor(BG);
        rootBadge.setBackground(round(col, dp(20)));
    }

    private void showTab(String name) {
        currentTab = name;
        String[] names = {"Dashboard", "Root Check", "Terminal", "Apps", "System Tools", "Phone Support", "About"};
        for (int i = 0; i < tabButtons.size(); i++) {
            boolean sel = names[i].equals(name);
            Button b = tabButtons.get(i);
            b.setBackground(round(sel ? ACCENT : CARD2, dp(20)));
            b.setTextColor(sel ? BG : TEXT);
        }
        content.removeAllViews();
        View v;
        switch (name) {
            case "Root Check": v = buildRootCheck(); break;
            case "Terminal": v = buildTerminal(); break;
            case "Apps": v = buildApps(); break;
            case "System Tools": v = buildTools(); break;
            case "Phone Support": v = buildPhoneSupport(); break;
            case "About": v = buildAbout(); break;
            default: v = buildDashboard(); break;
        }
        content.addView(v);
    }

    // ---------- UI helpers ----------

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        return g;
    }

    private TextView tv(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private Button btn(String s, int bg, int fg) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(fg);
        b.setBackground(round(bg, dp(12)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lp.setMargins(0, dp(5), 0, dp(5));
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, dp(16)));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(12));
        c.setLayoutParams(lp);
        return c;
    }

    private ScrollView scrollOf(LinearLayout inner) {
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(dp(14), dp(4), dp(14), dp(20));
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.addView(inner);
        return sv;
    }

    private TextView mono(String s) {
        TextView t = tv(s, 12.5f, TEXT, false);
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextIsSelectable(true);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private void confirm(String title, String msg, Runnable onYes) {
        new AlertDialog.Builder(this)
                .setTitle(title).setMessage(msg)
                .setPositiveButton("Yes, continue", (d, w) -> onYes.run())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showTextDialog(String title, String body) {
        TextView t = mono(body);
        t.setPadding(dp(18), dp(12), dp(18), dp(12));
        ScrollView sv = new ScrollView(this);
        sv.addView(t);
        new AlertDialog.Builder(this)
                .setTitle(title).setView(sv)
                .setPositiveButton("Close", null)
                .setNeutralButton("Copy", (d, w) -> copyText(body))
                .show();
    }

    private void copyText(String s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("QodoraRootToolkit", s));
            toast("Copied to clipboard");
        }
    }

    // ---------- shell execution ----------

    private static class Result {
        int exit = -1;
        String out = "";
    }

    /** Runs a command via "su -c" (root, system prompt) or "sh -c". Blocking; call off UI thread. */
    private Result runCmd(String cmd, boolean root, int timeoutSec) {
        Result r = new Result();
        Process p = null;
        try {
            ProcessBuilder pb = root
                    ? new ProcessBuilder("su", "-c", cmd)
                    : new ProcessBuilder("sh", "-c", cmd);
            pb.redirectErrorStream(true);
            p = pb.start();
            final Process proc = p;
            final StringBuilder sb = new StringBuilder();
            Thread reader = new Thread(() -> {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        synchronized (sb) { sb.append(line).append('\n'); }
                    }
                } catch (Exception ignored) { }
            });
            reader.setDaemon(true);
            reader.start();
            boolean done = p.waitFor(timeoutSec, TimeUnit.SECONDS);
            if (!done) {
                p.destroyForcibly();
                r.exit = -2;
                synchronized (sb) { r.out = sb.toString(); }
                r.out += "\n[Timed out after " + timeoutSec + "s]";
                return r;
            }
            reader.join(2000);
            r.exit = p.exitValue();
            synchronized (sb) { r.out = sb.toString(); }
        } catch (Exception e) {
            r.exit = -1;
            r.out = "Error: " + e.getMessage()
                    + (root ? "\n(su not found or root not available on this device)" : "");
        } finally {
            if (p != null) p.destroy();
        }
        return r;
    }

    private interface ResultCb { void onResult(Result r); }

    private void runAsync(String cmd, boolean root, int timeoutSec, ResultCb cb) {
        new Thread(() -> {
            Result r = runCmd(cmd, root, timeoutSec);
            runOnUiThread(() -> cb.onResult(r));
        }).start();
    }

    private boolean suBinaryPresent() {
        String[] paths = {"/system/bin/su", "/system/xbin/su", "/sbin/su",
                "/su/bin/su", "/system/su", "/data/adb/magisk/magisk",
                "/sbin/.magisk", "/data/adb/ksu", "/data/adb/ap"};
        for (String p : paths) {
            try { if (new File(p).exists()) return true; } catch (Exception ignored) { }
        }
        // "which su" via plain shell (no prompt)
        Result r = runCmd("which su; command -v su", false, 5);
        return r.out != null && r.out.trim().contains("su");
    }

    private boolean packageInstalled(String pkg) {
        try {
            getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String fmtBytes(long b) {
        if (b < 0) return "?";
        double gb = b / 1073741824.0;
        if (gb >= 1) return String.format(Locale.US, "%.2f GB", gb);
        return String.format(Locale.US, "%.0f MB", b / 1048576.0);
    }

    private static String fmtUptime(long ms) {
        long s = ms / 1000;
        return String.format(Locale.US, "%dd %dh %dm %ds",
                s / 86400, (s % 86400) / 3600, (s % 3600) / 60, s % 60);
    }

    // ---------- Dashboard ----------

    private View buildDashboard() {
        LinearLayout inner = new LinearLayout(this);
        LinearLayout c1 = card();
        c1.addView(tv("Device", 17, ACCENT, true));
        final TextView deviceTv = mono(dashboardText != null ? dashboardText : "Loading device info...");
        c1.addView(deviceTv);
        inner.addView(c1);

        LinearLayout c2 = card();
        c2.addView(tv("Root status", 17, ACCENT, true));
        c2.addView(tv("This app does not root your phone. It works fully only on a phone "
                + "you own that is already rooted (e.g. Magisk). Without root you can still "
                + "see device info and the app list.", 13, MUTED, false));
        Button check = btn("Go to Root Check", ACCENT, BG);
        check.setOnClickListener(v -> showTab("Root Check"));
        c2.addView(check);
        Button refresh = btn("Refresh device info", CARD2, TEXT);
        refresh.setOnClickListener(v -> { dashboardText = null; showTab("Dashboard"); });
        c2.addView(refresh);
        inner.addView(c2);

        if (dashboardText == null) {
            new Thread(() -> {
                String text = collectDeviceInfo();
                dashboardText = text;
                runOnUiThread(() -> { if ("Dashboard".equals(currentTab)) deviceTv.setText(text); });
            }).start();
        }
        return scrollOf(inner);
    }

    private String collectDeviceInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Manufacturer : ").append(Build.MANUFACTURER).append('\n');
        sb.append("Brand        : ").append(Build.BRAND).append('\n');
        sb.append("Model        : ").append(Build.MODEL).append('\n');
        sb.append("Device       : ").append(Build.DEVICE).append(" (").append(Build.PRODUCT).append(")\n");
        sb.append("Android      : ").append(Build.VERSION.RELEASE)
          .append("  (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Security patch: ").append(Build.VERSION.SECURITY_PATCH).append('\n');
        sb.append("Build type   : ").append(Build.TYPE).append(" / ").append(Build.TAGS).append('\n');
        sb.append("Build ID     : ").append(Build.DISPLAY).append('\n');
        sb.append("Fingerprint  : ").append(Build.FINGERPRINT).append('\n');
        StringBuilder abi = new StringBuilder();
        for (String a : Build.SUPPORTED_ABIS) { if (abi.length() > 0) abi.append(", "); abi.append(a); }
        sb.append("CPU ABI      : ").append(abi).append('\n');
        sb.append("CPU cores    : ").append(Runtime.getRuntime().availableProcessors()).append('\n');
        sb.append("Hardware     : ").append(Build.HARDWARE).append(" / ").append(Build.BOARD).append('\n');

        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            sb.append("RAM total    : ").append(fmtBytes(mi.totalMem)).append('\n');
            sb.append("RAM free     : ").append(fmtBytes(mi.availMem))
              .append(mi.lowMemory ? "  (LOW MEMORY)" : "").append('\n');
        }
        try {
            StatFs sf = new StatFs(Environment.getDataDirectory().getAbsolutePath());
            sb.append("Storage total: ").append(fmtBytes(sf.getTotalBytes())).append('\n');
            sb.append("Storage free : ").append(fmtBytes(sf.getAvailableBytes())).append('\n');
        } catch (Exception ignored) { }

        // Battery (sticky intent, no permission needed)
        try {
            Intent bi = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bi != null) {
                int level = bi.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bi.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int pct = (level >= 0 && scale > 0) ? (level * 100 / scale) : -1;
                int health = bi.getIntExtra(BatteryManager.EXTRA_HEALTH, 0);
                int temp = bi.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
                int status = bi.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
                String hs = health == BatteryManager.BATTERY_HEALTH_GOOD ? "Good"
                        : health == BatteryManager.BATTERY_HEALTH_OVERHEAT ? "Overheat"
                        : health == BatteryManager.BATTERY_HEALTH_DEAD ? "Dead"
                        : health == BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ? "Over voltage"
                        : health == BatteryManager.BATTERY_HEALTH_COLD ? "Cold" : "Unknown (" + health + ")";
                String ss = status == BatteryManager.BATTERY_STATUS_CHARGING ? "Charging"
                        : status == BatteryManager.BATTERY_STATUS_FULL ? "Full"
                        : status == BatteryManager.BATTERY_STATUS_DISCHARGING ? "Discharging"
                        : status == BatteryManager.BATTERY_STATUS_NOT_CHARGING ? "Not charging" : "Unknown";
                sb.append("Battery      : ").append(pct).append("%  ").append(ss).append('\n');
                sb.append("Battery health: ").append(hs).append('\n');
                sb.append("Battery temp : ").append(String.format(Locale.US, "%.1f C", temp / 10.0)).append('\n');
            }
        } catch (Exception ignored) { }

        sb.append("Uptime       : ").append(fmtUptime(SystemClock.elapsedRealtime())).append('\n');
        sb.append("Kernel       : ").append(System.getProperty("os.version", "?")).append('\n');

        // Plain-shell facts (no root prompt)
        Result sel = runCmd("getenforce 2>/dev/null", false, 5);
        sb.append("SELinux      : ").append(sel.out.trim().isEmpty() ? "unknown" : sel.out.trim()).append('\n');
        Result props = runCmd("getprop ro.boot.verifiedbootstate; getprop ro.boot.flash.locked; "
                + "getprop ro.boot.vbmeta.device_state; getprop ro.build.version.incremental", false, 5);
        String[] lines = props.out.split("\n");
        sb.append("Verified boot: ").append(lines.length > 0 && !lines[0].trim().isEmpty() ? lines[0].trim() : "unknown").append('\n');
        sb.append("Flash locked : ").append(lines.length > 1 && !lines[1].trim().isEmpty() ? lines[1].trim() : "unknown")
          .append("  (1=locked, 0=unlocked)\n");
        sb.append("Device state : ").append(lines.length > 2 && !lines[2].trim().isEmpty() ? lines[2].trim() : "unknown").append('\n');
        return sb.toString().trim();
    }

    // ---------- Root Check ----------

    private View buildRootCheck() {
        LinearLayout inner = new LinearLayout(this);
        LinearLayout c = card();
        c.addView(tv("Root Check", 17, ACCENT, true));
        c.addView(tv("Passive checks never show a root prompt. \"Request Root\" runs "
                + "su -c id - your Magisk (or other root manager) will ask you to grant or deny. "
                + "Only grant on a phone you own.", 13, MUTED, false));
        final TextView out = mono(rootCheckText != null ? rootCheckText : "Running passive checks...");
        out.setPadding(0, dp(10), 0, dp(6));
        c.addView(out);
        Button req = btn("Request Root  (su -c id)", ACCENT, BG);
        req.setOnClickListener(v -> {
            out.setText(out.getText() + "\n\nRequesting root... check the Magisk prompt.");
            runAsync("id", true, 30, r -> {
                boolean ok = r.exit == 0 && r.out.contains("uid=0");
                rootState = ok ? "Rooted" : (suBinaryPresentCached() ? "Root denied" : "Not rooted");
                updateBadge();
                String msg = "\n\n--- su -c id ---\nexit=" + r.exit + "\n" + r.out.trim()
                        + (ok ? "\n\nROOT GRANTED: uid=0. Full toolkit features are available."
                              : "\n\nRoot NOT granted. The phone may not be rooted, or you denied the prompt. "
                                + "Non-root features (device info, app list, shell terminal) still work.");
                rootCheckText = out.getText().toString() + msg;
                out.setText(rootCheckText);
            });
        });
        c.addView(req);
        Button again = btn("Re-run passive checks", CARD2, TEXT);
        again.setOnClickListener(v -> { rootCheckText = null; showTab("Root Check"); });
        c.addView(again);
        inner.addView(c);

        if (rootCheckText == null) {
            new Thread(() -> {
                String text = passiveRootReport();
                rootCheckText = text;
                runOnUiThread(() -> { if ("Root Check".equals(currentTab)) out.setText(text); });
            }).start();
        }
        return scrollOf(inner);
    }

    private Boolean suCached = null;
    private boolean suBinaryPresentCached() {
        if (suCached == null) suCached = suBinaryPresent();
        return suCached;
    }

    private String passiveRootReport() {
        StringBuilder sb = new StringBuilder();
        String[] paths = {"/system/bin/su", "/system/xbin/su", "/sbin/su",
                "/su/bin/su", "/system/su", "/data/adb/magisk/magisk",
                "/data/adb/ksu", "/data/adb/ap", "/system/xbin/busybox", "/system/bin/busybox"};
        boolean anySu = false;
        for (String p : paths) {
            boolean e = false;
            try { e = new File(p).exists(); } catch (Exception ignored) { }
            if (e && p.endsWith("/su")) anySu = true;
            sb.append(e ? "[FOUND] " : "[  -  ] ").append(p).append('\n');
        }
        Result which = runCmd("which su; command -v su; ls -l /system/bin/su /system/xbin/su 2>/dev/null", false, 5);
        sb.append("\nwhich su:\n").append(which.out.trim().isEmpty() ? "(not in PATH)" : which.out.trim()).append('\n');
        if (which.out.contains("su")) anySu = true;
        suCached = anySu;

        sb.append("\nMagisk app (com.topjohnwu.magisk): ")
          .append(packageInstalled("com.topjohnwu.magisk") ? "INSTALLED" : "not found").append('\n');
        sb.append("KernelSU app (me.weishu.kernelsu): ")
          .append(packageInstalled("me.weishu.kernelsu") ? "INSTALLED" : "not found").append('\n');
        sb.append("APatch app (me.bmax.apatch): ")
          .append(packageInstalled("me.bmax.apatch") ? "INSTALLED" : "not found").append('\n');
        sb.append("Build tags: ").append(Build.TAGS)
          .append(Build.TAGS != null && Build.TAGS.contains("test-keys")
                  ? "  (test-keys: custom/rooted build sign)" : "  (release-keys: stock sign)").append('\n');
        Result sel = runCmd("getenforce 2>/dev/null", false, 5);
        sb.append("SELinux: ").append(sel.out.trim().isEmpty() ? "unknown" : sel.out.trim()).append('\n');
        sb.append("\nPassive result: ").append(anySu
                ? "su binary found - tap \"Request Root\" to confirm uid=0."
                : "no su binary found - this phone is probably NOT rooted. "
                  + "This app cannot root it; rooting is done outside this app, at your own risk, on your own phone.");
        return sb.toString();
    }

    // ---------- Terminal ----------

    private View buildTerminal() {
        LinearLayout inner = new LinearLayout(this);
        LinearLayout c = card();
        c.addView(tv("Root Terminal", 17, ACCENT, true));
        TextView warn = tv("WARNING: root commands can damage Android if misused. "
                + "Only run commands you understand, on your own phone. "
                + "You will be asked to confirm before every root (su) command.",
                13, WARN, false);
        c.addView(warn);

        final EditText input = new EditText(this);
        input.setHint("Type a command, e.g. id");
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setTypeface(Typeface.MONOSPACE);
        input.setSingleLine(false);
        input.setBackground(round(CARD2, dp(10)));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.setMargins(0, dp(10), 0, dp(4));
        input.setLayoutParams(ilp);
        c.addView(input);

        // Preset chips
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        String[] presets = {"id", "getenforce", "df -h", "free -m",
                "pm list packages | head -n 20", "getprop ro.build.fingerprint",
                "cat /proc/meminfo | head", "uptime"};
        for (final String p : presets) {
            Button chip = new Button(this);
            chip.setText(p);
            chip.setAllCaps(false);
            chip.setTextSize(12);
            chip.setTextColor(ACCENT);
            chip.setBackground(round(CARD2, dp(18)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
            lp.setMargins(dp(3), dp(4), dp(3), dp(4));
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> input.setText(p));
            chips.addView(chip);
        }
        hsv.addView(chips);
        c.addView(hsv);

        final TextView out = mono(terminalLog.isEmpty()
                ? "Output will appear here." : terminalLog);
        out.setBackground(round(0xFF050A14, dp(10)));
        out.setPadding(dp(12), dp(10), dp(12), dp(10));
        ScrollView outScroll = new ScrollView(this);
        outScroll.addView(out);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(300));
        olp.setMargins(0, dp(8), 0, dp(4));
        outScroll.setLayoutParams(olp);

        Button runRoot = btn("Run as ROOT (su)", ACCENT, BG);
        runRoot.setOnClickListener(v -> {
            String cmd = input.getText().toString().trim();
            if (cmd.isEmpty()) { toast("Type a command first"); return; }
            confirm("Run as root?",
                    "Command:\n\n" + cmd + "\n\nThis runs with full root (uid=0) after the Magisk prompt. "
                            + "A wrong command can break Android. Continue?",
                    () -> execTerminal(cmd, true, out, outScroll));
        });
        c.addView(runRoot);
        Button runShell = btn("Run as shell (no root)", CARD2, TEXT);
        runShell.setOnClickListener(v -> {
            String cmd = input.getText().toString().trim();
            if (cmd.isEmpty()) { toast("Type a command first"); return; }
            execTerminal(cmd, false, out, outScroll);
        });
        c.addView(runShell);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button clear = btn("Clear", CARD2, TEXT);
        clear.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));
        clear.setOnClickListener(v -> { terminalLog = ""; out.setText("Output cleared."); });
        Button copy = btn("Copy output", CARD2, TEXT);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(48), 1f);
        clp.setMargins(dp(8), 0, 0, 0);
        copy.setLayoutParams(clp);
        copy.setOnClickListener(v -> copyText(terminalLog));
        row.addView(clear);
        row.addView(copy);
        c.addView(row);
        c.addView(outScroll);
        inner.addView(c);
        return scrollOf(inner);
    }

    private void execTerminal(String cmd, boolean root, TextView out, ScrollView outScroll) {
        terminalLog += "\n$ " + (root ? "[su] " : "[sh] ") + cmd + "\n...running...\n";
        out.setText(terminalLog);
        outScroll.post(() -> outScroll.fullScroll(View.FOCUS_DOWN));
        runAsync(cmd, root, 60, r -> {
            terminalLog = terminalLog.replace("...running...\n", "")
                    + (r.out.trim().isEmpty() ? "(no output)" : r.out.trim())
                    + "\n[exit=" + r.exit + "]\n";
            if ("Terminal".equals(currentTab)) {
                out.setText(terminalLog);
                outScroll.post(() -> outScroll.fullScroll(View.FOCUS_DOWN));
            }
        });
    }

    // ---------- App Manager ----------

    private View buildApps() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(BG);
        layout.setPadding(dp(14), dp(4), dp(14), dp(10));

        TextView head = tv("App Manager", 17, ACCENT, true);
        layout.addView(head);
        TextView note = tv("Tap an app for actions. Force Stop / Disable / Clear Cache need root. "
                + "Critical system packages are protected and cannot be disabled here.",
                12.5f, MUTED, false);
        note.setPadding(0, dp(2), 0, dp(8));
        layout.addView(note);

        final EditText search = new EditText(this);
        search.setHint("Search by name or package...");
        search.setTextColor(TEXT);
        search.setHintTextColor(MUTED);
        search.setBackground(round(CARD, dp(10)));
        search.setPadding(dp(12), dp(10), dp(12), dp(10));
        layout.addView(search);

        final TextView count = tv("Loading apps...", 12, MUTED, false);
        count.setPadding(0, dp(8), 0, dp(4));
        layout.addView(count);

        final ListView list = new ListView(this);
        list.setDividerHeight(dp(1));
        list.setBackgroundColor(BG);
        layout.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        final List<AppItem> shown = new ArrayList<>();
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, new ArrayList<String>()) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView t = (TextView) super.getView(pos, convert, parent);
                t.setTextColor(TEXT);
                t.setTextSize(13.5f);
                t.setPadding(dp(10), dp(10), dp(10), dp(10));
                t.setBackground(round(CARD, dp(10)));
                return t;
            }
        };
        list.setAdapter(adapter);

        Runnable applyFilter = () -> {
            String q = search.getText().toString().trim().toLowerCase(Locale.US);
            shown.clear();
            adapter.clear();
            if (allApps != null) {
                for (AppItem a : allApps) {
                    if (q.isEmpty() || a.label.toLowerCase(Locale.US).contains(q)
                            || a.pkg.toLowerCase(Locale.US).contains(q)) {
                        shown.add(a);
                        adapter.add(a.label + "  [" + (a.system ? "SYSTEM" : "USER")
                                + (a.enabled ? "" : " - DISABLED") + "]\n"
                                + a.pkg + "  v" + a.version);
                    }
                }
            }
            adapter.notifyDataSetChanged();
            count.setText(shown.size() + " apps" + (allApps == null ? " (loading...)" : " of " + allApps.size()));
        };

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilter.run(); }
            public void afterTextChanged(Editable s) { }
        });

        list.setOnItemClickListener((parent, view, pos, id) -> {
            if (pos < shown.size()) showAppActions(shown.get(pos));
        });

        if (allApps == null) {
            new Thread(() -> {
                List<AppItem> apps = loadApps();
                runOnUiThread(() -> {
                    allApps = apps;
                    if ("Apps".equals(currentTab)) applyFilter.run();
                });
            }).start();
        } else {
            applyFilter.run();
        }
        return layout;
    }

    private List<AppItem> loadApps() {
        List<AppItem> result = new ArrayList<>();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> infos = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo ai : infos) {
            AppItem a = new AppItem();
            CharSequence label = pm.getApplicationLabel(ai);
            a.label = label != null ? label.toString() : ai.packageName;
            a.pkg = ai.packageName;
            a.system = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            a.enabled = ai.enabled;
            a.sourceDir = ai.sourceDir;
            a.version = "?";
            try {
                PackageInfo pi = pm.getPackageInfo(ai.packageName, 0);
                if (pi.versionName != null) a.version = pi.versionName;
            } catch (Exception ignored) { }
            result.add(a);
        }
        Collections.sort(result, (x, y) -> {
            if (x.system != y.system) return x.system ? 1 : -1; // user apps first
            return x.label.compareToIgnoreCase(y.label);
        });
        return result;
    }

    private boolean validPkg(String pkg) {
        return pkg != null && pkg.matches("[A-Za-z0-9_.]+");
    }

    private void showAppActions(final AppItem a) {
        String[] actions = {
            "Open app", "App info (Settings)",
            "Force Stop (root)",
            a.enabled ? "Disable app (root)" : "Enable app (root)",
            "Clear cache (root)",
            "Extract APK to Download/QodoraRootToolkit"
        };
        new AlertDialog.Builder(this)
                .setTitle(a.label)
                .setMessage(a.pkg + "\nv" + a.version + "  -  " + (a.system ? "System app" : "User app")
                        + (a.enabled ? "" : "  -  DISABLED")
                        + (CRITICAL.contains(a.pkg) ? "\n\nProtected critical package: disable is blocked." : ""))
                .setItems(actions, (d, which) -> {
                    switch (which) {
                        case 0: openApp(a); break;
                        case 1: appInfo(a); break;
                        case 2: rootAppAction(a, "Force Stop",
                                "am force-stop " + a.pkg); break;
                        case 3: toggleDisable(a); break;
                        case 4: confirm("Clear cache?",
                                "Delete cache of " + a.label + " (" + a.pkg + ")?\n"
                                        + "App data is NOT deleted, only cache.",
                                () -> rootAppAction(a, "Clear Cache",
                                        "rm -rf /data/data/" + a.pkg + "/cache/* "
                                        + "/data/user/0/" + a.pkg + "/cache/* "
                                        + "/sdcard/Android/data/" + a.pkg + "/cache/*; echo cache-cleared"));
                            break;
                        case 5: extractApk(a); break;
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void openApp(AppItem a) {
        Intent i = getPackageManager().getLaunchIntentForPackage(a.pkg);
        if (i == null) { toast("This app has no launchable screen"); return; }
        try { startActivity(i); } catch (Exception e) { toast("Cannot open: " + e.getMessage()); }
    }

    private void appInfo(AppItem a) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + a.pkg));
            startActivity(i);
        } catch (Exception e) { toast("Cannot open App info: " + e.getMessage()); }
    }

    private void rootAppAction(AppItem a, String name, String cmd) {
        if (!validPkg(a.pkg)) { toast("Invalid package name"); return; }
        toast(name + ": waiting for root prompt...");
        runAsync(cmd, true, 30, r -> {
            if (r.exit == 0) {
                toast(name + " done: " + a.label);
                showTextDialog(name + " - " + a.label,
                        "Command: " + cmd + "\nexit=0\n" + r.out.trim());
            } else {
                showTextDialog(name + " failed",
                        "Command: " + cmd + "\nexit=" + r.exit + "\n" + r.out.trim()
                                + "\n\nRoot may be denied or this phone is not rooted. "
                                + "Check the Root Check tab.");
            }
            allApps = null; // refresh enabled states next visit
        });
    }

    private void toggleDisable(final AppItem a) {
        if (CRITICAL.contains(a.pkg)) {
            new AlertDialog.Builder(this)
                    .setTitle("Protected package")
                    .setMessage(a.pkg + " is a critical system package. Disabling it can make "
                            + "the phone unusable, so Qodora Root Toolkit blocks it. "
                            + "No change was made.")
                    .setPositiveButton("OK", null).show();
            return;
        }
        if (a.enabled) {
            confirm("Disable " + a.label + "?",
                    a.pkg + "\n\nThe app will stop working until you enable it again here "
                            + "(pm disable-user, reversible). "
                            + (a.system ? "This is a SYSTEM app - disabling the wrong system app can cause boot problems. " : "")
                            + "Continue?",
                    () -> rootAppAction(a, "Disable",
                            "pm disable-user --user 0 " + a.pkg));
        } else {
            confirm("Enable " + a.label + "?",
                    a.pkg + "\n\nRe-enable this app?",
                    () -> rootAppAction(a, "Enable", "pm enable " + a.pkg));
        }
    }

    private void extractApk(final AppItem a) {
        if (a.sourceDir == null) { toast("APK path not found"); return; }
        requestLegacyStorageIfNeeded();
        String fileName = a.pkg + "-" + a.version + ".apk";
        toast("Extracting APK...");
        new Thread(() -> {
            String msg;
            try {
                File src = new File(a.sourceDir);
                long size = src.length();
                String where = saveToDownloads(fileName, "application/vnd.android.package-archive",
                        out -> {
                            try (InputStream in = new FileInputStream(src)) {
                                byte[] buf = new byte[65536];
                                int n;
                                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                            }
                        });
                msg = "Extracted:\n" + fileName + "\nSize: " + fmtBytes(size)
                        + "\nSaved to: " + where
                        + "\n\nNote: split-APK apps also need their split files; "
                        + "this copies the base APK (sourceDir).";
            } catch (Exception e) {
                msg = "Extract failed: " + e.getMessage();
            }
            final String m = msg;
            runOnUiThread(() -> showTextDialog("Extract APK - " + a.label, m));
        }).start();
    }

    private interface StreamWriter { void write(OutputStream out) throws Exception; }

    /**
     * Android 8-9 (API 26-28) needs the runtime storage permission to write to
     * public Download/. Ask for it (no-op on Android 10+, where MediaStore
     * Downloads needs no permission). If denied, saveToDownloads falls back to
     * the app-specific external folder, which needs no permission on any brand.
     */
    private void requestLegacyStorageIfNeeded() {
        if (Build.VERSION.SDK_INT < 29
                && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            try {
                requestPermissions(new String[]{
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1001);
            } catch (Exception ignored) { }
        }
    }

    /**
     * Saves into Download/QodoraRootToolkit/.
     * Android 10+ (API 29+): MediaStore.Downloads (guarded - that API does not
     * exist on Android 8/9, so it is only touched inside the SDK>=29 branch).
     * Android 8/9: public Download/ if the storage permission was granted,
     * otherwise the app-specific external folder (no permission needed).
     * Any MediaStore/OEM failure also falls back to the app-specific folder,
     * so export works on every brand (incl. Huawei/Honor without GMS).
     */
    private String saveToDownloads(String fileName, String mime, StreamWriter writer) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/QodoraRootToolkit");
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("MediaStore insert failed");
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new Exception("Cannot open output stream");
                    writer.write(out);
                }
                return "Download/QodoraRootToolkit/" + fileName;
            } catch (Exception mediaStoreFailed) {
                // Fall through to app-specific storage below.
            }
        } else if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "QodoraRootToolkit");
            if (dir.exists() || dir.mkdirs()) {
                File f = new File(dir, fileName);
                try (OutputStream out = new FileOutputStream(f)) { writer.write(out); }
                return f.getAbsolutePath();
            }
            // Fall through to app-specific storage below.
        }
        File base = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (base == null) base = getFilesDir();
        File dir = new File(base, "QodoraRootToolkit");
        if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot create " + dir);
        File f = new File(dir, fileName);
        try (OutputStream out = new FileOutputStream(f)) { writer.write(out); }
        return f.getAbsolutePath()
                + "  (app folder - grant storage permission on Android 8/9 for public Download/)";
    }

    // ---------- System Tools ----------

    private View buildTools() {
        LinearLayout inner = new LinearLayout(this);
        LinearLayout c = card();
        c.addView(tv("System Tools", 17, ACCENT, true));
        c.addView(tv("Reboot actions need root and ask twice. Save your work first.",
                13, MUTED, false));

        Button reboot = btn("Reboot (root)", CARD2, TEXT);
        reboot.setOnClickListener(v -> doubleConfirmReboot("Reboot", "reboot"));
        c.addView(reboot);
        Button recovery = btn("Reboot to Recovery (root)", CARD2, TEXT);
        recovery.setOnClickListener(v -> doubleConfirmReboot("Reboot to Recovery", "reboot recovery"));
        c.addView(recovery);
        Button bootloader = btn("Reboot to Bootloader (root)", CARD2, WARN);
        bootloader.setOnClickListener(v -> doubleConfirmReboot("Reboot to Bootloader", "reboot bootloader"));
        c.addView(bootloader);
        inner.addView(c);

        LinearLayout c2 = card();
        c2.addView(tv("Inspect system", 17, ACCENT, true));
        Button hosts = btn("View /system/etc/hosts", CARD2, TEXT);
        hosts.setOnClickListener(v -> runAsync("cat /system/etc/hosts", false, 10,
                r -> showTextDialog("/system/etc/hosts",
                        r.out.trim().isEmpty() ? "(empty or unreadable)\nexit=" + r.exit : r.out.trim())));
        c2.addView(hosts);
        Button props = btn("View system properties (getprop)", CARD2, TEXT);
        props.setOnClickListener(v -> runAsync("getprop", false, 10,
                r -> showTextDialog("getprop (build.prop values)",
                        r.out.trim().isEmpty() ? "(no output)\nexit=" + r.exit : r.out.trim())));
        c2.addView(props);
        Button buildProp = btn("View /system/build.prop (root if needed)", CARD2, TEXT);
        buildProp.setOnClickListener(v -> runAsync(
                "cat /system/build.prop 2>/dev/null || cat /system/system/build.prop 2>/dev/null || echo 'build.prop not readable without root - try Terminal: su cat'",
                false, 10,
                r -> showTextDialog("/system/build.prop", r.out.trim())));
        c2.addView(buildProp);
        inner.addView(c2);

        LinearLayout c3 = card();
        c3.addView(tv("Report", 17, ACCENT, true));
        c3.addView(tv("Full device + root report (.txt) saved to Download/QodoraRootToolkit/, "
                + "with a share option. The report contains device model/build info - "
                + "check it before sharing publicly.", 13, MUTED, false));
        Button export = btn("Export device + root report", ACCENT, BG);
        export.setOnClickListener(v -> exportReport());
        c3.addView(export);
        inner.addView(c3);
        return scrollOf(inner);
    }

    private void doubleConfirmReboot(String name, String cmd) {
        confirm(name + "?",
                "The phone will " + name.toLowerCase(Locale.US) + " now. "
                        + "Unsaved work will be lost. Root (Magisk) approval is required.",
                () -> confirm("Are you really sure?",
                        "Last chance - tap \"Yes, continue\" to run:\n\nsu -c " + cmd,
                        () -> {
                            toast(name + ": waiting for root prompt...");
                            runAsync(cmd, true, 20, r -> showTextDialog(name + " result",
                                    "exit=" + r.exit + "\n" + r.out.trim()
                                            + "\n\nIf the phone did not reboot, root was probably denied "
                                            + "or this phone is not rooted."));
                        }));
    }

    private void exportReport() {
        requestLegacyStorageIfNeeded();
        toast("Building report...");
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Qodora Root Toolkit v1.1.1 - Device + Root Report\n");
            sb.append("Generated: ").append(new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())).append('\n');
            sb.append("Developed by Shiboshree Roy, Qodora Software Solution Service Ltd.\n");
            sb.append("========================================\n\n[DEVICE]\n");
            sb.append(collectDeviceInfo()).append("\n\n[ROOT - passive checks]\n");
            sb.append(passiveRootReport()).append("\n\n[ROOT STATE IN APP]\n").append(rootState).append('\n');
            sb.append("\n[NOTE]\nThis app does not root any phone. It only detects root and, "
                    + "after explicit user tap + system su prompt, runs admin actions on the "
                    + "user's own already-rooted device.\n");
            final String report = sb.toString();
            String fileName = "qodora-root-report-"
                    + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
            String saved;
            try {
                saved = saveToDownloads(fileName, "text/plain",
                        out -> out.write(report.getBytes(StandardCharsets.UTF_8)));
            } catch (Exception e) {
                saved = "Save failed: " + e.getMessage();
            }
            final String savedMsg = saved;
            runOnUiThread(() -> {
                new AlertDialog.Builder(this)
                        .setTitle("Report exported")
                        .setMessage("Saved to: " + savedMsg)
                        .setPositiveButton("Close", null)
                        .setNeutralButton("Share report", (d, w) -> {
                            Intent share = new Intent(Intent.ACTION_SEND);
                            share.setType("text/plain");
                            share.putExtra(Intent.EXTRA_SUBJECT, "Qodora Root Toolkit report");
                            share.putExtra(Intent.EXTRA_TEXT, report);
                            startActivity(Intent.createChooser(share, "Share report"));
                        })
                        .show();
            });
        }).start();
    }


    // ---------- Phone Support (v1.1.0 Universal Phone Support) ----------

    private View buildPhoneSupport() {
        LinearLayout inner = new LinearLayout(this);

        // This device verdict
        LinearLayout c1 = card();
        c1.addView(tv("This phone", 17, ACCENT, true));
        StringBuilder abi = new StringBuilder();
        for (String a : Build.SUPPORTED_ABIS) { if (abi.length() > 0) abi.append(", "); abi.append(a); }
        boolean supported = Build.VERSION.SDK_INT >= 26;
        boolean gms = packageInstalled("com.google.android.gms");
        TextView verdict = tv(supported ? "SUPPORTED" : "NOT SUPPORTED",
                20, supported ? GREEN : DANGER, true);
        verdict.setPadding(0, dp(6), 0, dp(4));
        c1.addView(verdict);
        c1.addView(mono(
                "Brand        : " + Build.BRAND + "\n"
                + "Manufacturer : " + Build.MANUFACTURER + "\n"
                + "Model        : " + Build.MODEL + "\n"
                + "Device       : " + Build.DEVICE + "\n"
                + "Android      : " + Build.VERSION.RELEASE + "  (API " + Build.VERSION.SDK_INT + ")\n"
                + "CPU ABI      : " + abi + "\n"
                + "Google Play Services: " + (gms ? "present" : "not present")
                + " (not required by this app)\n"
                + "Root state   : " + rootState));
        c1.addView(tv("Non-root features (device info, root check, app list, shell terminal, "
                + "APK extract, report) work on every supported phone. Full root features "
                + "additionally need this phone to be already rooted (e.g. Magisk) and your "
                + "grant at the su prompt - on any brand. This app does not root any phone.",
                13, MUTED, false));
        inner.addView(c1);

        // Universal rules
        LinearLayout c2 = card();
        c2.addView(tv("Universal support rules", 17, ACCENT, true));
        c2.addView(tv(
                "- Android 8.0 (API 26) or newer - all brands, all models.\n"
                + "- ARM64, ARM32 and x86/x86_64: this APK contains no native (.so) code, "
                + "so one APK fits every CPU (Snapdragon, MediaTek, Exynos, Tensor, Kirin, Unisoc).\n"
                + "- No Google Play Services dependency: sideloads and runs on Huawei/Honor "
                + "and other no-GMS phones.\n"
                + "- Apple iPhone / iOS is NOT supported. An APK is Android-only and cannot "
                + "run on iPhone 11-17 or any iOS device. There is no iOS version of this app.",
                13.5f, TEXT, false));
        inner.addView(c2);

        // Supported brands
        LinearLayout c3 = card();
        c3.addView(tv("Supported Android brands & example models", 17, ACCENT, true));
        c3.addView(tv("Examples only - any other Android 8.0+ model from these or other "
                + "brands is equally supported.", 12.5f, MUTED, false));
        TextView brands = mono(
                "Samsung   : Galaxy S24, S25, A15, A55, M15, Z Fold 6\n"
                + "Xiaomi    : Redmi Note 13, Note 14, Xiaomi 14, 15\n"
                + "Redmi     : 9A, 10, 12, 13C, Note 12, Note 13\n"
                + "OPPO      : A18, A38, A58, Reno 11, Reno 12\n"
                + "Vivo      : Y17s, Y27, Y28, V30, V40\n"
                + "Realme    : C53, C55, C67, 11 Pro, 12 Pro\n"
                + "OnePlus   : Nord CE 3, Nord 4, 12, 13\n"
                + "Google    : Pixel 6, 7, 8, 9, 10\n"
                + "Huawei    : P30, P40, Pura 70, Nova 12\n"
                + "Motorola  : G54, G84, Edge 50\n"
                + "Nokia     : G42, G60, C32\n"
                + "Tecno     : Spark 20, Spark 30, Camon 30, Phantom\n"
                + "Infinix   : Hot 40, Hot 50, Note 40, Zero 40\n"
                + "Honor     : X7b, X9b, 200, Magic 6\n"
                + "Sony      : Xperia 1, 5, 10\n"
                + "ASUS      : ROG Phone, Zenfone\n"
                + "Nothing   : Phone (1), Phone (2), Phone (3)\n"
                + "Apple     : iPhone 11-17 - NOT SUPPORTED (iOS, APK cannot run)");
        brands.setPadding(0, dp(8), 0, 0);
        c3.addView(brands);
        inner.addView(c3);

        // Brand-specific honest notes (no rooting instructions)
        LinearLayout c4 = card();
        c4.addView(tv("Brand notes (honest limits)", 17, ACCENT, true));
        c4.addView(tv(
                "Samsung: rooting trips the Knox warranty bit permanently; Knox/secure-folder "
                + "and some banking features may stop working, and warranty may be refused.\n\n"
                + "Xiaomi / Redmi / POCO: bootloader unlocking is account- and wait-based and "
                + "HyperOS-era rules are stricter; availability varies by model/region.\n\n"
                + "OPPO / Realme / OnePlus: official bootloader unlock and root availability "
                + "vary a lot by model, region and carrier; some models cannot be unlocked.\n\n"
                + "Vivo / iQOO: many models have no official bootloader unlock, so root may "
                + "simply be unavailable - non-root features still work.\n\n"
                + "Huawei / Honor: newer Huawei models generally have no official bootloader "
                + "unlock. Many Huawei phones ship without Google Play Services - this app "
                + "needs none and sideloads fine.\n\n"
                + "Google Pixel: generally the most open Magisk ecosystem, but root is still "
                + "entirely at your own risk.\n\n"
                + "Motorola / Nokia / Sony / ASUS / Nothing / Tecno / Infinix: unlock/root "
                + "availability varies by exact model and carrier. Chipset brand does not "
                + "affect this APK (no native code).\n\n"
                + "Carrier-locked or company-managed (MDM) phones may block sideloading or "
                + "root regardless of brand. Root features depend on the root already present "
                + "on the phone, not on this list.",
                13, TEXT, false));
        inner.addView(c4);
        return scrollOf(inner);
    }

    // ---------- About ----------

    private View buildAbout() {
        LinearLayout inner = new LinearLayout(this);
        LinearLayout c = card();
        c.addView(tv("About", 17, ACCENT, true));
        TextView body = tv(
                "Qodora Root Toolkit v1.1.1 - Universal Phone Support\n"
                + "Developed by Shiboshree Roy\n"
                + "Qodora Software Solution Service Ltd.\n\n"
                + "WHAT THIS APP IS\n"
                + "A legitimate root utility for a phone YOU OWN that is ALREADY rooted "
                + "(for example with Magisk). It detects root status and, only after your "
                + "explicit tap and the system su prompt, runs admin actions on your own device: "
                + "root terminal, app force-stop/disable/enable/clear-cache, APK extraction, "
                + "reboot options and a device report.\n\n"
                + "WHAT THIS APP IS NOT\n"
                + "It does NOT root any phone. It contains no exploit, no one-click rooter, "
                + "no bootloader/FRP/security bypass, no credential theft, no spyware and "
                + "no remote access. Do not use it on someone else's phone.\n\n"
                + "HONEST LIMITS\n"
                + "- Full features need an already-rooted phone and your Magisk grant.\n"
                + "- Without root: device info, passive root check, app list, shell terminal, "
                + "hosts/getprop view and APK extraction still work.\n"
                + "- Critical system packages (SystemUI, Phone, Settings, launcher, Magisk, "
                + "this app, etc.) are blocklisted and cannot be disabled here.\n"
                + "- Disabling the wrong system app or running a wrong root command can still "
                + "break Android. Back up first; you use root at your own risk.\n"
                + "- Debug-signed build: Android will ask to allow install from unknown sources "
                + "and may show a Play Protect prompt. That is expected for a sideloaded APK.\n\n"
                + "UNIVERSAL PHONE SUPPORT (v1.1.0)\n"
                + "Runs on Android 8.0+ phones of all brands - Samsung, Xiaomi/Redmi, OPPO, "
                + "Vivo, Realme, OnePlus, Google Pixel, Huawei, Motorola, Nokia, Tecno, "
                + "Infinix, Honor, Sony, ASUS, Nothing and more. ARM64 / ARM32 / x86, "
                + "no Google Play Services needed (works sideloaded on Huawei/Honor). "
                + "See the Phone Support tab for the full list.\n"
                + "Apple iPhone / iOS is NOT supported: an APK is Android-only and cannot "
                + "run on iOS.\n\n"
                + "Package: com.qodora.roottoolkit\n"
                + "Min Android: 8.0 (API 26)  -  Target: Android 14 (API 34)",
                13.5f, TEXT, false);
        body.setLineSpacing(0, 1.2f);
        c.addView(body);
        inner.addView(c);
        return scrollOf(inner);
    }
}
