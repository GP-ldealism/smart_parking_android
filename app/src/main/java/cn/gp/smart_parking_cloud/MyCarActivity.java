package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MyCarActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private LinearLayout llAddCar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_car);

        initViews();
        setupListeners();
        loadMockData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        llAddCar = findViewById(R.id.ll_add_car);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        llAddCar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MyCarActivity.this, "添加车辆功能", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadMockData() {
    }
}