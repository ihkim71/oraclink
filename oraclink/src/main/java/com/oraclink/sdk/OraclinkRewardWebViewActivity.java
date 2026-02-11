package com.oraclink.sdk;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import android.widget.FrameLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class OraclinkRewardWebViewActivity extends AppCompatActivity {

    private static final String TAG = "OraclinkReward";
    private String DEV_SERVER = "https://offerwall-api.oraclink.dev";
    private String PROD_SERVER = "https://offerwall-api.oraclink.com";

    private String baseUrl;
    private String appCode;
    private String appUserId;
    private String adid = "";
    private String userIP = "";
    private String btnBgColor;
    private String btnTextColor;
    private final Map<String, JSONObject> campaignMap = new HashMap<>();
    private boolean isDebug = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String modeStr = getIntent().getStringExtra("mode");
        isDebug = Mode.DEBUG.name().equals(modeStr);

        Window window = getWindow();
        window.setStatusBarColor(Color.WHITE);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        setContentView(R.layout.webview_reward);

        WebView webView = findViewById(R.id.webViewReward);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new WebAppInterface(), "Android");

        TextView btnBack = findViewById(R.id.btnBack);
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);

        String headerTitle = getIntent().getStringExtra("title");
        if (headerTitle != null) {
            tvHeaderTitle.setText(headerTitle);
        }
        btnBack.setOnClickListener(v -> finish());

        appUserId = getIntent().getStringExtra("appUserId");
        appCode = getIntent().getStringExtra("appCode");
        btnBgColor = getIntent().getStringExtra("buttonBackgroundColor");
        btnTextColor = getIntent().getStringExtra("buttonTextColor");
        String server = getIntent().getStringExtra("server");
        logd("onCreate: appCode=" + appCode + ", server=" + server);

        baseUrl = server.equals(Server.DEVELOPMENT.name()) ? DEV_SERVER : PROD_SERVER;
        String apiUrl = baseUrl + "/v1/campaigns?channelUUID=" + appCode + "&targetPlatform=ALL";
        logd("API URL: " + apiUrl);

        new Thread(() -> {
            // ADID 가져오기
            try {
                AdvertisingIdClient.Info adInfo = AdvertisingIdClient.getAdvertisingIdInfo(this);
                adid = adInfo.getId();
                logd("ADID: " + adid);
            } catch (Exception e) {
                logw("Failed to get ADID", e);
            }

            // 공인 IP 가져오기
            try {
                HttpURLConnection ipConn = (HttpURLConnection) new URL("https://api.ipify.org").openConnection();
                ipConn.setRequestMethod("GET");
                ipConn.setConnectTimeout(3000);
                ipConn.setReadTimeout(3000);
                BufferedReader ipReader = new BufferedReader(new InputStreamReader(ipConn.getInputStream()));
                userIP = ipReader.readLine();
                ipReader.close();
                ipConn.disconnect();
                logd("UserIP: " + userIP);
            } catch (Exception e) {
                logw("Failed to get IP", e);
            }

            try {
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                logd("Response code: " + responseCode);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                conn.disconnect();

                logd("Response body: " + response);

                JSONObject json = new JSONObject(response.toString());
                JSONArray campaignList = json.getJSONArray("campaignList");
                logd("campaignList size: " + campaignList.length());

                StringBuilder cards = new StringBuilder();
                for (int i = 0; i < campaignList.length(); i++) {
                    JSONObject campaign = campaignList.getJSONObject(i);
                    String targetPlatform = campaign.optString("targetPlatform", "");
                    logd("Campaign[" + i + "] targetPlatform=" + targetPlatform + ", title=" + campaign.optString("title"));
                    if (!targetPlatform.equals("ALL") && !targetPlatform.equals("ANDROID")) {
                        logd("Campaign[" + i + "] skipped (platform filter)");
                        continue;
                    }

                    String campaignId = campaign.optString("id", "");
                    campaignMap.put(campaignId, campaign);

                    String imageUrl = "";
                    JSONArray imageList = campaign.optJSONArray("imageList");
                    if (imageList != null && imageList.length() > 0) {
                        imageUrl = imageList.getJSONObject(0).optString("url", "");
                    }
                    String title = campaign.optString("title", "");
                    String description = campaign.optString("description", "");
                    int channelCost = campaign.optInt("channelCost", 0);

                    cards.append("<div class=\"card\" onclick=\"Android.onCampaignClick('")
                            .append(escapeJs(campaignId)).append("')\">")
                            .append("<img src=\"").append(escapeHtml(imageUrl)).append("\" alt=\"\"/>")
                            .append("<div class=\"card-body\">")
                            .append("<h3>").append(escapeHtml(title)).append("</h3>")
                            .append("<p>").append(escapeHtml(description)).append("</p>")
                            .append("<span class=\"point\">").append(channelCost).append(" P</span>")
                            .append("</div>")
                            .append("</div>");
                }

                String html = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                        + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                        + "<style>"
                        + "* { margin:0; padding:0; box-sizing:border-box; }"
                        + "body { font-family:-apple-system,sans-serif; background:#f5f5f5; padding:16px; }"
                        + ".card { background:#fff; border-radius:12px; overflow:hidden; margin-bottom:16px; box-shadow:0 2px 8px rgba(0,0,0,0.08); cursor:pointer; }"
                        + ".card:active { opacity:0.7; }"
                        + ".card img { width:100%; height:180px; object-fit:cover; }"
                        + ".card-body { padding:14px 16px; }"
                        + ".card-body h3 { font-size:16px; margin-bottom:6px; color:#222; }"
                        + ".card-body p { font-size:13px; color:#666; margin-bottom:8px; }"
                        + ".point { font-size:14px; font-weight:bold; color:#ff6600; }"
                        + "</style></head><body>"
                        + cards
                        + "</body></html>";

                logd("Loading HTML into WebView, length=" + html.length());
                runOnUiThread(() -> webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null));
            } catch (Exception e) {
                loge("API call failed", e);
            }
        }).start();
    }

    private class WebAppInterface {
        @JavascriptInterface
        public void onCampaignClick(String campaignId) {
            logd("Campaign clicked: " + campaignId);
            new Thread(() -> {
                try {
                    String joinUrl = baseUrl + "/v1/campaigns/" + campaignId + "/join";
                    logd("Join URL: " + joinUrl);

                    logd("Join appCode: " + appCode);
                    logd("Join adid: " + adid);
                    logd("Join channelUserId: " + appUserId);

                    JSONObject body = new JSONObject();
                    body.put("channelUUID", appCode);
                    body.put("platform", "ANDROID");
                    body.put("adid", adid);
                    body.put("channelUserId", appUserId);
                    body.put("userIP", userIP);

                    HttpURLConnection conn = (HttpURLConnection) new URL(joinUrl).openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json");
                    conn.setDoOutput(true);

                    OutputStream os = conn.getOutputStream();
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                    os.close();

                    int responseCode = conn.getResponseCode();
                    logd("Join response code: " + responseCode);

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    conn.disconnect();

                    logd("Join response: " + response);

                    JSONObject result = new JSONObject(response.toString());
                    int resultCode = result.optInt("resultCode", -1);
                    String landingURL = result.optString("landingURL", "");

                    if (resultCode == 0) {
                        JSONObject campaign = campaignMap.get(campaignId);
                        if (campaign != null) {
                            runOnUiThread(() -> showCampaignDetail(campaign, landingURL));
                        }
                    } else {
                        logw("Join failed, resultCode=" + resultCode, null);
                    }
                } catch (Exception e) {
                    loge("Join API call failed", e);
                }
            }).start();
        }
    }

    private void showCampaignDetail(JSONObject campaign, String landingURL) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_campaign, null);
        dialog.setContentView(view);

        ImageView sheetImage = view.findViewById(R.id.sheetImage);
        TextView sheetTitle = view.findViewById(R.id.sheetTitle);
        TextView sheetDescription = view.findViewById(R.id.sheetDescription);
        TextView sheetActionDescription = view.findViewById(R.id.sheetActionDescription);
        TextView sheetCaution = view.findViewById(R.id.sheetCaution);
        TextView sheetCost = view.findViewById(R.id.sheetCost);
        Button btnJoin = view.findViewById(R.id.btnJoin);

        // 버튼 색상 적용
        GradientDrawable btnBackground = new GradientDrawable();
        btnBackground.setShape(GradientDrawable.RECTANGLE);
        btnBackground.setCornerRadius(12 * getResources().getDisplayMetrics().density);
        btnBackground.setColor(btnBgColor != null ? Color.parseColor(btnBgColor) : Color.parseColor("#FF00EE"));
        btnJoin.setBackground(btnBackground);
        btnJoin.setTextColor(btnTextColor != null ? Color.parseColor(btnTextColor) : Color.WHITE);

        sheetTitle.setText(campaign.optString("title", ""));
        sheetDescription.setText(campaign.optString("description", ""));
        sheetActionDescription.setText(campaign.optString("actionDescription", ""));
        sheetCaution.setText(campaign.optString("caution", ""));
        sheetCost.setText(campaign.optInt("channelCost", 0) + " P");

        // 이미지 로드
        String imageUrl = "";
        JSONArray imageList = campaign.optJSONArray("imageList");
        if (imageList != null && imageList.length() > 0) {
            imageUrl = imageList.optJSONObject(0).optString("url", "");
        }
        if (!imageUrl.isEmpty()) {
            String finalImageUrl = imageUrl;
            new Thread(() -> {
                try {
                    InputStream in = new URL(finalImageUrl).openStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(in);
                    in.close();
                    runOnUiThread(() -> sheetImage.setImageBitmap(bitmap));
                } catch (Exception e) {
                    loge("Image load failed", e);
                }
            }).start();
        }

        btnJoin.setOnClickListener(v -> {
            dialog.dismiss();
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(landingURL));
            startActivity(browserIntent);
        });

        dialog.show();

        FrameLayout bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            bottomSheet.setBackground(getDrawable(R.drawable.bottom_sheet_rounded));
        }
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeJs(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"");
    }

    private void logd(String msg) {
        if (isDebug) Log.d(TAG, msg);
    }

    private void logw(String msg, Throwable t) {
        if (isDebug) {
            if (t != null) Log.w(TAG, msg, t);
            else Log.w(TAG, msg);
        }
    }

    private void loge(String msg, Throwable t) {
        if (isDebug) Log.e(TAG, msg, t);
    }
}
