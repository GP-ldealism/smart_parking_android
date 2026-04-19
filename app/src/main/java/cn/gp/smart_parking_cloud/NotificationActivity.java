package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.gp.smart_parking_cloud.model.Notification;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class NotificationActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private LinearLayout llNotificationList;
    private TextView tvEmpty;

    private List<Notification> notificationList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        initViews();
        setupListeners();
        loadNotifications();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        llNotificationList = findViewById(R.id.ll_notification_list);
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

    private void loadNotifications() {
        UserManager userManager = UserManager.getInstance(this);
        if (!userManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            showEmpty();
            return;
        }

        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/notification/user/" + userId;
        ApiUtil.get(endpoint, token, new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "");

                    if (code == 20000) {
                        JSONArray data = jsonResponse.optJSONArray("data");
                        if (data != null) {
                            parseNotifications(data);
                            runOnUiThread(() -> {
                                if (isFinishing()) {
                                    return;
                                }
                                displayNotifications();
                            });
                        } else {
                            runOnUiThread(() -> {
                                if (isFinishing()) {
                                    return;
                                }
                                showEmpty();
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            if (isFinishing()) {
                                return;
                            }
                            Toast.makeText(NotificationActivity.this, message, Toast.LENGTH_SHORT).show();
                            showEmpty();
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        if (isFinishing()) {
                            return;
                        }
                        Toast.makeText(NotificationActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                        showEmpty();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    Toast.makeText(NotificationActivity.this, error, Toast.LENGTH_LONG).show();
                    showEmpty();
                });
            }
        });
    }

    private void parseNotifications(JSONArray data) {
        notificationList.clear();
        for (int i = 0; i < data.length(); i++) {
            try {
                JSONObject obj = data.getJSONObject(i);
                Notification notification = new Notification();
                notification.setId(obj.optInt("id", 0));
                notification.setUserId(obj.optInt("userId", 0));
                notification.setTitle(obj.optString("title", ""));
                notification.setContent(obj.optString("content", ""));
                notification.setType(obj.optInt("type", 0));
                notification.setIsRead(obj.optInt("isRead", 0));
                notification.setBizId(obj.optString("bizId", null));
                notificationList.add(notification);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void displayNotifications() {
        llNotificationList.removeAllViews();

        if (notificationList.isEmpty()) {
            showEmpty();
            return;
        }

        tvEmpty.setVisibility(View.GONE);

        for (Notification notification : notificationList) {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_notification, llNotificationList, false);

            ImageView ivIcon = itemView.findViewById(R.id.iv_icon);
            TextView tvItemTitle = itemView.findViewById(R.id.tv_title);
            TextView tvContent = itemView.findViewById(R.id.tv_content);
            TextView tvTime = itemView.findViewById(R.id.tv_time);
            View unreadIndicator = itemView.findViewById(R.id.unread_indicator);

            tvItemTitle.setText(notification.getTitle());
            tvContent.setText(notification.getContent());
            tvTime.setText(notification.getFormattedTime());

            int iconBackground = getNotificationIconBackground(notification.getType());
            ivIcon.setBackgroundColor(getResources().getColor(iconBackground));
            int iconSrc = getNotificationIcon(notification.getType());
            ivIcon.setImageResource(iconSrc);

            unreadIndicator.setVisibility(notification.getIsRead() == 0 ? View.VISIBLE : View.GONE);

            final int notificationId = notification.getId();
            final View finalUnreadIndicator = unreadIndicator;
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (notification.getIsRead() == 0) {
                        markAsRead(notificationId, finalUnreadIndicator);
                    }
                }
            });

            llNotificationList.addView(itemView);
        }
    }

    private void markAsRead(int notificationId, View unreadIndicator) {
        UserManager userManager = UserManager.getInstance(this);
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/notification/" + notificationId + "/read";
        ApiUtil.put(endpoint, token, "", new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    if (code == 20000) {
                        runOnUiThread(() -> {
                            unreadIndicator.setVisibility(View.GONE);
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onError(String error) {
            }
        });
    }

    private int getNotificationIconBackground(int type) {
        switch (type) {
            case 0:
                return R.color.primary;
            case 1:
                return R.color.success;
            case 2:
                return R.color.warning;
            default:
                return R.color.primary;
        }
    }

    private int getNotificationIcon(int type) {
        switch (type) {
            case 0:
                return android.R.drawable.ic_menu_info_details;
            case 1:
                return android.R.drawable.ic_menu_my_calendar;
            case 2:
                return android.R.drawable.ic_menu_send;
            default:
                return android.R.drawable.ic_menu_info_details;
        }
    }

    private void showEmpty() {
        llNotificationList.removeAllViews();
        tvEmpty.setVisibility(View.VISIBLE);
    }
}