package com.thezooom.oraclink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.oraclink.sdk.Mode;
import com.oraclink.sdk.OfferwallBuilder;
import com.oraclink.sdk.OraclinkReward;
import com.oraclink.sdk.Server;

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
        String appCode = "0e85a247-a23f-4b7a-969a-ee98feaf027c";
        String appUserId = "16376";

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
            builder.setDebugMode(Mode.DEBUG);
            builder.setTitle("오라클링크");
            builder.setButtonBackgroundColor("#14c9c9");
            builder.setButtonTextColor("#FFFFFF");
            builder.setRewardUnit("캐시");
            builder.setServer(Server.DEVELOPMENT);
            builder.showOfferwall(MainActivity.this);
        });
    }
}
