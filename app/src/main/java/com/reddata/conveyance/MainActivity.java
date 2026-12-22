
package com.reddata.conveyance;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            webView = new WebView(this);
            setContentView(webView);

            webView.getSettings().setJavaScriptEnabled(true);
            webView.getSettings().setDomStorageEnabled(true);
            webView.getSettings().setAllowFileAccess(true);
            webView.getSettings().setAllowContentAccess(true);
            webView.getSettings().setTextZoom(100);

            webView.setWebViewClient(new WebViewClient());
            webView.setWebChromeClient(new WebChromeClient());

            webView.addJavascriptInterface(
                new AndroidPrintBridge(), "AndroidPrint"
            );

            webView.loadUrl("file:///android_asset/index.html");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class AndroidPrintBridge {

        @JavascriptInterface
        public void printBill() {
            runOnUiThread(() -> {
                if (webView == null) return;

                PrintManager manager =
                    (PrintManager) getSystemService(Context.PRINT_SERVICE);

                if (manager != null) {
                    manager.print(
                        "Conveyance Bill",
                        webView.createPrintDocumentAdapter("Conveyance Bill"),
                        new PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .build()
                    );
                }
            });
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

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
