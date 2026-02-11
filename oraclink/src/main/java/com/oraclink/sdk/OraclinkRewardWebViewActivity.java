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
import androidx.appcompat.widget.AppCompatButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import com.google.android.material.imageview.ShapeableImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OraclinkRewardWebViewActivity extends AppCompatActivity {

    private static final int PAGE_SIZE = 5;
    private static final Map<String, String> TYPE_LABELS = new LinkedHashMap<>();
    static {
        TYPE_LABELS.put("INSTALL", "설치형");
        TYPE_LABELS.put("ACTION", "참여형");
        TYPE_LABELS.put("PURCHASE", "쇼핑형");
        TYPE_LABELS.put("ENGAGEMENT", "실행형");
        TYPE_LABELS.put("CLICK", "클릭형");
        TYPE_LABELS.put("SNS", "SNS형");
        TYPE_LABELS.put("QUIZ", "퀴즈형");
        TYPE_LABELS.put("MULTI_REWARD", "멀티리워드형");
        TYPE_LABELS.put("INSURANCE", "보험형");
    }

    private WebView webView;
    private ProgressBar progressBar;
    private String baseUrl;
    private String appCode;
    private String appUserId;
    private String adid = "";
    private String userIP = "";
    private String btnBgColor;
    private String btnTextColor;
    private String rewardUnit;
    private final Map<String, JSONObject> campaignMap = new HashMap<>();
    private final List<JSONObject> allCampaigns = new ArrayList<>();
    private boolean isDebug = false;
    private String selectedType = null;
    private int displayedCount = 0;
    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String modeStr = getIntent().getStringExtra(Constants.EXTRA_MODE);
        rewardUnit =  getIntent().getStringExtra(Constants.EXTRA_REWARD_UNIT);
        isDebug = Mode.DEBUG.name().equals(modeStr);

        Window window = getWindow();
        window.setStatusBarColor(Color.WHITE);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        setContentView(R.layout.webview_reward);

        progressBar = findViewById(R.id.progressBar);
        TextView tvError = findViewById(R.id.tvError);
        webView = findViewById(R.id.webViewReward);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new WebAppInterface(), "Android");

        ImageView btnBack = findViewById(R.id.btnBack);
        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);

        String headerTitle = getIntent().getStringExtra(Constants.EXTRA_TITLE);
        if (headerTitle != null) {
            tvHeaderTitle.setText(headerTitle);
        }
        btnBack.setOnClickListener(v -> finish());

        appUserId = getIntent().getStringExtra(Constants.EXTRA_APP_USER_ID);
        appCode = getIntent().getStringExtra(Constants.EXTRA_APP_CODE);
        btnBgColor = getIntent().getStringExtra(Constants.EXTRA_BTN_BG_COLOR);
        btnTextColor = getIntent().getStringExtra(Constants.EXTRA_BTN_TEXT_COLOR);
        String server = getIntent().getStringExtra(Constants.EXTRA_SERVER);
        logd("onCreate: appCode=" + appCode + ", server=" + server);

        baseUrl = server.equals(Server.DEVELOPMENT.name()) ? Constants.DEV_SERVER : Constants.PROD_SERVER;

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
                HttpURLConnection ipConn = (HttpURLConnection) new URL(Constants.IP_LOOKUP_URL).openConnection();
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
                JSONObject json = fetchAllCampaigns();
                JSONArray campaignList = json.getJSONArray("campaignList");
                logd("campaignList size: " + campaignList.length());

                // 캠페인 파싱 및 타입 수집
                allCampaigns.clear();
                Set<String> types = new LinkedHashSet<>();
                for (int i = 0; i < campaignList.length(); i++) {
                    JSONObject campaign = campaignList.getJSONObject(i);
                    String targetPlatform = campaign.optString("targetPlatform", "");
                    if (!targetPlatform.equals("ALL") && !targetPlatform.equals("ANDROID")) continue;
                    allCampaigns.add(campaign);
                    campaignMap.put(campaign.optString("id", ""), campaign);
                    String type = campaign.optString("type", "");
                    if (!type.isEmpty()) types.add(type);
                }

                selectedType = null;
                List<JSONObject> filtered = getFilteredCampaigns();
                displayedCount = Math.min(PAGE_SIZE, filtered.size());
                String cards = buildCardsHtml(filtered, 0, displayedCount);
                boolean hasMore = displayedCount < filtered.size();
                String tabsHtml = buildTabsHtml(types);

                String html = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\">"
                        + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                        + "<style>"
                        + "* { margin:0; padding:0; box-sizing:border-box; }"
                        + "body { font-family:-apple-system,sans-serif; background:#f5f5f5; padding:0; padding-top:46px; }"
                        + ".tabs { display:flex; gap:16px; padding:12px 16px; overflow-x:auto; -webkit-overflow-scrolling:touch; background:#fff; border-bottom:1px solid #eee; position:fixed; top:0; left:0; right:0; z-index:10; }"
                        + ".tab { font-size:13px; color:#999; cursor:pointer; flex-shrink:0; padding-bottom:6px; border-bottom:2px solid transparent; font-weight:500; }"
                        + ".tab.active { color:#222; border-bottom:2px solid #222; font-weight:700; }"
                        + "#cards { padding:16px; }"
                        + ".card { background:#fff; border-radius:12px; overflow:hidden; margin-bottom:16px; box-shadow:0 2px 8px rgba(0,0,0,0.08); cursor:pointer; }"
                        + ".card:active { opacity:0.7; }"
                        + ".card img { width:100%; height:180px; object-fit:cover; }"
                        + ".card-body { padding:14px 16px; }"
                        + ".card-body h3 { font-size:16px; margin-bottom:6px; color:#222; }"
                        + ".card-info { display:flex; justify-content:space-between; align-items:center; }"
                        + ".card-body p { font-size:13px; color:#666; margin:0; }"
                        + ".badge { display:inline-flex; align-items:center; gap:4px; background:#ff6600; color:#fff; font-size:12px; font-weight:700; padding:4px 10px; border-radius:12px; flex-shrink:0; }"
                        + "#loader { text-align:center; padding:20px; }"
                        + ".spinner { width:28px; height:28px; border:3px solid #ddd; border-top:3px solid #ff6600; border-radius:50%; animation:spin 0.8s linear infinite; margin:0 auto; }"
                        + "@keyframes spin { to { transform:rotate(360deg); } }"
                        + "</style></head><body>"
                        + tabsHtml
                        + "<div id=\"cards\">" + cards + "</div>"
                        + "<div id=\"loader\" style=\"display:" + (hasMore ? "block" : "none") + "\"><div class=\"spinner\"></div></div>"
                        + "<script>"
                        + "var _loading=false, _hasMore=" + hasMore + ";"
                        + "window.addEventListener('scroll',function(){"
                        + "if(!_loading && _hasMore && (window.innerHeight+window.scrollY)>=document.body.offsetHeight-200){"
                        + "_loading=true; Android.loadMore();"
                        + "}});"
                        + "function appendCards(html,more){"
                        + "document.getElementById('cards').insertAdjacentHTML('beforeend',html);"
                        + "document.getElementById('loader').style.display=more?'block':'none';"
                        + "_loading=false; _hasMore=more;"
                        + "}"
                        + "function replaceCards(type,html,more){"
                        + "document.getElementById('cards').innerHTML=html;"
                        + "document.getElementById('loader').style.display=more?'block':'none';"
                        + "_loading=false; _hasMore=more;"
                        + "window.scrollTo(0,0);"
                        + "document.querySelectorAll('.tab').forEach(function(t){t.classList.remove('active');});"
                        + "var sel=document.querySelector('.tab[data-type=\"'+type+'\"]');"
                        + "if(sel) sel.classList.add('active');"
                        + "}"
                        + "</script>"
                        + "</body></html>";

                logd("Loading HTML into WebView, length=" + html.length());
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null);
                });
            } catch (Exception e) {
                loge("API call failed", e);
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    webView.setVisibility(View.GONE);
                    tvError.setText("현재 진행중인 캠페인이 없습니다.");
                    tvError.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }

    private JSONObject fetchAllCampaigns() throws Exception {
        String apiUrl = baseUrl + "/v1/campaigns?channelUUID=" + appCode + "&targetPlatform=ALL";
        logd("API URL: " + apiUrl);

        HttpURLConnection conn = (HttpURLConnection) new URL(apiUrl).openConnection();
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
        return new JSONObject(response.toString());
    }

    private String buildTabsHtml(Set<String> types) {
        StringBuilder tabs = new StringBuilder();
        tabs.append("<div class=\"tabs\">");
        tabs.append("<div class=\"tab active\" data-type=\"ALL\" onclick=\"Android.onTabClick('ALL')\">전체</div>");
        for (Map.Entry<String, String> entry : TYPE_LABELS.entrySet()) {
            if (types.contains(entry.getKey())) {
                tabs.append("<div class=\"tab\" data-type=\"")
                        .append(entry.getKey())
                        .append("\" onclick=\"Android.onTabClick('")
                        .append(entry.getKey())
                        .append("')\">")
                        .append(entry.getValue())
                        .append("</div>");
            }
        }
        tabs.append("</div>");
        return tabs.toString();
    }

    private List<JSONObject> getFilteredCampaigns() {
        if (selectedType == null) return allCampaigns;
        List<JSONObject> filtered = new ArrayList<>();
        for (JSONObject c : allCampaigns) {
            if (selectedType.equals(c.optString("type", ""))) {
                filtered.add(c);
            }
        }
        return filtered;
    }

    private String buildCardsHtml(List<JSONObject> campaigns, int start, int end) {
        StringBuilder cards = new StringBuilder();
        for (int i = start; i < end; i++) {
            JSONObject campaign = campaigns.get(i);
            String campaignId = campaign.optString("id", "");

            String imageUrl = "";
            JSONArray imageList = campaign.optJSONArray("imageList");
            if (imageList != null && imageList.length() > 0) {
                imageUrl = imageList.optJSONObject(0).optString("url", "");
            }
            String title = campaign.optString("title", "");
            String description = campaign.optString("description", "");
            int channelCost = campaign.optInt("channelCost", 0);

            cards.append("<div class=\"card\" onclick=\"Android.onCampaignClick('")
                    .append(escapeJs(campaignId)).append("')\">")
                    .append("<img src=\"").append(escapeHtml(imageUrl)).append("\" alt=\"\"/>")
                    .append("<div class=\"card-body\">")
                    .append("<h3>").append(escapeHtml(title)).append("</h3>")
                    .append("<div class=\"card-info\">")
                    .append("<p>").append(escapeHtml(description)).append("</p>")
                    .append("<span class=\"badge\">").append(channelCost).append(" ").append(escapeHtml(rewardUnit)).append("</span>")
                    .append("</div>")
                    .append("</div>")
                    .append("</div>");
        }
        return cards.toString();
    }

    private String escapeForJsString(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("</", "<\\/");
    }

    private class WebAppInterface {
        @JavascriptInterface
        public void loadMore() {
            if (isLoading) return;
            isLoading = true;

            List<JSONObject> filtered = getFilteredCampaigns();
            int start = displayedCount;
            int end = Math.min(start + PAGE_SIZE, filtered.size());
            if (start >= filtered.size()) {
                isLoading = false;
                return;
            }

            String cards = buildCardsHtml(filtered, start, end);
            displayedCount = end;
            boolean hasMore = displayedCount < filtered.size();
            logd("loadMore: displayed=" + displayedCount + "/" + filtered.size());

            String escaped = escapeForJsString(cards);
            String js = "appendCards('" + escaped + "'," + hasMore + ")";
            runOnUiThread(() -> webView.evaluateJavascript(js, null));
            isLoading = false;
        }

        @JavascriptInterface
        public void onTabClick(String type) {
            selectedType = "ALL".equals(type) ? null : type;
            logd("onTabClick: type=" + type + ", selectedType=" + selectedType);

            List<JSONObject> filtered = getFilteredCampaigns();
            displayedCount = Math.min(PAGE_SIZE, filtered.size());
            String cards = buildCardsHtml(filtered, 0, displayedCount);
            boolean hasMore = displayedCount < filtered.size();

            String escaped = escapeForJsString(cards);
            String js = "replaceCards('" + type + "','" + escaped + "'," + hasMore + ")";
            runOnUiThread(() -> webView.evaluateJavascript(js, null));
        }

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
        BottomSheetDialog dialog = new BottomSheetDialog(this, R.style.Theme_Oraclink_BottomSheet);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_campaign, null);
        dialog.setContentView(view);

        ShapeableImageView sheetImage = view.findViewById(R.id.sheetImage);
        TextView sheetTitle = view.findViewById(R.id.sheetTitle);
        TextView sheetDescription = view.findViewById(R.id.sheetDescription);
        TextView sheetActionDescription = view.findViewById(R.id.sheetActionDescription);
        TextView sheetCaution = view.findViewById(R.id.sheetCaution);
        TextView sheetCost = view.findViewById(R.id.sheetCost);
        AppCompatButton btnJoin = view.findViewById(R.id.btnJoin);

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
        GradientDrawable costBadge = new GradientDrawable();
        costBadge.setShape(GradientDrawable.RECTANGLE);
        costBadge.setCornerRadius(12 * getResources().getDisplayMetrics().density);
        costBadge.setColor(Color.parseColor("#ff6600"));
        sheetCost.setBackground(costBadge);
        sheetCost.setText(campaign.optInt("channelCost", 0) + " " + (rewardUnit != null ? rewardUnit : ""));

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
        if (isDebug) Log.d(Constants.TAG, msg);
    }

    private void logw(String msg, Throwable t) {
        if (isDebug) {
            if (t != null) Log.w(Constants.TAG, msg, t);
            else Log.w(Constants.TAG, msg);
        }
    }

    private void loge(String msg, Throwable t) {
        if (isDebug) Log.e(Constants.TAG, msg, t);
    }
}
