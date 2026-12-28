package com.callgenius.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.JsResult;
import android.webkit.JsPromptResult;
import android.widget.Toast;
import android.widget.EditText;
import android.app.AlertDialog;

public class MainActivity extends Activity {

private WebView webView;

private static final String APP_URL =
    "https://shiv261294.github.io/Callgenius-Ai/app.html";

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    webView = new WebView(this);
    setContentView(webView);

    webView.getSettings().setJavaScriptEnabled(true);
    webView.getSettings().setDomStorageEnabled(true);

    CookieManager.getInstance().setAcceptCookie(true);
    CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

    webView.setWebChromeClient(new WebChromeClient() {

        @Override
        public boolean onJsAlert(
            WebView view, String url, String message, JsResult result) {

            new AlertDialog.Builder(MainActivity.this)
                .setTitle("CallGenius AI")
                .setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> result.confirm())
                .setOnCancelListener(dialog -> result.cancel())
                .show();

            return true;
        }

        @Override
        public boolean onJsConfirm(
            WebView view, String url, String message, JsResult result) {

            new AlertDialog.Builder(MainActivity.this)
                .setTitle("CallGenius AI")
                .setMessage(message)
                .setPositiveButton("Yes", (dialog, which) -> result.confirm())
                .setNegativeButton("No", (dialog, which) -> result.cancel())
                .setOnCancelListener(dialog -> result.cancel())
                .show();

            return true;
        }

        @Override
        public boolean onJsPrompt(
            WebView view, String url, String message,
            String defaultValue, JsPromptResult result) {

            EditText input = new EditText(MainActivity.this);
            input.setText(defaultValue);

            new AlertDialog.Builder(MainActivity.this)
                .setTitle("CallGenius AI")
                .setMessage(message)
                .setView(input)
                .setPositiveButton("OK", (dialog, which) ->
                    result.confirm(input.getText().toString()))
                .setNegativeButton("Cancel", (dialog, which) ->
                    result.cancel())
                .setOnCancelListener(dialog -> result.cancel())
                .show();

            return true;
        }
    });

    webView.setWebViewClient(new WebViewClient() {

        private boolean handleUrl(String url) {

            if (url == null) return false;

            // PHONE CALL
            if (url.startsWith("tel:")) {
                try {
                    Intent intent = new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse(url)
                    );

                    startActivity(intent);

                } catch (Exception e) {
                    Toast.makeText(
                        MainActivity.this,
                        "Unable to open Phone Dialer",
                        Toast.LENGTH_SHORT
                    ).show();
                }

                return true;
            }

            // WHATSAPP
            String lowerUrl = url.toLowerCase();

            if (
                lowerUrl.startsWith("whatsapp:") ||
                lowerUrl.contains("wa.me/") ||
                lowerUrl.contains("api.whatsapp.com") ||
                lowerUrl.contains("whatsapp.com")
            ) {
                try {
                    Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(url)
                    );

                    startActivity(intent);

                } catch (Exception e) {
                    Toast.makeText(
                        MainActivity.this,
                        "Unable to open WhatsApp",
                        Toast.LENGTH_LONG
                    ).show();
                }

                return true;
            }

            return false;
        }

        @Override
        public boolean shouldOverrideUrlLoading(
            WebView view, String url) {

            return handleUrl(url);
        }

        @Override
        public boolean shouldOverrideUrlLoading(
            WebView view, WebResourceRequest request) {

            return handleUrl(request.getUrl().toString());
        }
    });

    webView.loadUrl(APP_URL);

} // onCreate() CLOSED

@Override
public void onBackPressed() {

    if (webView.canGoBack()) {
        webView.goBack();
    } else {
        super.onBackPressed();
    }
}

}
