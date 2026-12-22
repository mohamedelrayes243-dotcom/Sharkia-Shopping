
package com.sharkia.shopping;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.ValueCallback;
import android.webkit.WebResourceRequest;
import android.net.Uri;
import android.content.Intent;
import android.annotation.SuppressLint;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.content.Context;

public class MainActivity extends Activity {

    private WebView webView;
    private ProgressBar progressBar;
    private TextView statusText;
    private ValueCallback<Uri[]> fileCallback;

    private static final int FILE_REQUEST = 100;
    private static final String STORE_URL =
        "https://mohamedelrayes243-dotcom.github.io/Sharkia-Shopping/";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(0, 107, 79));
        getWindow().setNavigationBarColor(Color.rgb(0, 70, 52));

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.WHITE);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.WHITE);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        progressBar = new ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal
        );

        progressBar.setMax(100);
        progressBar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(0, 107, 79)
            )
        );

        statusText = new TextView(this);
        statusText.setText("Sharkia Shopping\nالشرقية للتسوق");
        statusText.setTextColor(Color.rgb(0, 107, 79));
        statusText.setTextSize(22);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setGravity(Gravity.CENTER);
        statusText.setBackgroundColor(Color.WHITE);

        FrameLayout.LayoutParams webParams =
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            );

        root.addView(webView, webParams);

        FrameLayout.LayoutParams progressParams =
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, 7,
                Gravity.TOP
            );

        root.addView(progressBar, progressParams);

        FrameLayout.LayoutParams statusParams =
            new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            );

        root.addView(statusText, statusParams);

        setContentView(root);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(
                WebView view, String url,
                android.graphics.Bitmap favicon
            ) {
                statusText.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(
                WebView view, String url
            ) {
                statusText.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, WebResourceRequest request
            ) {
                return false;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onProgressChanged(
                WebView view, int newProgress
            ) {
                progressBar.setProgress(newProgress);

                if (newProgress >= 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public boolean onShowFileChooser(
                WebView view,
                ValueCallback<Uri[]> callback,
                FileChooserParams params
            ) {
                if (fileCallback != null) {
                    fileCallback.onReceiveValue(null);
                }

                fileCallback = callback;

                try {
                    startActivityForResult(
                        params.createIntent(),
                        FILE_REQUEST
                    );
                    return true;
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
            }
        });

        loadStore();
    }

    private boolean hasInternet() {
        try {
            ConnectivityManager cm =
                (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);

            if (cm == null) return false;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.net.Network network =
                    cm.getActiveNetwork();

                if (network == null) return false;

                NetworkCapabilities caps =
                    cm.getNetworkCapabilities(network);

                return caps != null &&
                    caps.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET
                    );
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private void loadStore() {
        if (hasInternet()) {
            statusText.setText(
                "Sharkia Shopping\nجاري فتح المتجر..."
            );
            webView.loadUrl(STORE_URL);
        } else {
            statusText.setText(
                "Sharkia Shopping\nيرجى الاتصال بالإنترنت ثم إعادة المحاولة"
            );
            statusText.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == FILE_REQUEST && fileCallback != null) {
            Uri[] results =
                WebChromeClient.FileChooserParams.parseResult(
                    resultCode, data
                );

            fileCallback.onReceiveValue(results);
            fileCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
