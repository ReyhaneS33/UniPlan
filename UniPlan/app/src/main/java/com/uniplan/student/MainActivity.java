package com.uniplan.student;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final int DARK = 0xff12121a;
    private static final int LIGHT = 0xfff7f7fc;

    private WebView web;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient());
        // بدون این، alert/confirm/prompt در WebView بی‌صدا نادیده گرفته می‌شوند.
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new ThemeBridge(), "AndroidTheme");
        setContentView(web);
        applyChrome(true);
        web.loadUrl("file:///android_asset/index.html");
    }

    private void applyChrome(boolean isDark) {
        int c = isDark ? DARK : LIGHT;
        getWindow().setStatusBarColor(c);
        getWindow().setNavigationBarColor(c);
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        if (!isDark) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        getWindow().getDecorView().setSystemUiVisibility(flags);
        web.setBackgroundColor(c);
    }

    private class ThemeBridge {
        @JavascriptInterface
        public void setDark(final boolean isDark) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    applyChrome(isDark);
                }
            });
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
