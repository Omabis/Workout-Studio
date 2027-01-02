package com.omabis.workoutstudio;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Full-screen shell around the Workout Studio site. No browser bars. */
public class MainActivity extends Activity {
    private static final String APP_URL = "https://omabis.github.io/Workout-Studio/";
    private static final String APP_HOST = "omabis.github.io";
    private WebView web;
    private long loadedAt = 0;

    /** Always fetch the newest version of the page, so plan and design updates show right away. */
    private void loadFresh() {
        loadedAt = System.currentTimeMillis();
        web.loadUrl(APP_URL + "?t=" + loadedAt);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (APP_HOST.equals(u.getHost())) return false;
                // Anything else (e.g. YouTube demos) opens in the phone's own apps.
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    view.loadDataWithBaseURL(null,
                        "<html><body style='margin:0;min-height:100vh;display:grid;place-items:center;background:#000;color:#f5f5f7;font-family:sans-serif;text-align:center'>"
                        + "<div><p style='font-size:17px;margin:0 0 8px'>You're offline</p>"
                        + "<p style='color:#8e8e93;font-size:14px;margin:0 0 20px'>Connect to the internet and try again.</p>"
                        + "<a href='" + APP_URL + "' style='background:#f5f5f7;color:#000;padding:10px 20px;border-radius:10px;text-decoration:none;font-weight:600'>Try again</a></div></body></html>",
                        "text/html", "utf-8", null);
                }
            }
        });
        setContentView(web);
        if (savedInstanceState != null && web.restoreState(savedInstanceState) != null) loadedAt = System.currentTimeMillis();
        else loadFresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Coming back after a while: reload so updates appear without closing the app.
        if (loadedAt > 0 && System.currentTimeMillis() - loadedAt > 10 * 60 * 1000) loadFresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
