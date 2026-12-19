package com.gamingfix.booster.core;

import android.content.Context;
import android.content.pm.PackageManager;

import rikka.shizuku.Shizuku;

/** Detecção e permissão do Shizuku. */
public final class ShizukuManager {

    public static final String PACKAGE = "moe.shizuku.privileged.api";
    public static final int REQUEST_CODE = 1001;

    private ShizukuManager() {}

    public static boolean isInstalled(Context context) {
        try {
            context.getPackageManager().getPackageInfo(PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** O serviço do Shizuku está em execução (binder disponível). */
    public static boolean isRunning() {
        try {
            return Shizuku.pingBinder();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean hasPermission() {
        try {
            return isRunning()
                    && !Shizuku.isPreV11()
                    && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Retorna false se o pedido não pôde ser feito (serviço parado ou versão antiga). */
    public static boolean requestPermission() {
        try {
            if (!isRunning() || Shizuku.isPreV11()) return false;
            Shizuku.requestPermission(REQUEST_CODE);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
