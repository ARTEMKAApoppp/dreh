package ru.derzhava.home;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.BatteryManager;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public final class HomeActivity extends Activity {
    private static boolean started;
    private WebView page;

    @Override
    @SuppressLint("SetJavaScriptEnabled") // Bundled scripts only; no network permission or JS interface.
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        page = new WebView(this);
        page.setBackgroundColor(0xff061221);
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setBlockNetworkLoads(true);
        page.getSettings().setJavaScriptEnabled(true);
        page.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (request.isForMainFrame() && request.hasGesture()
                        && "derzhava".equals(request.getUrl().getScheme())) {
                    launch(request.getUrl().getLastPathSegment());
                }
                return true;
            }

            @Override public void onPageFinished(WebView view, String url) {
                updateBattery();
            }
        });
        setContentView(page);
        page.loadUrl("file:///android_asset/home.html" + (started ? "#home" : ""));
        started = true;
    }

    private Intent resolve(Launcher app) {
        return app == Launcher.DIAL ? new Intent(Intent.ACTION_DIAL)
                : getPackageManager().getLaunchIntentForPackage(app.packageName);
    }

    private void launch(String key) {
        try {
            if (Launcher.open(key, this::resolve, this::startActivity)) return;
        } catch (ActivityNotFoundException | SecurityException error) {
            android.util.Log.w("Derzhava", "Cannot launch " + key, error);
        }
        Toast.makeText(this, "Приложение недоступно", Toast.LENGTH_SHORT).show();
    }

    private void updateBattery() {
        int level = getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        page.evaluateJavascript("window.battery && battery(" + level + ")", null);
    }

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            updateBattery();
            page.postDelayed(this, 10000);
        }
    };

    @Override protected void onResume() {
        super.onResume();
        page.onResume();
        page.post(refresh);
    }

    @Override protected void onPause() {
        page.removeCallbacks(refresh);
        page.onPause();
        super.onPause();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        onBackPressed();
    }

    @Override public void onBackPressed() {
        page.evaluateJavascript("window.goHome && goHome()", null);
    }

    @Override protected void onDestroy() {
        setContentView(new android.view.View(this));
        page.destroy();
        super.onDestroy();
    }
}
