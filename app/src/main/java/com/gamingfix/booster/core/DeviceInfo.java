package com.gamingfix.booster.core;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.BatteryManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;

import java.util.Locale;

/** Leituras reais do aparelho. Nada aqui é estimado. */
public final class DeviceInfo {

    private DeviceInfo() {}

    public static String hardwareSummary(Context c) {
        StringBuilder sb = new StringBuilder();
        sb.append("Modelo: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Sistema: ").append(Build.DISPLAY).append('\n');
        sb.append("Processador: ").append(cpuName()).append('\n');
        sb.append("Núcleos: ").append(Runtime.getRuntime().availableProcessors()).append('\n');
        sb.append(displaySummary(c));
        return sb.toString();
    }

    public static String liveStatus(Context c) {
        ActivityManager.MemoryInfo mi = memory(c);
        long total = mi.totalMem;
        long avail = mi.availMem;
        long used = total - avail;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "RAM total: %.2f GB\n", toGb(total)));
        sb.append(String.format(Locale.US, "RAM usada: %.2f GB\n", toGb(used)));
        sb.append(String.format(Locale.US, "RAM disponível: %.2f GB\n", toGb(avail)));
        float t = batteryTemp(c);
        sb.append(t > 0
                ? String.format(Locale.US, "Temperatura (bateria): %.1f °C\n", t)
                : "Temperatura (bateria): indisponível\n");
        sb.append(String.format(Locale.US, "Taxa de atualização atual: %.0f Hz", currentHz(c)));
        return sb.toString();
    }

    private static String cpuName() {
        if (Build.VERSION.SDK_INT >= 31
                && Build.SOC_MODEL != null
                && !Build.SOC_MODEL.isEmpty()
                && !"unknown".equalsIgnoreCase(Build.SOC_MODEL)) {
            return Build.SOC_MANUFACTURER + " " + Build.SOC_MODEL;
        }
        return Build.HARDWARE;
    }

    private static Display defaultDisplay(Context c) {
        DisplayManager dm = (DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE);
        return dm.getDisplay(Display.DEFAULT_DISPLAY);
    }

    private static float currentHz(Context c) {
        return defaultDisplay(c).getRefreshRate();
    }

    private static String displaySummary(Context c) {
        Display d = defaultDisplay(c);
        Display.Mode mode = d.getMode();
        DisplayMetrics dm = c.getResources().getDisplayMetrics();
        StringBuilder sb = new StringBuilder();
        sb.append("Resolução: ").append(mode.getPhysicalWidth()).append(" x ")
                .append(mode.getPhysicalHeight()).append('\n');
        sb.append("Densidade: ").append(dm.densityDpi).append(" DPI\n");
        sb.append("Taxas suportadas:");
        java.util.TreeSet<Integer> rates = new java.util.TreeSet<>();
        for (Display.Mode m : d.getSupportedModes()) {
            rates.add(Math.round(m.getRefreshRate()));
        }
        for (int r : rates) {
            sb.append(' ').append(r).append(" Hz");
        }
        return sb.toString();
    }

    private static ActivityManager.MemoryInfo memory(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return mi;
    }

    private static float batteryTemp(Context c) {
        Intent i = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return -1f;
        int raw = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        return raw < 0 ? -1f : raw / 10f;
    }

    private static double toGb(long bytes) {
        return bytes / (1024.0 * 1024.0 * 1024.0);
    }
}
