package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.Coupon;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class MyCouponActivity extends AppCompatActivity {
    private static final String TAG = "MyCouponActivity";

    private ImageView ivBack;
    private ScrollView scrollView;
    private LinearLayout llCouponList;
    private TextView tvEmpty;
    private List<Coupon> couponList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_coupon);

        initViews();
        setupListeners();
        loadCoupons();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        scrollView = findViewById(R.id.scrollView);
        llCouponList = findViewById(R.id.ll_coupon_list);
        tvEmpty = findViewById(R.id.tv_empty);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
    }

    private void loadCoupons() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/coupon/user/" + userId + "/available";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");

                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null && data.length() > 0) {
                            parseCoupons(data);
                            runOnUiThread(() -> displayCoupons());
                        } else {
                            runOnUiThread(() -> showEmptyState());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(MyCouponActivity.this, message, Toast.LENGTH_SHORT).show();
                            showEmptyState();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyCouponActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyCouponActivity.this, error, Toast.LENGTH_LONG).show();
                    showEmptyState();
                });
            }
        });
    }

    private void parseCoupons(JSONArray data) {
        couponList.clear();
        for (int i = 0; i < data.length(); i++) {
            try {
                JSONObject obj = data.getJSONObject(i);
                Coupon coupon = new Coupon();
                coupon.setId(obj.optInt("id", 0));
                coupon.setName(obj.optString("name", ""));
                coupon.setType(obj.optInt("type", 0));
                coupon.setValue(obj.optDouble("value", 0));
                coupon.setMinAmount(obj.optDouble("minAmount", 0));
                coupon.setStartTime(obj.optString("startTime", ""));
                coupon.setEndTime(obj.optString("endTime", ""));
                coupon.setStatus(obj.optInt("status", 0));
                coupon.setCode(obj.optString("code", ""));
                couponList.add(coupon);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void displayCoupons() {
        llCouponList.removeAllViews();

        for (int i = 0; i < couponList.size(); i++) {
            Coupon coupon = couponList.get(i);
            View itemView = createCouponItemView(coupon);
            llCouponList.addView(itemView);

            if (i < couponList.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 8);
                divider.setLayoutParams(params);
                llCouponList.addView(divider);
            }
        }
    }

    private View createCouponItemView(Coupon coupon) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_coupon, llCouponList, false);

        TextView tvName = view.findViewById(R.id.tv_name);
        TextView tvType = view.findViewById(R.id.tv_type);
        TextView tvDiscount = view.findViewById(R.id.tv_discount);
        TextView tvMinAmount = view.findViewById(R.id.tv_min_amount);
        TextView tvTime = view.findViewById(R.id.tv_time);
        TextView tvCode = view.findViewById(R.id.tv_code);
        TextView tvStatus = view.findViewById(R.id.tv_status);

        tvName.setText(coupon.getName());
        tvType.setText(coupon.getTypeText());
        tvDiscount.setText(coupon.getDiscountText());
        tvMinAmount.setText("满" + (int)coupon.getMinAmount() + "元可用");
        tvTime.setText(formatTime(coupon.getStartTime()) + " ~ " + formatTime(coupon.getEndTime()));
        tvCode.setText("优惠码: " + coupon.getCode());
        tvStatus.setText(coupon.getStatusText());

        if (coupon.getStatus() == 0) {
            tvStatus.setTextColor(getResources().getColor(R.color.success));
        } else if (coupon.getStatus() == 1) {
            tvStatus.setTextColor(getResources().getColor(R.color.text_secondary));
        } else {
            tvStatus.setTextColor(getResources().getColor(R.color.error));
        }

        return view;
    }

    private void showEmptyState() {
        llCouponList.removeAllViews();
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty()) {
            return "";
        }
        try {
            return time.replace("T", " ").substring(0, 16);
        } catch (Exception e) {
            return time;
        }
    }
}
