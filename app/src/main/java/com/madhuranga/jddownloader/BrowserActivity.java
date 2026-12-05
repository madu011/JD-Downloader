package com.madhuranga.jddownloader;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.SafeBrowsingResponse;
import android.webkit.SslErrorHandler;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.net.http.SslError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class BrowserActivity extends Activity {
    private static final String HOME = "https://www.google.com/";
    private EditText address;
    private WebView webView;
    private ProgressBar progress;
    private TextView blockedLabel;
    private Switch adBlockSwitch;
    private final AtomicInteger blockedCount = new AtomicInteger(0);
    private volatile boolean adBlockingEnabled = true;

    private final Set<String> blockedHosts = new HashSet<>(Arrays.asList(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "adnxs.com", "adsrvr.org", "criteo.com",
        "taboola.com", "outbrain.com", "zedo.com", "popads.net", "popcash.net",
        "exoclick.com", "trafficjunky.net", "adform.net", "rubiconproject.com",
        "openx.net", "pubmatic.com", "casalemedia.com", " lijit.com".trim(),
        "33across.com", "sharethrough.com", "smartadserver.com", "media.net",
        "serving-sys.com", "quantserve.com", "scorecardresearch.com"
    ));

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        configureBrowser();

        String start = getIntent().getStringExtra("initial_url");
        if (start == null || start.trim().isEmpty()) start = HOME;
        loadAddress(start);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10), dp(10), dp(10), dp(6));
        root.setBackgroundColor(0xff10141d);
        setContentView(root);

        TextView title = text("JD Browser", 21, 0xffffffff, true);
        root.addView(title);

        LinearLayout addressRow = new LinearLayout(this);
        addressRow.setOrientation(LinearLayout.HORIZONTAL);
        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(0xffffffff);
        address.setHintTextColor(0xff9aa8bd);
        address.setHint("Enter website address");
        address.setTextSize(14);
        address.setPadding(dp(10), 0, dp(10), 0);
        address.setBackgroundColor(0xff202938);
        addressRow.addView(address, new LinearLayout.LayoutParams(0, dp(46), 1));
        Button go = smallButton("GO");
        addressRow.addView(go, new LinearLayout.LayoutParams(dp(64), dp(46)));
        root.addView(addressRow);
        go.setOnClickListener(v -> loadAddress(address.getText().toString()));
        address.setOnEditorActionListener((v, actionId, event) -> {
            loadAddress(address.getText().toString());
            return true;
        });

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        Button back = smallButton("BACK");
        Button forward = smallButton("NEXT");
        Button reload = smallButton("RELOAD");
        Button home = smallButton("HOME");
        controls.addView(back, new LinearLayout.LayoutParams(0, dp(42), 1));
        controls.addView(forward, new LinearLayout.LayoutParams(0, dp(42), 1));
        controls.addView(reload, new LinearLayout.LayoutParams(0, dp(42), 1));
        controls.addView(home, new LinearLayout.LayoutParams(0, dp(42), 1));
        root.addView(controls);
        back.setOnClickListener(v -> { if (webView.canGoBack()) webView.goBack(); });
        forward.setOnClickListener(v -> { if (webView.canGoForward()) webView.goForward(); });
        reload.setOnClickListener(v -> webView.reload());
        home.setOnClickListener(v -> loadAddress(HOME));

        LinearLayout settingsRow = new LinearLayout(this);
        settingsRow.setGravity(Gravity.CENTER_VERTICAL);
        adBlockSwitch = new Switch(this);
        adBlockSwitch.setText("Block ads and trackers");
        adBlockSwitch.setTextColor(0xffdce5f3);
        adBlockSwitch.setChecked(true);
        settingsRow.addView(adBlockSwitch, new LinearLayout.LayoutParams(0, dp(42), 1));
        blockedLabel = text("Blocked: 0", 12, 0xffaab6ca, false);
        settingsRow.addView(blockedLabel);
        root.addView(settingsRow);
        adBlockSwitch.setOnCheckedChangeListener((buttonView, checked) -> {
            adBlockingEnabled = checked;
            Toast.makeText(this, checked ? "Ad blocking enabled" : "Ad blocking disabled",
                Toast.LENGTH_SHORT).show();
        });

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        root.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        webView = new WebView(this);
        root.addView(webView, new LinearLayout.LayoutParams(-1, 0, 1));
        TextView creatorCredit = text("Created by Madhuranga Yasanath", 11, 0xff8793a5, false);
        creatorCredit.setGravity(Gravity.CENTER);
        creatorCredit.setPadding(0, dp(7), 0, dp(3));
        root.addView(creatorCredit, new LinearLayout.LayoutParams(-1, -2));
    }

    private void configureBrowser() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);

        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
                if ("http".equals(scheme) || "https".equals(scheme)) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) { }
                return true;
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (adBlockingEnabled && isBlockedHost(request.getUrl().getHost())) {
                    int count = blockedCount.incrementAndGet();
                    runOnUiThread(() -> blockedLabel.setText("Blocked: " + count));
                    return new WebResourceResponse("text/plain", "UTF-8",
                        new ByteArrayInputStream(new byte[0]));
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override public void onPageStarted(WebView view, String url, Bitmap favicon) {
                address.setText(url);
                progress.setVisibility(View.VISIBLE);
            }

            @Override public void onPageFinished(WebView view, String url) {
                address.setText(url);
                progress.setProgress(100);
                progress.setVisibility(View.GONE);
            }

            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                Toast.makeText(BrowserActivity.this, "Secure connection failed. Page blocked.",
                    Toast.LENGTH_SHORT).show();
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    Toast.makeText(BrowserActivity.this, "Page could not be loaded.",
                        Toast.LENGTH_SHORT).show();
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimeType, contentLength) ->
            enqueueBrowserDownload(url, userAgent, contentDisposition, mimeType));
    }

    private boolean isBlockedHost(String host) {
        if (host == null) return false;
        String normalized = host.toLowerCase(Locale.ROOT);
        for (String domain : blockedHosts) {
            if (normalized.equals(domain) || normalized.endsWith("." + domain)) return true;
        }
        return false;
    }

    private void loadAddress(String raw) {
        if (raw == null) return;
        String value = raw.trim();
        if (value.isEmpty()) return;
        if (!value.matches("(?i)^https?://.*")) {
            if (value.matches("(?i)^[a-z0-9.-]+\\.[a-z]{2,}([/:?#].*)?$")) {
                value = "https://" + value;
            } else {
                try {
                    value = "https://www.google.com/search?q=" + URLEncoder.encode(value, "UTF-8");
                } catch (Exception e) {
                    return;
                }
            }
        }
        Uri uri = Uri.parse(value);
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            Toast.makeText(this, "Only HTTP and HTTPS pages are supported.", Toast.LENGTH_SHORT).show();
            return;
        }
        address.setText(value);
        webView.loadUrl(value);
    }

    private void enqueueBrowserDownload(String url, String userAgent, String disposition, String mimeType) {
        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                Toast.makeText(this, "Unsupported download link.", Toast.LENGTH_SHORT).show();
                return;
            }
            String fileName = URLUtil.guessFileName(url, disposition, mimeType);
            fileName = fileName.replaceAll("[^a-zA-Z0-9._ -]", "_");
            if (fileName.trim().isEmpty()) fileName = "browser-download-" + System.currentTimeMillis();

            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle(fileName);
            request.setDescription("Downloaded from JD Browser");
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setAllowedOverMetered(true);
            request.setAllowedOverRoaming(false);
            if (userAgent != null && !userAgent.trim().isEmpty()) {
                request.addRequestHeader("User-Agent", userAgent);
            }
            String cookie = CookieManager.getInstance().getCookie(url);
            if (cookie != null && !cookie.isEmpty()) request.addRequestHeader("Cookie", cookie);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                "JD Downloader/" + fileName);
            DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            manager.enqueue(request);
            Toast.makeText(this, "Download added: " + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not start download: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, 1);
        return view;
    }

    private Button smallButton(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(10);
        button.setTextColor(0xffffffff);
        button.setAllCaps(false);
        button.setPadding(dp(2), 0, dp(2), 0);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff2764d8));
        return button;
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
        }
        super.onDestroy();
    }
}
