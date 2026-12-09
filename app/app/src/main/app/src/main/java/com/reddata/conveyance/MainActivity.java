package com.reddata.conveyance;

import android.app.Activity;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class MainActivity extends Activity {

    private WebView webView;

    public class PrintBridge {
        @JavascriptInterface
        public void printBill() {
            runOnUiThread(() -> {
                PrintManager printManager =
                    (PrintManager) getSystemService(PRINT_SERVICE);

                printManager.print(
                    "Conveyance Bill",
                    webView.createPrintDocumentAdapter("Conveyance Bill"),
                    new PrintAttributes.Builder().build()
                );
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        webView.addJavascriptInterface(
            new PrintBridge(),
            "AndroidPrint"
        );

        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
