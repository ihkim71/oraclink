package com.oraclink.sdk;

import android.content.Context;

public class OraclinkReward {

    public interface OnOraclinkRewardListener {
        void onResult(boolean result, String msg);
    }

    private String appCode;
    private String appUserId;

    public void initialize(Context context, String appCode, String appUserId, OnOraclinkRewardListener listener) {
        if (appCode == null || appCode.isEmpty()) {
            if (listener != null) {
                listener.onResult(false, "appCode is required");
            }
            return;
        }
        if (appUserId == null || appUserId.isEmpty()) {
            if (listener != null) {
                listener.onResult(false, "appUserId is required");
            }
            return;
        }

        this.appCode = appCode;
        this.appUserId = appUserId;

        if (listener != null) {
            listener.onResult(true, "initialized");
        }
    }

    public OfferwallBuilder createOfferwallBuilder() {
        return new OfferwallBuilder(appCode, appUserId);
    }
}
