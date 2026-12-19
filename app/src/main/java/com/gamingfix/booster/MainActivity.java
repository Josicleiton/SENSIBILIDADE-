package com.gamingfix.booster;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gamingfix.booster.core.DeviceInfo;
import com.gamingfix.booster.core.RootManager;
import com.gamingfix.booster.core.ShizukuManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "GamingFix";
    private static final String FREE_FIRE = "com.dts.freefireth";

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private TextView txtRoot, txtMagisk, txtShizuku, txtCompat, txtDevice, txtStatus;

    private final Shizuku.OnRequestPermissionResultListener permListener =
            (requestCode, grantResult) -> runOnUiThread(this::refreshShizukuAndCompat);
    private final Shizuku.OnBinderReceivedListener binderListener =
            () -> runOnUiThread(this::refreshShizukuAndCompat);
    private final Shizuku.OnBinderDeadListener deadListener =
            () -> runOnUiThread(this::refreshShizukuAndCompat);

    private RootManager.State rootState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtRoot = findViewById(R.id.txtRoot);
        txtMagisk = findViewById(R.id.txtMagisk);
        txtShizuku = findViewById(R.id.txtShizuku);
        txtCompat = findViewById(R.id.txtCompat);
        txtDevice = findViewById(R.id.txtDevice);
        txtStatus = findViewById(R.id.txtStatus);

        findViewById(R.id.btnRoot).setOnClickListener(v -> checkRoot());
        findViewById(R.id.btnShizuku).setOnClickListener(v -> requestShizuku());
        findViewById(R.id.btnOpenGame).setOnClickListener(v -> openFreeFire());
        findViewById(R.id.btnRefresh).setOnClickListener(v -> refreshAll());

        Shizuku.addRequestPermissionResultListener(permListener);
        Shizuku.addBinderReceivedListener(binderListener);
        Shizuku.addBinderDeadListener(deadListener);

        txtDevice.setText(DeviceInfo.hardwareSummary(this));
        txtRoot.setText("ROOT: verificando...");
        refreshAll();
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permListener);
        Shizuku.removeBinderReceivedListener(binderListener);
        Shizuku.removeBinderDeadListener(deadListener);
        io.shutdownNow();
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        txtStatus.setText(DeviceInfo.liveStatus(this));
        refreshShizukuAndCompat();
    }

    private void refreshAll() {
        txtDevice.setText(DeviceInfo.hardwareSummary(this));
        txtStatus.setText(DeviceInfo.liveStatus(this));
        checkRoot();
        refreshShizukuAndCompat();
    }

    private void checkRoot() {
        txtRoot.setText("ROOT: verificando... (aceite o pedido do Magisk)");
        io.execute(() -> {
            RootManager.State s = RootManager.check(getApplicationContext());
            Log.i(TAG, "root: su=" + s.suAvailable + " granted=" + s.granted
                    + " magisk=" + s.magiskInstalled + " " + s.magiskVersion);
            runOnUiThread(() -> {
                rootState = s;
                String root;
                if (s.granted) root = "ROOT: CONCEDIDO";
                else if (s.suAvailable) root = "ROOT: NÃO CONCEDIDO (su encontrado, acesso negado)";
                else root = "ROOT: NÃO CONCEDIDO (su não encontrado)";
                txtRoot.setText(root);

                if (s.magiskInstalled) {
                    txtMagisk.setText("MAGISK: DETECTADO"
                            + (s.magiskVersion.isEmpty() ? "" : " (" + s.magiskVersion + ")"));
                } else {
                    txtMagisk.setText("MAGISK: NÃO DETECTADO");
                }
                refreshShizukuAndCompat();
            });
        });
    }

    private void refreshShizukuAndCompat() {
        boolean installed = ShizukuManager.isInstalled(this);
        boolean running = ShizukuManager.isRunning();
        boolean perm = ShizukuManager.hasPermission();

        String sz;
        if (perm) sz = "SHIZUKU: ATIVO (permissão concedida)";
        else if (running) sz = "SHIZUKU: INATIVO (serviço ligado, sem permissão)";
        else if (installed) sz = "SHIZUKU: INATIVO (instalado, serviço parado)";
        else sz = "SHIZUKU: INATIVO (não instalado)";
        txtShizuku.setText(sz);

        boolean root = rootState != null && rootState.granted;
        String compat;
        if (root) compat = "COMPATIBILIDADE: COMPATÍVEL (Root)";
        else if (perm) compat = "COMPATIBILIDADE: PARCIAL (somente Shizuku)";
        else compat = "COMPATIBILIDADE: INCOMPATÍVEL para alterar o sistema (monitoramento continua disponível)";
        txtCompat.setText(compat);
    }

    private void requestShizuku() {
        if (ShizukuManager.hasPermission()) {
            Toast.makeText(this, "Permissão do Shizuku já concedida", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ShizukuManager.requestPermission()) {
            Toast.makeText(this,
                    "Shizuku indisponível: abra o app Shizuku e inicie o serviço",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openFreeFire() {
        Intent i = getPackageManager().getLaunchIntentForPackage(FREE_FIRE);
        if (i == null) {
            Toast.makeText(this, "Free Fire (" + FREE_FIRE + ") não encontrado",
                    Toast.LENGTH_LONG).show();
            return;
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
    }
}
