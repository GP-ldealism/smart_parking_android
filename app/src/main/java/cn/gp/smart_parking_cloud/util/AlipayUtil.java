package cn.gp.smart_parking_cloud.util;

import android.app.Activity;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.widget.Toast;

import com.alipay.sdk.app.PayTask;

import java.util.Map;

public class AlipayUtil {

    public static final int SDK_PAY_FLAG = 1001;

    public interface PayCallback {
        void onPaySuccess(String resultStatus, String memo);
        void onPayFailure(String errorCode, String errorMsg);
    }

    private static Handler mHandler = null;

    public static void pay(Activity activity, String orderInfo, PayCallback callback) {
        if (TextUtils.isEmpty(orderInfo)) {
            Toast.makeText(activity, "支付参数错误", Toast.LENGTH_SHORT).show();
            return;
        }

        mHandler = new Handler(activity.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                if (msg.what == SDK_PAY_FLAG) {
                    PayResult payResult = new PayResult((Map<String, String>) msg.obj);
                    String resultStatus = payResult.getResultStatus();
                    String memo = payResult.getMemo();

                    if ("9000".equals(resultStatus)) {
                        if (callback != null) {
                            callback.onPaySuccess(resultStatus, memo);
                        }
                    } else {
                        if (callback != null) {
                            callback.onPayFailure(resultStatus, memo);
                        }
                    }
                }
            }
        };

        Runnable payRunnable = () -> {
            PayTask alipay = new PayTask(activity);
            Map<String, String> result = alipay.payV2(orderInfo, true);
            Message msg = new Message();
            msg.what = SDK_PAY_FLAG;
            msg.obj = result;
            mHandler.sendMessage(msg);
        };

        Thread payThread = new Thread(payRunnable);
        payThread.start();
    }

    public static class PayResult {
        private String resultStatus;
        private String result;
        private String memo;

        public PayResult(Map<String, String> rawResult) {
            if (rawResult == null) return;

            for (String key : rawResult.keySet()) {
                if (TextUtils.equals(key, "resultStatus")) {
                    resultStatus = rawResult.get(key);
                } else if (TextUtils.equals(key, "result")) {
                    result = rawResult.get(key);
                } else if (TextUtils.equals(key, "memo")) {
                    memo = rawResult.get(key);
                }
            }
        }

        public String getResultStatus() {
            return resultStatus;
        }

        public String getResult() {
            return result;
        }

        public String getMemo() {
            return memo;
        }
    }
}