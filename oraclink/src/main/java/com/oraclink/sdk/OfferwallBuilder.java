package com.oraclink.sdk;

import android.content.Context;
import android.content.Intent;

public class OfferwallBuilder {

    private final String appCode;
    private final String appUserId;
    private String appUniqKey;

    OfferwallBuilder(String appCode, String appUserId) {
        this.appCode = appCode;
        this.appUserId = appUserId;
    }

    public void setAppUniqKey(String appUniqKey) {
        this.appUniqKey = appUniqKey;
    }

    public void showOfferwall(Context context) {
        Intent intent = new Intent(context, OraclinkRewardWebViewActivity.class);
        intent.putExtra("appCode", appCode);
        intent.putExtra("appUserId", appUserId);
        intent.putExtra("appUniqKey", appUniqKey);
        context.startActivity(intent);
    }
}
