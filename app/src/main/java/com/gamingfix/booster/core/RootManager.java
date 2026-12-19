package com.gamingfix.booster.core;

import android.content.Context;
import android.content.pm.PackageManager;

/** Detecção real de Root e Magisk. Chamar fora da thread principal. */
public final class RootManager {

    public static final class State {
        public boolean suAvailable;
        public boolean granted;
        public boolean magiskInstalled;
        public String magiskVersion = "";
        public String detail = "";
    }

    private static final String[] MAGISK_PACKAGES = {
            "com.topjohnwu.magisk",
            "io.github.vvb2060.magisk"
    };

    private RootManager() {}

    /** Executa "su -c id": é nesse momento que o Magisk exibe o pedido de autorização. */
    public static State check(Context context) {
        State s = new State();

        ShellExecutor.Output id = ShellExecutor.runAsRoot("id", 30);
        s.suAvailable = id.started;
        s.granted = id.ok() && id.text.contains("uid=0");
        s.detail = id.text;

        boolean pkg = false;
        PackageManager pm = context.getPackageManager();
        for (String name : MAGISK_PACKAGES) {
            try {
                pm.getPackageInfo(name, 0);
                pkg = true;
                break;
            } catch (PackageManager.NameNotFoundException ignored) {
                // tenta o próximo
            }
        }

        if (s.granted) {
            ShellExecutor.Output v = ShellExecutor.runAsRoot("magisk -v", 10);
            if (v.ok() && !v.text.isEmpty()) {
                s.magiskInstalled = true;
                s.magiskVersion = v.text;
            }
        }
        if (!s.magiskInstalled) {
            s.magiskInstalled = pkg;
        }
        return s;
    }
}
