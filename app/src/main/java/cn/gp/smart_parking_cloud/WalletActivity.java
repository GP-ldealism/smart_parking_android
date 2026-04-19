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

import cn.gp.smart_parking_cloud.model.Payment;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class WalletActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvBalance;
    private TextView tvEmpty;
    private ScrollView scrollView;
    private LinearLayout llTransactionList;
    private List<Payment> paymentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_wallet);

        initViews();
        setupListeners();
        loadPayments();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvBalance = findViewById(R.id.tv_balance);
        tvEmpty = findViewById(R.id.tv_empty);
        scrollView = findViewById(R.id.scrollView);
        llTransactionList = findViewById(R.id.ll_transaction_list);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadPayments() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/payment/user?userId=" + userId;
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
                            parsePayments(data);
                            runOnUiThread(() -> displayPayments());
                        } else {
                            runOnUiThread(() -> showEmptyState());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(WalletActivity.this, message, Toast.LENGTH_SHORT).show();
                            showEmptyState();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(WalletActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(WalletActivity.this, error, Toast.LENGTH_LONG).show();
                    showEmptyState();
                });
            }
        });
    }

    private void parsePayments(JSONArray data) {
        paymentList.clear();
        double totalAmount = 0;
        for (int i = 0; i < data.length(); i++) {
            try {
                JSONObject obj = data.getJSONObject(i);
                Payment payment = new Payment();
                payment.setId(obj.optInt("id", 0));
                payment.setOrderId(obj.optInt("orderId", 0));
                payment.setPaymentNo(obj.optString("paymentNo", ""));
                payment.setAmount(obj.optDouble("amount", 0));
                payment.setPaymentMethod(obj.optInt("paymentMethod", 0));
                payment.setPaymentStatus(obj.optInt("paymentStatus", 0));
                payment.setTransactionId(obj.optString("transactionId", ""));
                payment.setPaymentTime(obj.optString("paymentTime", ""));
                paymentList.add(payment);
                if (payment.getPaymentStatus() == 1) {
                    totalAmount += payment.getAmount();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        final double finalTotal = totalAmount;
        runOnUiThread(() -> tvBalance.setText(String.format("%.2f", finalTotal)));
    }

    private void displayPayments() {
        llTransactionList.removeAllViews();

        for (int i = 0; i < paymentList.size(); i++) {
            Payment payment = paymentList.get(i);
            View itemView = createPaymentItemView(payment);
            llTransactionList.addView(itemView);

            if (i < paymentList.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                divider.setLayoutParams(params);
                divider.setBackgroundColor(getResources().getColor(android.R.color.darker_gray, null));
                llTransactionList.addView(divider);
            }
        }
    }

    private View createPaymentItemView(Payment payment) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_payment_simple, llTransactionList, false);

        TextView tvType = view.findViewById(R.id.tv_payment_type);
        TextView tvTime = view.findViewById(R.id.tv_payment_time);
        TextView tvAmount = view.findViewById(R.id.tv_payment_amount);

        tvType.setText(payment.getPaymentMethodText());
        tvTime.setText(formatTime(payment.getPaymentTime()));
        tvAmount.setText(String.format("¥%.2f", payment.getAmount()));

        if (payment.getPaymentStatus() == 1) {
            tvAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark, null));
        } else {
            tvAmount.setTextColor(getResources().getColor(android.R.color.darker_gray, null));
        }

        return view;
    }

    private void showEmptyState() {
        llTransactionList.removeAllViews();
        tvEmpty.setVisibility(View.VISIBLE);
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty()) {
            return "";
        }
        try {
            return time.replace("T", " ").substring(0, 19);
        } catch (Exception e) {
            return time;
        }
    }
}