package com.bloodrp.launcher;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hideSystemUI();
        requestStoragePermissions();
        initRodlineFolder();

        webView = new WebView(this);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new LauncherBridge(), "Android");

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                }, 101);
            }
        }
    }

    private File getRodlineDir() {
        File rootDir = new File(Environment.getExternalStorageDirectory(), "Rodline");
        if (!rootDir.exists() && !rootDir.mkdirs()) {
            rootDir = new File(getExternalFilesDir(null), "Rodline");
            rootDir.mkdirs();
        }
        return rootDir;
    }

    private void initRodlineFolder() {
        try {
            File rodline = getRodlineDir();
            new File(rodline, "SAMP").mkdirs();
            new File(rodline, "data").mkdirs();
            new File(rodline, "models").mkdirs();
            new File(rodline, "texdb").mkdirs();
        } catch (Exception ignored) {}
    }

    private void saveSampSettings(String nick, String ip, String port) {
        try {
            File rodline = getRodlineDir();
            File sampDir = new File(rodline, "SAMP");
            if (!sampDir.exists()) sampDir.mkdirs();

            File settingsFile = new File(sampDir, "settings.ini");
            String content = "[client]\n" +
                             "name = " + nick + "\n" +
                             "host = " + ip + "\n" +
                             "port = " + port + "\n" +
                             "[gui]\n" +
                             "ChatFontSize = 28\n" +
                             "ChatMaxMessages = 8\n";

            FileWriter writer = new FileWriter(settingsFile, false);
            writer.write(content);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    public class LauncherBridge {
        @JavascriptInterface
        public void startGame(String nick, String ip, String port) {
            initRodlineFolder();
            saveSampSettings(nick, ip, port);

            runOnUiThread(() -> {
                Toast.makeText(
                    MainActivity.this,
                    "Папка Rodline готова! Ник " + nick + " записан.",
                    Toast.LENGTH_LONG
                ).show();

                Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.rockstargames.gtasa");
                if (launchIntent != null) {
                    launchIntent.putExtra("nick", nick);
                    launchIntent.putExtra("ip", ip);
                    launchIntent.putExtra("port", port);
                    startActivity(launchIntent);
                }
            });
        }
    }
}
