package com.oraclink.sdk;

import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

public class OraclinkRewardWebViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.webview_reward);

        WebView webView = findViewById(R.id.webViewReward);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());

        String appCode = getIntent().getStringExtra("appCode");
        String appUserId = getIntent().getStringExtra("appUserId");
        String appUniqKey = getIntent().getStringExtra("appUniqKey");

        String url = Uri.parse("https://example.com/reward")
                .buildUpon()
                .appendQueryParameter("appCode", appCode)
                .appendQueryParameter("appUserId", appUserId)
                .appendQueryParameter("appUniqKey", appUniqKey)
                .build()
                .toString();

        webView.loadUrl(url);
    }
}
