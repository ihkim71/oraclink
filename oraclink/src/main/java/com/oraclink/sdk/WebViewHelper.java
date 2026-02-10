package com.oraclink.sdk;

import android.webkit.WebSettings;
import android.webkit.WebView;

public class WebViewHelper {

    public static void setup(WebView webView) {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new android.webkit.WebViewClient());
    }
}
