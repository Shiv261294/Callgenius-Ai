package com.callgenius.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.JsResult;
import android.webkit.JsPromptResult;
import android.widget.Toast;
import android.widget.EditText;
import android.app.AlertDialog;
import android.os.Build;

public class MainActivity extends Activity {

    private WebView webView;

    private static final String APP_URL =
        "https://shiv261294.github.io/Callgenius-Ai/app.html";

    private static final String ALLOWED_HOST =
        "shiv261294.github.io";

    private static final String ALLOWED_PATH =
        "/Callgenius-Ai/";

    // ==========================================
    // TRUSTED WEBSITE CHECK
    // ==========================================

    private boolean isTrustedUrl(Uri uri) {

        if (uri == null) return false;

        String scheme = uri.getScheme();
        String host = uri.getHost();
        String path = uri.getPath();

        return "https".equalsIgnoreCase(scheme)
            && ALLOWED_HOST.equalsIgnoreCase(host)
            && path != null
            && path.startsWith(ALLOWED_PATH);
    }

    // ==========================================
    // WHATSAPP HOST CHECK
    // ==========================================

    private boolean isWhatsAppHost(String host) {

        if (host == null) return false;

        host = host.toLowerCase();

        return host.equals("wa.me")
            || host.equals("whatsapp.com")
            || host.endsWith(".whatsapp.com");
    }

    // ==========================================
    // EXTERNAL URL HANDLER
    // ==========================================

    private boolean handleUrl(String url) {

        if (url == null) return true;

        Uri uri = Uri.parse(url);

        String scheme = uri.getScheme();

        if (scheme == null) return true;

        // ======================================
        // EMAIL APP - MAILTO
        // ======================================

        if ("mailto".equalsIgnoreCase(scheme)) {

            try {

                Intent intent = new Intent(
                    Intent.ACTION_SENDTO,
                    uri
                );

                Intent chooser = Intent.createChooser(
                    intent,
                    "Send Account Deletion Request"
                );

                startActivity(chooser);

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "No Email App Found. Please install Gmail.",
                    Toast.LENGTH_LONG
                ).show();
            }

            return true;
        }

        // ======================================
        // PHONE DIALER
        // ======================================

        if ("tel".equalsIgnoreCase(scheme)) {

            try {

                Intent intent = new Intent(
                    Intent.ACTION_DIAL,
                    uri
                );

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "Unable to open Phone Dialer",
                    Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        // ======================================
        // WHATSAPP CUSTOM SCHEME
        // ======================================

        if ("whatsapp".equalsIgnoreCase(scheme)) {

            try {

                Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    uri
                );

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "Unable to open WhatsApp",
                    Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        // ======================================
        // INTERNAL TRUSTED WEBSITE
        // ======================================

        if (isTrustedUrl(uri)) {

            return false;
        }

        // ======================================
        // WHATSAPP HTTPS URL
        // ======================================

        if (
            "https".equalsIgnoreCase(scheme)
            && isWhatsAppHost(uri.getHost())
        ) {

            try {

                Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    uri
                );

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "Unable to open WhatsApp",
                    Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        // ======================================
        // OTHER EXTERNAL HTTPS / HTTP WEBSITES
        // ======================================

        if (
            "https".equalsIgnoreCase(scheme)
            || "http".equalsIgnoreCase(scheme)
        ) {

            try {

                Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    uri
                );

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "Unable to open external website",
                    Toast.LENGTH_SHORT
                ).show();
            }

            return true;
        }

        // ======================================
        // BLOCK UNKNOWN SCHEMES
        // ======================================

        return true;
    }

    // ==========================================
    // ON CREATE
    // ==========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        webView = new WebView(this);

        setContentView(webView);

        // ======================================
        // WEBVIEW SETTINGS
        // ======================================

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);

        settings.setDomStorageEnabled(true);

        settings.setAllowFileAccess(false);

        settings.setAllowContentAccess(false);

        settings.setJavaScriptCanOpenWindowsAutomatically(false);

        settings.setSupportMultipleWindows(false);

        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            settings.setSafeBrowsingEnabled(true);
        }

        // ======================================
        // COOKIE SECURITY
        // ======================================

        CookieManager cookieManager =
            CookieManager.getInstance();

        cookieManager.setAcceptCookie(true);

        cookieManager.setAcceptThirdPartyCookies(
            webView,
            false
        );

        // ======================================
        // JAVASCRIPT DIALOGS
        // ======================================

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public boolean onJsAlert(
                WebView view,
                String url,
                String message,
                JsResult result
            ) {

                if (!isTrustedUrl(Uri.parse(url))) {

                    result.cancel();

                    return true;
                }

                new AlertDialog.Builder(MainActivity.this)

                    .setTitle("CallGenius AI")

                    .setMessage(message)

                    .setPositiveButton(
                        "OK",
                        (dialog, which) -> result.confirm()
                    )

                    .setOnCancelListener(
                        dialog -> result.cancel()
                    )

                    .show();

                return true;
            }

            @Override
            public boolean onJsConfirm(
                WebView view,
                String url,
                String message,
                JsResult result
            ) {

                if (!isTrustedUrl(Uri.parse(url))) {

                    result.cancel();

                    return true;
                }

                new AlertDialog.Builder(MainActivity.this)

                    .setTitle("CallGenius AI")

                    .setMessage(message)

                    .setPositiveButton(
                        "Yes",
                        (dialog, which) -> result.confirm()
                    )

                    .setNegativeButton(
                        "No",
                        (dialog, which) -> result.cancel()
                    )

                    .setOnCancelListener(
                        dialog -> result.cancel()
                    )

                    .show();

                return true;
            }

            @Override
            public boolean onJsPrompt(
                WebView view,
                String url,
                String message,
                String defaultValue,
                JsPromptResult result
            ) {

                if (!isTrustedUrl(Uri.parse(url))) {

                    result.cancel();

                    return true;
                }

                EditText input = new EditText(MainActivity.this);

                input.setText(defaultValue);

                new AlertDialog.Builder(MainActivity.this)

                    .setTitle("CallGenius AI")

                    .setMessage(message)

                    .setView(input)

                    .setPositiveButton(
                        "OK",
                        (dialog, which) ->
                            result.confirm(
                                input.getText().toString()
                            )
                    )

                    .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> result.cancel()
                    )

                    .setOnCancelListener(
                        dialog -> result.cancel()
                    )

                    .show();

                return true;
            }
        });

        // ======================================
        // WEBVIEW CLIENT
        // ======================================

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                WebResourceRequest request
            ) {

                return handleUrl(
                    request.getUrl().toString()
                );
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view,
                String url
            ) {

                return handleUrl(url);
            }
        });

        // ======================================
        // LOAD CALLGENIUS AI
        // ======================================

        webView.loadUrl(APP_URL);
    }

    // ==========================================
    // BACK BUTTON
    // ==========================================

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {

            webView.goBack();

        } else {

            super.onBackPressed();
        }
    }

    // ==========================================
    // DESTROY WEBVIEW
    // ==========================================

    @Override
    protected void onDestroy() {

        if (webView != null) {

            webView.stopLoading();

            webView.destroy();

            webView = null;
        }

        super.onDestroy();
    }
}
