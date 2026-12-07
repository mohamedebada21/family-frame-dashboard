package com.familyframe.dashboard;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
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
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Direct Wyze cloud viewer, isolated from the local dashboard's native bridge. */
public final class CameraActivity extends Activity {
    private static final String LIVE = "https://my.wyze.com/live";
    private WebView camera;
    private TextView location;
    private TextView status;
    private ProgressBar progress;
    private boolean failed;
    private String engine;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.rgb(18, 61, 53));
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setPadding(dp(8), dp(4), dp(8), dp(4));
        Button back = new Button(this);
        back.setText("← Dashboard");
        back.setAllCaps(false);
        back.setOnClickListener(view -> finish());
        toolbar.addView(back, new LinearLayout.LayoutParams(-2, dp(52)));
        location = new TextView(this);
        location.setTextColor(Color.WHITE);
        location.setTextSize(16);
        location.setPadding(dp(14), dp(12), dp(8), dp(8));
        location.setText("Wyze Camera · my.wyze.com");
        toolbar.addView(location, new LinearLayout.LayoutParams(0, -1, 1));
        Button reload = new Button(this);
        reload.setText("Reload");
        reload.setAllCaps(false);
        reload.setOnClickListener(view -> camera.loadUrl(LIVE));
        toolbar.addView(reload, new LinearLayout.LayoutParams(-2, dp(52)));
        layout.addView(toolbar);
        status = new TextView(this);
        status.setTextColor(Color.rgb(243, 238, 223));
        status.setTextSize(13);
        status.setPadding(dp(14), dp(4), dp(14), dp(8));
        layout.addView(status);
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        layout.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));
        camera = new WebView(this);
        configureCamera();
        layout.addView(camera, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(layout);
        status.setText(engine + ". Sign in on Wyze's page and select your v4 camera. "
                + "Live viewing on this frame still needs a compatibility test.");
        camera.loadUrl(LIVE);
    }

    private void configureCamera() {
        WebSettings settings = camera.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setMediaPlaybackRequiresUserGesture(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(camera, true);
        Matcher version = Pattern.compile("Chrome/([0-9]+)").matcher(settings.getUserAgentString());
        engine = version.find() ? "Frame browser Chrome " + version.group(1) : "Frame browser";
        // No addJavascriptInterface: Wyze pages have no access to FrameNative or local app files.
        camera.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (CameraPolicy.permits(url)) return false;
                Toast.makeText(CameraActivity.this, "The camera screen opens Wyze HTTPS pages only.",
                        Toast.LENGTH_LONG).show();
                return true;
            }

            @Override public WebResourceResponse shouldInterceptRequest(WebView view,
                    WebResourceRequest request) {
                if ("https".equals(request.getUrl().getScheme())) return null;
                return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", null,
                        new ByteArrayInputStream(new byte[0]));
            }

            @Override public void onPageStarted(WebView view, String url, android.graphics.Bitmap icon) {
                failed = false;
                String host = Uri.parse(url).getHost();
                location.setText("Wyze Camera · " + (host == null ? "Wyze" : host));
                status.setText(engine + ". Loading Wyze. Sign in directly on Wyze’s website.");
                progress.setVisibility(View.VISIBLE);
            }

            @Override public void onPageFinished(WebView view, String url) {
                CookieManager.getInstance().flush();
                progress.setVisibility(View.GONE);
                if (failed) return;
                // The check also runs on the old Chromium 44 engine and does not inspect login fields.
                String check = "(function(){try{new Function('return ({value:1})?.value ?? 0;')();"
                        + "return typeof RTCPeerConnection==='function'||typeof webkitRTCPeerConnection==='function';"
                        + "}catch(e){return false;}})()";
                view.evaluateJavascript(check, result -> {
                    if (isFinishing() || failed) return;
                    if (!"true".equals(result)) {
                        status.setText(engine + ". This browser lacks features used by modern video sites. "
                                + "Wyze login or playback may fail. Use Dashboard to return.");
                    } else {
                        status.setText(engine + ". Sign in with your Wyze account, select the v4 camera "
                                + "and tap Play. A loaded page does not confirm live video.");
                    }
                });
            }

            @Override public void onReceivedError(WebView view, WebResourceRequest request,
                    WebResourceError error) {
                if (request.isForMainFrame()) {
                    failed = true;
                    status.setText("Wyze could not open. Check Wi-Fi and the frame's date/time, then tap Reload.");
                    progress.setVisibility(View.GONE);
                }
            }

            @Override public void onReceivedHttpError(WebView view, WebResourceRequest request,
                    WebResourceResponse response) {
                if (request.isForMainFrame()) {
                    failed = true;
                    status.setText("Wyze returned HTTP " + response.getStatusCode() + ". Try Reload later.");
                }
            }

            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                failed = true;
                status.setText("Wyze's certificate could not be verified. Check the frame's date and trusted certificates.");
            }
        });
        camera.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView view, int value) { progress.setProgress(value); }
            @Override public void onPermissionRequest(PermissionRequest request) {
                // Live viewing needs neither this frame's microphone nor its camera.
                request.deny();
            }
        });
    }

    @Override public void onBackPressed() { finish(); }

    @Override protected void onPause() {
        if (camera != null) camera.onPause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (camera != null) camera.onResume();
    }

    @Override protected void onDestroy() {
        if (camera != null) {
            camera.stopLoading();
            camera.destroy();
        }
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
