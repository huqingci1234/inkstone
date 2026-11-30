package com.youhuyan.clouddocs;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String APP_URL = "https://youhuyan-cloud-docs.89181207.workers.dev/";
    private WebView webView;
    private FrameLayout root;
    private LinearLayout loadingPanel;
    private LinearLayout errorPanel;
    private ProgressBar progressBar;
    private boolean pageLoaded = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().setStatusBarColor(Color.rgb(7, 45, 120));
        getWindow().setNavigationBarColor(Color.rgb(7, 45, 120));
        buildScreen();
        configureWebView();
        if (state == null) webView.loadUrl(APP_URL);
        else if (webView.restoreState(state) == null) webView.loadUrl(APP_URL);
    }

    private void buildScreen() {
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);

        webView = new WebView(this);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.rgb(20, 132, 255)));
        FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(-1, 4, Gravity.TOP);
        root.addView(progressBar, progressParams);

        loadingPanel = makeMessagePanel("☁", "尤湖沿云文档", "正在安全连接云端…", false);
        root.addView(loadingPanel, new FrameLayout.LayoutParams(-1, -1));

        errorPanel = makeMessagePanel("网络连接失败", "暂时无法打开云文档", "请检查网络后重试", true);
        errorPanel.setVisibility(View.GONE);
        root.addView(errorPanel, new FrameLayout.LayoutParams(-1, -1));

        setContentView(root);
    }

    private LinearLayout makeMessagePanel(String mark, String title, String subtitle, boolean retry) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(32, 32, 32, 32);
        panel.setBackgroundColor(Color.WHITE);

        TextView logo = new TextView(this);
        logo.setText(mark);
        logo.setTextColor(Color.rgb(15, 105, 230));
        logo.setTextSize(retry ? 22 : 52);
        logo.setGravity(Gravity.CENTER);
        panel.addView(logo);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextColor(Color.rgb(30, 45, 70));
        heading.setTextSize(21);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
        hp.topMargin = 18;
        panel.addView(heading, hp);

        TextView detail = new TextView(this);
        detail.setText(subtitle);
        detail.setTextColor(Color.rgb(110, 125, 145));
        detail.setTextSize(14);
        detail.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-2, -2);
        dp.topMargin = 10;
        panel.addView(detail, dp);

        if (retry) {
            TextView button = new TextView(this);
            button.setText("重新连接");
            button.setTextColor(Color.WHITE);
            button.setTextSize(16);
            button.setGravity(Gravity.CENTER);
            button.setPadding(34, 13, 34, 13);
            button.setBackgroundColor(Color.rgb(15, 105, 230));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.topMargin = 26;
            panel.addView(button, bp);
            button.setOnClickListener(v -> {
                errorPanel.setVisibility(View.GONE);
                loadingPanel.setVisibility(View.VISIBLE);
                webView.loadUrl(APP_URL);
            });
        } else {
            ProgressBar spinner = new ProgressBar(this);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
            sp.topMargin = 26;
            panel.addView(spinner, sp);
        }
        return panel;
    }

    private void configureWebView() {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                pageLoaded = false;
                errorPanel.setVisibility(View.GONE);
                loadingPanel.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override public void onPageFinished(WebView view, String url) {
                pageLoaded = true;
                loadingPanel.setVisibility(View.GONE);
                errorPanel.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) showConnectionError();
            }

            @Override public void onReceivedHttpError(WebView view, WebResourceRequest request, android.webkit.WebResourceResponse response) {
                if (request.isForMainFrame() && response.getStatusCode() >= 500) showConnectionError();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress >= 100) progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void showConnectionError() {
        if (!pageLoaded) {
            loadingPanel.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
            errorPanel.setVisibility(View.VISIBLE);
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        if (webView != null) webView.saveState(out);
        super.onSaveInstanceState(out);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.setWebChromeClient(null);
            webView.setWebViewClient(null);
            webView.destroy();
        }
        super.onDestroy();
    }
}
