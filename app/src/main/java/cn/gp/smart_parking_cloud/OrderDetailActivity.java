package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import cn.gp.smart_parking_cloud.model.ParkingOrder;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class OrderDetailActivity extends AppCompatActivity {
    private static final String TAG = "OrderDetailActivity";

    private ImageView ivBack;
    private TextView tvOrderNo;
    private TextView tvStatus;
    private TextView tvPlateNumber;
    private TextView tvSpaceNo;
    private TextView tvParkingLotName;
    private TextView tvStartTime;
    private TextView tvEndTime;
    private TextView tvDuration;
    private TextView tvAmount;
    private MaterialButton btnPay;
    private MaterialButton btnCancel;

    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        orderId = getIntent().getIntExtra("orderId", 0);

        initViews();
        setupListeners();
        loadOrderDetail();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvOrderNo = findViewById(R.id.tv_order_no);
        tvStatus = findViewById(R.id.tv_status);
        tvPlateNumber = findViewById(R.id.tv_plate_number);
        tvSpaceNo = findViewById(R.id.tv_space_no);
        tvParkingLotName = findViewById(R.id.tv_parking_lot_name);
        tvStartTime = findViewById(R.id.tv_start_time);
        tvEndTime = findViewById(R.id.tv_end_time);
        tvDuration = findViewById(R.id.tv_duration);
        tvAmount = findViewById(R.id.tv_amount);
        btnPay = findViewById(R.id.btn_pay);
        btnCancel = findViewById(R.id.btn_cancel);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        btnPay.setOnClickListener(v -> {
            // 跳转到支付页面或直接调用支付
            Toast.makeText(this, "跳转到支付", Toast.LENGTH_SHORT).show();
        });
        
        btnCancel.setOnClickListener(v -> cancelOrder());
    }

    private void loadOrderDetail() {
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingOrder/" + orderId;
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONObject data = jsonResponse.optJSONObject("data");
                        if (data != null) {
                            runOnUiThread(() -> displayOrderDetail(data));
                            // 加载预测数据
                            long parkingLotId = data.optLong("parkingLotId");
                            if (parkingLotId > 0) {
                                loadPrediction(parkingLotId);
                            }
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(OrderDetailActivity.this, 
                                jsonResponse.optString("message", "获取订单详情失败"), 
                                Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(OrderDetailActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(OrderDetailActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadPrediction(long parkingLotId) {
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/algorithm/prediction/" + parkingLotId + "?hoursAhead=6";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        android.util.Log.d("OrderDetailActivity", "预测数据获取成功: " + response);
                        // 可以在这里显示预测数据
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
                android.util.Log.e("OrderDetailActivity", "预测数据获取失败: " + error);
            }
        });
    }

    private void displayOrderDetail(JSONObject data) {
        tvOrderNo.setText("订单号: " + data.optString("orderNo", ""));
        tvPlateNumber.setText(data.optString("plateNumber", ""));
        tvSpaceNo.setText(data.optString("spaceNo", ""));
        tvParkingLotName.setText(data.optString("parkingLotName", "停车场"));
        tvStartTime.setText(formatTime(data.optString("startTime", "")));
        
        // 处理结束时间显示：如果为空，显示"持续计时中"
        String endTimeStr = formatTime(data.optString("endTime", ""));
        if (endTimeStr.isEmpty()) {
            endTimeStr = "持续计时中";
        }
        tvEndTime.setText(endTimeStr);
        
        int durationMinutes = data.optInt("durationMinutes", 0);
        tvDuration.setText(formatDuration(durationMinutes));
        
        double amount = data.optDouble("amount", 0);
        tvAmount.setText(String.format("¥%.2f", amount));
        
        int status = data.optInt("status", 0);
        tvStatus.setText(getStatusText(status));
        
        if (status == 0) {
            btnPay.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.VISIBLE);
        } else {
            btnPay.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        }
    }

    private void cancelOrder() {
        // 先获取订单详情，检查是否可以取消
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingOrder/" + orderId;
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONObject data = jsonResponse.optJSONObject("data");
                        if (data != null) {
                            int status = data.optInt("status", -1);
                            int durationMinutes = data.optInt("durationMinutes", 0);
                            
                            // 检查订单状态
                            if (status != 0) {
                                runOnUiThread(() -> {
                                    Toast.makeText(OrderDetailActivity.this, "订单状态不允许取消", Toast.LENGTH_SHORT).show();
                                });
                                return;
                            }
                            
                            // 检查是否在10分钟内
                            if (durationMinutes > 10) {
                                runOnUiThread(() -> {
                                    Toast.makeText(OrderDetailActivity.this, "预约成功后超过10分钟，不可取消订单", Toast.LENGTH_SHORT).show();
                                });
                                return;
                            }
                            
                            // 通过校验，执行取消操作
                            performCancelOrder(token);
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(OrderDetailActivity.this, "获取订单信息失败", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(OrderDetailActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(OrderDetailActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void performCancelOrder(String token) {
        String endpoint = "/parkingOrder/" + orderId + "/cancel";
        ApiUtil.post(endpoint, "{}", token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    runOnUiThread(() -> {
                        if (code == 20000) {
                            Toast.makeText(OrderDetailActivity.this, "订单取消成功", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(OrderDetailActivity.this, 
                                jsonResponse.optString("message", "取消失败"), 
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(OrderDetailActivity.this, "取消订单失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(OrderDetailActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String formatTime(String time) {
        if (time == null || time.isEmpty() || "null".equals(time)) {
            return "";
        }
        try {
            return time.replace("T", " ").substring(0, 19);
        } catch (Exception e) {
            return time;
        }
    }

    private String formatDuration(int minutes) {
        if (minutes <= 0) {
            return "0分钟";
        }
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (hours > 0) {
            return hours + "小时" + mins + "分钟";
        }
        return mins + "分钟";
    }

    private String getStatusText(int status) {
        switch (status) {
            case 0:
                return "进行中";
            case 1:
                return "已完成";
            case 2:
                return "已取消";
            default:
                return "未知";
        }
    }
}
