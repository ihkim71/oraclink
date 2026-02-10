package com.oraclink.sdk;

import android.os.Bundle;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

public class OraclinkRewardWebViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.webview_reward);

        WebView webView = findViewById(R.id.webViewReward);
        WebViewHelper.setup(webView);

        webView.loadUrl("https://example.com/reward");
    }
}

