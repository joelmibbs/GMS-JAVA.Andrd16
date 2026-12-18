package com.example.gmsweb;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

public class MainActivity extends AppCompatActivity {
    private static final int PLAY_SERVICES_RESOLUTION_REQUEST = 9000;

    private WebView webView;
    private final GoogleApiAvailability googleApiAvailability =
            GoogleApiAvailability.getInstance();

    private final ActivityResultLauncher<Intent> updateLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> notifyPage());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.web_view);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private void notifyPage() {
        int status = googleApiAvailability.isGooglePlayServicesAvailable(this);
        String payload = "{"
                + "\"status\":" + status + ","
                + "\"available\":" + (status == ConnectionResult.SUCCESS) + ","
                + "\"message\":" + quote(googleApiAvailability
                        .getErrorString(status))
                + "}";
        webView.evaluateJavascript(
                "window.onPlayServicesStatus && window.onPlayServicesStatus(" + payload + ");",
                null);
    }

    private static String quote(String value) {
        if (value == null) {
            return "null";
        }
        return "\""
                + value.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r")
                + "\"";
    }

    final class AndroidBridge {
        @JavascriptInterface
        public void checkPlayServices() {
            runOnUiThread(() -> {
                int status = googleApiAvailability.isGooglePlayServicesAvailable(
                        MainActivity.this);

                if (status == ConnectionResult.SUCCESS) {
                    notifyPage();
                    return;
                }

                if (googleApiAvailability.isUserResolvableError(status)) {
                    Intent resolution = googleApiAvailability.getErrorResolutionIntent(
                            MainActivity.this,
                            status,
                            String.valueOf(PLAY_SERVICES_RESOLUTION_REQUEST));
                    if (resolution != null) {
                        updateLauncher.launch(resolution);
                    } else {
                        notifyPage();
                    }
                } else {
                    notifyPage();
                }
            });
        }

        @JavascriptInterface
        public void openPlayStore() {
            runOnUiThread(() -> {
                Intent marketIntent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=com.google.android.gms"));
                if (marketIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(marketIntent);
                    return;
                }

                Intent webIntent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.gms"));
                startActivity(webIntent);
            });
        }
    }
}
