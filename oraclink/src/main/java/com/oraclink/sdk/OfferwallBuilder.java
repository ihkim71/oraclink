package com.oraclink.sdk;

import android.content.Context;
import android.content.Intent;

public class OfferwallBuilder {

    private final String appCode;
    private final String appUserId;
    private String title;
    private String buttonBackgroundColor;
    private String buttonTextColor;
    private Server server = Server.PRODUCTION;
    private Mode mode = Mode.RELEASE;
    private String rewardUnit = "P";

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

    public void setRewardUnit(String rewardUnit) {
        this.rewardUnit = rewardUnit;
    }

    public void showOfferwall(Context context) {
        Intent intent = new Intent(context, OraclinkRewardWebViewActivity.class);
        intent.putExtra(Constants.EXTRA_APP_CODE, appCode);
        intent.putExtra(Constants.EXTRA_APP_USER_ID, appUserId);
        intent.putExtra(Constants.EXTRA_SERVER, server.name());
        intent.putExtra(Constants.EXTRA_MODE, mode.name());
        intent.putExtra(Constants.EXTRA_TITLE, title);
        intent.putExtra(Constants.EXTRA_BTN_BG_COLOR, buttonBackgroundColor);
        intent.putExtra(Constants.EXTRA_BTN_TEXT_COLOR, buttonTextColor);
        intent.putExtra(Constants.EXTRA_REWARD_UNIT, rewardUnit);
        context.startActivity(intent);
    }
}
