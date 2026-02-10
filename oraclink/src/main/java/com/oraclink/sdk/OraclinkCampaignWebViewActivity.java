package com.oraclink.sdk;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

public class OraclinkCampaignWebViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.webview_campaign);

        WebView webView = findViewById(R.id.webViewCampaign);
        WebViewHelper.setup(webView);

        webView.loadUrl("https://example.com/campaign");
    }
}

