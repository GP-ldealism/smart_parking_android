package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MyWalletActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private TextView tvBalance;
    private MaterialButton btnRecharge;
    private MaterialButton btnWithdraw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_wallet);

        initViews();
        setupListeners();
        loadMockData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        tvBalance = findViewById(R.id.tv_balance);
        btnRecharge = findViewById(R.id.btn_recharge);
        btnWithdraw = findViewById(R.id.btn_withdraw);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnRecharge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MyWalletActivity.this, "充值功能", Toast.LENGTH_SHORT).show();
            }
        });

        btnWithdraw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MyWalletActivity.this, "提现功能", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMockData() {
        tvBalance.setText("128.00");
    }
}