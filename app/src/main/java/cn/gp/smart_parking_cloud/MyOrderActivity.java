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

import com.alipay.sdk.app.EnvUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.ParkingOrder;
import cn.gp.smart_parking_cloud.model.Coupon;
import cn.gp.smart_parking_cloud.util.AlipayUtil;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class MyOrderActivity extends AppCompatActivity {
    private static final String TAG = "MyOrderActivity";

    private ImageView ivBack;
    private ScrollView scrollView;
    private LinearLayout llOrderList;
    private TextView tvEmpty;
    private List<ParkingOrder> orderList = new ArrayList<>();
    private List<Coupon> availableCoupons = new ArrayList<>();
    private Coupon selectedCoupon;
    private ParkingOrder currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 真的坑我   ！！！！！！！！！！！！！！  沙箱测试：必须在支付接口调用前设置
        EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_order);

        initViews();
        setupListeners();
        loadOrders();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        scrollView = findViewById(R.id.scrollView);
        llOrderList = findViewById(R.id.ll_order_list);
        tvEmpty = findViewById(R.id.tv_empty);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void loadOrders() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/parkingOrder/user?userId=" + userId;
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
                            parseOrders(data);
                            runOnUiThread(() -> displayOrders());
                        } else {
                            runOnUiThread(() -> showEmptyState());
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(MyOrderActivity.this, message, Toast.LENGTH_SHORT).show();
                            showEmptyState();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyOrderActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                        showEmptyState();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyOrderActivity.this, error, Toast.LENGTH_LONG).show();
                    showEmptyState();
                });
            }
        });
    }

    private void parseOrders(JSONArray data) {
        orderList.clear();
        for (int i = 0; i < data.length(); i++) {
            try {
                JSONObject obj = data.getJSONObject(i);
                ParkingOrder order = new ParkingOrder();
                order.setId(obj.optInt("id", 0));
                order.setOrderNo(obj.optString("orderNo", ""));
                order.setUserId(obj.optInt("userId", 0));
                order.setParkingLotId(obj.optInt("parkingLotId", 0));
                order.setSpaceNo(obj.optString("spaceNo", ""));
                order.setPlateNumber(obj.optString("plateNumber", ""));
                order.setType(obj.optInt("type", 0));
                order.setStartTime(obj.optString("startTime", ""));
                order.setEndTime(obj.optString("endTime", ""));
                order.setDurationMinutes(obj.optInt("durationMinutes", 0));
                order.setAmount(obj.optDouble("amount", 0));
                order.setStatus(obj.optInt("status", 0));
                orderList.add(order);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void displayOrders() {
        llOrderList.removeAllViews();

        for (int i = 0; i < orderList.size(); i++) {
            ParkingOrder order = orderList.get(i);
            View itemView = createOrderItemView(order);
            llOrderList.addView(itemView);

            if (i < orderList.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 8);
                divider.setLayoutParams(params);
                llOrderList.addView(divider);
            }
        }
    }

    private View createOrderItemView(ParkingOrder order) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_parking_order, llOrderList, false);

        TextView tvOrderNo = view.findViewById(R.id.tv_order_no);
        TextView tvStatus = view.findViewById(R.id.tv_status);
        TextView tvPlateNumber = view.findViewById(R.id.tv_plate_number);
        TextView tvSpaceAndDuration = view.findViewById(R.id.tv_space_and_duration);
        TextView tvTime = view.findViewById(R.id.tv_time);
        TextView tvAmount = view.findViewById(R.id.tv_amount);
        com.google.android.material.button.MaterialButton btnPay = view.findViewById(R.id.btn_pay);
        com.google.android.material.button.MaterialButton btnCancel = view.findViewById(R.id.btn_cancel);

        tvOrderNo.setText("订单号: " + order.getOrderNo());
        tvStatus.setText(order.getStatusText());
        tvPlateNumber.setText(order.getPlateNumber());
        tvSpaceAndDuration.setText("车位 " + order.getSpaceNo() + " | " + order.getDurationText());
        
        // 处理时间显示：如果结束时间为空，显示"持续计时中"
        String startTimeStr = formatTime(order.getStartTime());
        String endTimeStr = formatTime(order.getEndTime());
        if (endTimeStr.isEmpty()) {
            endTimeStr = "持续计时中";
        }
        tvTime.setText(startTimeStr + " ~ " + endTimeStr);
        
        tvAmount.setText(String.format("¥%.2f", order.getAmount()));

        if (order.getStatus() == 0) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            btnPay.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.VISIBLE);
            btnPay.setOnClickListener(v -> startAlipay(order));
            btnCancel.setOnClickListener(v -> cancelOrder(order.getId()));
        } else if (order.getStatus() == 1 || order.getStatus() == 2) {
            tvStatus.setBackgroundResource(R.drawable.bg_status_success);
            btnPay.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        } else {
            tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
            btnPay.setVisibility(View.GONE);
            btnCancel.setVisibility(View.GONE);
        }

        // 点击整个卡片跳转到详情页
        view.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, OrderDetailActivity.class);
            intent.putExtra("orderId", order.getId());
            startActivity(intent);
        });

        return view;
    }

    private void cancelOrder(int orderId) {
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
                                    Toast.makeText(MyOrderActivity.this, "订单状态不允许取消", Toast.LENGTH_SHORT).show();
                                });
                                return;
                            }
                            
                            // 检查是否在10分钟内
                            if (durationMinutes > 10) {
                                runOnUiThread(() -> {
                                    Toast.makeText(MyOrderActivity.this, "预约成功后超过10分钟，不可取消订单", Toast.LENGTH_SHORT).show();
                                });
                                return;
                            }
                            
                            // 通过校验，执行取消操作
                            performCancelOrder(orderId, token);
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(MyOrderActivity.this, "获取订单信息失败", Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyOrderActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyOrderActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void performCancelOrder(int orderId, String token) {
        String endpoint = "/parkingOrder/" + orderId + "/cancel";
        ApiUtil.post(endpoint, "{}", token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");

                    runOnUiThread(() -> {
                        if (code == 20000) {
                            Toast.makeText(MyOrderActivity.this, "订单取消成功", Toast.LENGTH_SHORT).show();
                            loadOrders();
                        } else {
                            Toast.makeText(MyOrderActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyOrderActivity.this, "取消订单失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyOrderActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void startAlipay(ParkingOrder order) {
        currentOrder = order;
        selectedCoupon = null;
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        // 先查询可用优惠券
        int userId = userManager.getUserId();
        String endpoint = "/coupon/user/" + userId + "/available";
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        availableCoupons.clear();
                        if (data != null && data.length() > 0) {
                            parseCoupons(data);
                            // 默认选择价值最高的优惠券
                            selectBestCoupon();
                        }
                        runOnUiThread(() -> showCouponSelectionDialog());
                    } else {
                        // 没有可用优惠券，直接支付
                        runOnUiThread(() -> performPayment(null));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyOrderActivity.this, "优惠券查询失败，直接支付", Toast.LENGTH_SHORT).show();
                        performPayment(null);
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyOrderActivity.this, "网络错误，直接支付", Toast.LENGTH_SHORT).show();
                    performPayment(null);
                });
            }
        });
    }

    private void parseCoupons(JSONArray data) {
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
                availableCoupons.add(coupon);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void selectBestCoupon() {
        if (availableCoupons.isEmpty()) {
            return;
        }
        // 选择价值最高的优惠券
        Coupon bestCoupon = availableCoupons.get(0);
        for (Coupon coupon : availableCoupons) {
            if (coupon.getValue() > bestCoupon.getValue()) {
                bestCoupon = coupon;
            }
        }
        selectedCoupon = bestCoupon;
    }

    private void showCouponSelectionDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("选择优惠券");

        String[] items = new String[availableCoupons.size() + 1];
        items[0] = "不使用优惠券";
        for (int i = 0; i < availableCoupons.size(); i++) {
            Coupon coupon = availableCoupons.get(i);
            String discountText = coupon.getType() == 0 ? 
                "满" + (int)coupon.getMinAmount() + "减" + (int)coupon.getValue() :
                (int)(coupon.getValue() * 10) + "折";
            items[i + 1] = coupon.getName() + " - " + discountText;
        }

        int selectedIndex = 0;
        if (selectedCoupon != null) {
            for (int i = 0; i < availableCoupons.size(); i++) {
                if (availableCoupons.get(i).getId() == selectedCoupon.getId()) {
                    selectedIndex = i + 1;
                    break;
                }
            }
        }

        builder.setSingleChoiceItems(items, selectedIndex, (dialog, which) -> {
            if (which == 0) {
                selectedCoupon = null;
            } else {
                selectedCoupon = availableCoupons.get(which - 1);
            }
        });

        builder.setPositiveButton("确定", (dialog, which) -> {
            performPayment(selectedCoupon);
        });

        builder.setNegativeButton("取消", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    private void performPayment(Coupon coupon) {
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/api/alipay/mobile/pay?orderId=" + currentOrder.getId() + "&parkingLotId=" + currentOrder.getParkingLotId();
        if (coupon != null) {
            endpoint += "&couponId=" + coupon.getId();
        }

        ApiUtil.post(endpoint, "{}", token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");

                    if (code == 20000) {
                        String orderInfo = jsonResponse.optString("data", "");
                        android.util.Log.d("MyOrderActivity", "orderInfo: " + orderInfo);
                        runOnUiThread(() -> {
                            AlipayUtil.pay(MyOrderActivity.this, orderInfo, new AlipayUtil.PayCallback() {
                                @Override
                                public void onPaySuccess(String resultStatus, String memo) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(MyOrderActivity.this, "支付成功", Toast.LENGTH_SHORT).show();
                                        loadOrders();
                                    });
                                }

                                @Override
                                public void onPayFailure(String errorCode, String errorMsg) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(MyOrderActivity.this, "支付失败: " + errorMsg, Toast.LENGTH_SHORT).show();
                                    });
                                }
                            });
                        });
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(MyOrderActivity.this, message, Toast.LENGTH_SHORT).show();
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Toast.makeText(MyOrderActivity.this, "支付发起失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(MyOrderActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showEmptyState() {
        llOrderList.removeAllViews();
        tvEmpty.setVisibility(View.VISIBLE);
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
}