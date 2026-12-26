package com.redesdelmundo.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String HUB_URL = "file:///android_asset/index.html";
    private static final int FILE_CHOOSER_REQ = 1001;

    private LinearLayout root;
    private LinearLayout browserContainer;
    private LinearLayout topBar;
    private TextView titleView;
    private ProgressBar progressBar;
    private WebView hubWebView;
    private WebView browserWebView;
    private ValueCallback<Uri[]> filePathCallback;

    private boolean inBrowser = false;
    private String currentNetworkUrl = "";

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Color.parseColor("#0F172A"));
        window.setNavigationBarColor(Color.parseColor("#090D16"));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#090D16"));

        setupHubWebView();
        setupBrowserView();

        root.addView(hubWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(browserContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        showHub();
        setContentView(root);
    }

    private void setupHubWebView() {
        hubWebView = new WebView(this);
        hubWebView.setBackgroundColor(Color.parseColor("#090D16"));
        WebSettings s = hubWebView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        hubWebView.addJavascriptInterface(new HubBridge(), "AndroidBridge");
        hubWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) {
                    return false;
                }
                openNetwork("Web", url);
                return true;
            }
        });
        hubWebView.loadUrl(HUB_URL);
    }

    private void setupBrowserView() {
        browserContainer = new LinearLayout(this);
        browserContainer.setOrientation(LinearLayout.VERTICAL);
        browserContainer.setBackgroundColor(Color.parseColor("#090D16"));

        // Barra superior nativa
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#0F172A"));
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(8), dp(6), dp(8), dp(6));

        TextView btnHome = makeBarButton("← Inicio");
        btnHome.setOnClickListener(v -> showHub());

        titleView = new TextView(this);
        titleView.setTextColor(Color.parseColor("#F8FAFC"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setGravity(Gravity.CENTER);
        titleView.setPadding(dp(8), 0, dp(8), 0);

        TextView btnReload = makeBarButton("↻");
        btnReload.setContentDescription("Recargar");
        btnReload.setOnClickListener(v -> {
            if (browserWebView != null) browserWebView.reload();
        });

        TextView btnExternal = makeBarButton("↗");
        btnExternal.setContentDescription("Abrir en navegador externo");
        btnExternal.setOnClickListener(v -> {
            String url = browserWebView != null && browserWebView.getUrl() != null
                    ? browserWebView.getUrl() : currentNetworkUrl;
            openExternalUrl(url);
        });

        topBar.addView(btnHome, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(38)));
        topBar.addView(titleView, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        topBar.addView(btnReload, new LinearLayout.LayoutParams(
                dp(40), dp(38)));
        topBar.addView(btnExternal, new LinearLayout.LayoutParams(
                dp(40), dp(38)));

        // Barra de progreso fina
        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setVisibility(View.GONE);
        progressBar.setBackgroundColor(Color.parseColor("#0F172A"));

        // WebView para las redes sociales (sin JavascriptInterface privilegiado)
        browserWebView = new WebView(this);
        browserWebView.setBackgroundColor(Color.parseColor("#090D16"));

        WebSettings s = browserWebView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setAllowFileAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        String defaultUa = s.getUserAgentString();
        if (defaultUa != null) {
            s.setUserAgentString(defaultUa.replace("; wv", ""));
        }

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            cookies.setAcceptThirdPartyCookies(browserWebView, true);
        }

        browserWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase() : "";
                if ("https".equals(scheme) || "http".equals(scheme)) {
                    return false;
                }
                openExternalUrl(uri.toString());
                return true;
            }
        });

        browserWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                if (inBrowser && title != null && !title.trim().isEmpty()) {
                    titleView.setText(title);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    Intent intent = params.createIntent();
                    startActivityForResult(intent, FILE_CHOOSER_REQ);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    Toast.makeText(MainActivity.this, "No se pudo abrir el selector de archivos",
                            Toast.LENGTH_SHORT).show();
                    return false;
                }
            }
        });

        browserContainer.addView(topBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));
        browserContainer.addView(progressBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));
        browserContainer.addView(browserWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private TextView makeBarButton(String label) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(Color.parseColor("#7DD3FC"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(10), 0, dp(10), 0);
        return tv;
    }

    private void showHub() {
        inBrowser = false;
        if (browserWebView != null) {
            browserWebView.stopLoading();
        }
        browserContainer.setVisibility(View.GONE);
        hubWebView.setVisibility(View.VISIBLE);
    }

    private void openNetwork(String name, String url) {
        if (url == null) return;
        String trimmed = url.trim();
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            Toast.makeText(this, "Solo se permiten enlaces https:// o http://", Toast.LENGTH_SHORT).show();
            return;
        }
        inBrowser = true;
        currentNetworkUrl = trimmed;
        titleView.setText(name != null && !name.isEmpty() ? name : "Cargando…");
        hubWebView.setVisibility(View.GONE);
        browserContainer.setVisibility(View.VISIBLE);
        browserWebView.clearHistory();
        browserWebView.loadUrl(trimmed);
    }

    private void openExternalUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "No hay una app para abrir este enlace", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQ && filePathCallback != null) {
            Uri[] results = WebChromeClient.FileChooserParams.parseResult(resultCode, data);
            filePathCallback.onReceiveValue(results);
            filePathCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (inBrowser) {
            if (browserWebView.canGoBack()) {
                browserWebView.goBack();
            } else {
                showHub();
            }
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onDestroy() {
        if (hubWebView != null) hubWebView.destroy();
        if (browserWebView != null) browserWebView.destroy();
        super.onDestroy();
    }

    private final class HubBridge {
        @JavascriptInterface
        public void openNetwork(String name, String url) {
            runOnUiThread(() -> MainActivity.this.openNetwork(name, url));
        }

        @JavascriptInterface
        public void openExternal(String url) {
            runOnUiThread(() -> MainActivity.this.openExternalUrl(url));
        }
    }
}
