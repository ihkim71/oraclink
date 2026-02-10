package com.thezooom.oraclink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.oraclink.sdk.OfferwallBuilder;
import com.oraclink.sdk.OraclinkReward;

public class MainActivity extends AppCompatActivity {

    private OraclinkReward oraclinkReward;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvStatus = findViewById(R.id.tvStatus);
        Button btnOfferwall = findViewById(R.id.btnOfferwall);

        // 1. OraclinkReward 인스턴스 생성
        oraclinkReward = new OraclinkReward();

        // 2. SDK 초기화
        String appCode = "SAMPLE_APP_CODE";
        String appUserId = "user_12345";

        oraclinkReward.initialize(this, appCode, appUserId, new OraclinkReward.OnOraclinkRewardListener() {
            @Override
            public void onResult(boolean result, String msg) {
                if (result) {
                    tvStatus.setText("SDK initialized successfully");
                    btnOfferwall.setEnabled(true);
                } else {
                    tvStatus.setText("SDK init failed: " + msg);
                    Toast.makeText(MainActivity.this, "Init failed: " + msg, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // 3. 오퍼월 열기
        btnOfferwall.setOnClickListener(v -> {
            OfferwallBuilder builder = oraclinkReward.createOfferwallBuilder();
            builder.setAppUniqKey("SAMPLE_UNIQ_KEY");
            builder.showOfferwall(MainActivity.this);
        });
    }
}
