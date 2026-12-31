package id.shinigami.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Ubah URL ini jika domain website berubah (bisa juga lewat strings.xml: base_url)
    private String baseUrl;
    private WebView webView;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout errorLayout;

    // Daftar domain iklan & popunder umum yang diblokir
    private static final List<String> AD_HOSTS = Arrays.asList(
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.com",
            "pagead2.googlesyndication.com",
            "adnxs.com",
            "adsterra.com",
            "profitablegatecpm.com",
            "highperformanceformat.com",
            "topcreativeformat.com",
            "plugrush.com",
            "popads.net",
            "popcash.net",
            "propellerads.com",
            "exoclick.com",
            "exosrv.com",
            "juicyads.com",
            "trafficjunky.com",
            "trafficstars.com",
            "clickadu.com",
            "hilltopads.com",
            "galaksion.com",
            "monetag.com",
            "a-ads.com",
            "mgid.com",
            "taboola.com",
            "outbrain.com",
            "revcontent.com",
            "histats.com",
            "yandex.ru/ads",
            "adroll.com",
            "criteo.com",
            "smartadserver.com",
            "pubmatic.com",
            "rubiconproject.com",
            "openx.net",
            "syndication.exdynsrv.com",
            "syndication.realsrv.com",
            "a.magsrv.com",
            "b.magsrv.com",
            "cdn.tsyndicate.com",
            "tsyndicate.com",
            "realsrv.com",
            "exdynsrv.com"
    );

    // CSS & JS untuk menyembunyikan banner iklan, overlay, dan floating ads
    private static final String AD_BLOCK_JS =
            "(function() {" +
            "  var styleId = 'shinigami-adblock-style';" +
            "  if (!document.getElementById(styleId)) {" +
            "    var s = document.createElement('style');" +
            "    s.id = styleId;" +
            "    s.innerHTML = '" +
            "      iframe[src*=\"ads\"], iframe[src*=\"doubleclick\"], iframe[src*=\"pop\"], iframe[src*=\"banner\"], " +
            "      iframe[src*=\"exoclick\"], iframe[src*=\"juicyads\"], iframe[src*=\"adsterra\"], iframe[src*=\"magsrv\"], " +
            "      .ads, .ad, .ad-box, .ad-banner, .ad-container, .ads-container, .adsbox, .advertisement, " +
            "      .banner-ad, .sticky-ad, .floating-ad, .popup-ad, .popunder, .sponsor, .sponsored, " +
            "      [id*=\"google_ads\"], [id*=\"ad-\"], [id*=\"ads-\"], [id*=\"banner-ad\"], " +
            "      [class*=\"ad-wrapper\"], [class*=\"ads-wrapper\"], [class*=\"ad-slot\"], [class*=\"sticky-ads\"], " +
            "      [data-ad-slot], [data-ad-client], ins.adsbygoogle " +
            "      { display: none !important; visibility: hidden !important; height: 0 !important; max-height: 0 !important; opacity: 0 !important; pointer-events: none !important; }" +
            "    ';" +
            "    (document.head || document.documentElement).appendChild(s);" +
            "  }" +
            "  window.open = function() { return null; };" +
            "})();";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        baseUrl = getString(R.string.base_url);

        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        swipeRefreshLayout = findViewById(R.id.swipeRefresh);
        errorLayout = findViewById(R.id.errorLayout);
        Button retryButton = findViewById(R.id.retryButton);

        configureWebView();

        swipeRefreshLayout.setOnRefreshListener(() -> webView.reload());
        retryButton.setOnClickListener(v -> {
            errorLayout.setVisibility(View.GONE);
            webView.setVisibility(View.VISIBLE);
            webView.loadUrl(baseUrl);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(baseUrl);
        }
    }

    private boolean isAdUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase();
        for (String host : AD_HOSTS) {
            if (lower.contains(host)) {
                return true;
            }
        }
        return false;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        // Blokir tab/popup baru dari script iklan
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    view.evaluateJavascript(AD_BLOCK_JS, null);
                }
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                // Tolak popup / tab iklan baru
                return false;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (isAdUrl(url)) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                errorLayout.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                swipeRefreshLayout.setRefreshing(false);
                view.evaluateJavascript(AD_BLOCK_JS, null);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String url = uri.toString();
                // Blokir redirect otomatis ke domain iklan
                if (isAdUrl(url)) {
                    return true;
                }
                String scheme = uri.getScheme();
                if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                    String baseHost = Uri.parse(baseUrl).getHost();
                    String targetHost = uri.getHost();
                    if (baseHost != null && targetHost != null &&
                            (targetHost.equalsIgnoreCase(baseHost) || targetHost.endsWith("." + baseHost))) {
                        return false;
                    }
                    // Hanya buka link eksternal jika memang berasal dari klik pengguna
                    if (request.hasGesture()) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW, uri));
                        } catch (Exception ignored) {
                        }
                    }
                    return true;
                }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    swipeRefreshLayout.setRefreshing(false);
                    webView.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
