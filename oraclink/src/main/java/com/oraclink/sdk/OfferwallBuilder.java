package com.oraclink.sdk;

import android.content.Context;
import android.content.Intent;

public class OfferwallBuilder {

    private final String appCode;
    private final String appUserId;
    private String appUniqKey;
    private String title;
    private String buttonBackgroundColor;
    private String buttonTextColor;
    private Server server = Server.PRODUCTION;
    private Mode mode = Mode.RELEASE;

    OfferwallBuilder(String appCode, String appUserId) {
        this.appCode = appCode;
        this.appUserId = appUserId;
    }

    public void setServer(Server server) {
        this.server = server;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setButtonBackgroundColor(String color) {
        this.buttonBackgroundColor = color;
    }

    public void setButtonTextColor(String color) {
        this.buttonTextColor = color;
    }

    public void setDebugMode(Mode mode) {
        this.mode = mode;
    }

    public void showOfferwall(Context context) {
        Intent intent = new Intent(context, OraclinkRewardWebViewActivity.class);
        intent.putExtra("appCode", appCode);
        intent.putExtra("appUserId", appUserId);
        intent.putExtra("server", server.name());
        intent.putExtra("mode", mode.name());
        intent.putExtra("title", title);
        intent.putExtra("buttonBackgroundColor", buttonBackgroundColor);
        intent.putExtra("buttonTextColor", buttonTextColor);
        context.startActivity(intent);
    }
}
