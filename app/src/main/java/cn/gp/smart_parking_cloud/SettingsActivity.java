package cn.gp.smart_parking_cloud;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;
import cn.gp.smart_parking_cloud.widget.ItemSettingsView;

public class SettingsActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvTitle;
    private ItemSettingsView itemModifyPassword;
    private ItemSettingsView itemBindPhone;
    private ItemSettingsView itemNotification;
    private ItemSettingsView itemAboutUs;
    private ItemSettingsView itemPrivacy;
    private ItemSettingsView itemVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initViews();
        setupListeners();
        loadUserData();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        tvTitle = findViewById(R.id.tv_title);
        itemModifyPassword = findViewById(R.id.item_modify_password);
        itemBindPhone = findViewById(R.id.item_bind_phone);
        itemNotification = findViewById(R.id.item_notification);
        itemAboutUs = findViewById(R.id.item_about_us);
        itemPrivacy = findViewById(R.id.item_privacy);
        itemVersion = findViewById(R.id.item_version);

        itemModifyPassword.setTitle("修改密码");
        itemModifyPassword.setType(ItemSettingsView.TYPE_ARROW);

        itemBindPhone.setTitle("绑定手机");
        itemBindPhone.setType(ItemSettingsView.TYPE_VALUE);

        itemNotification.setTitle("消息通知");
        itemNotification.setType(ItemSettingsView.TYPE_ARROW);

        itemAboutUs.setTitle("关于我们");
        itemAboutUs.setType(ItemSettingsView.TYPE_ARROW);

        itemPrivacy.setTitle("隐私政策");
        itemPrivacy.setType(ItemSettingsView.TYPE_ARROW);

        itemVersion.setTitle("当前版本");
        itemVersion.setType(ItemSettingsView.TYPE_VALUE);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        itemModifyPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showModifyPasswordDialog();
            }
        });

        itemBindPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });

        itemNotification.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });

        itemAboutUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });

        itemPrivacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });
    }

    private void showModifyPasswordDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_modify_password, null);

        TextInputLayout tilNewPassword = dialogView.findViewById(R.id.til_new_password);
        TextInputLayout tilConfirmPassword = dialogView.findViewById(R.id.til_confirm_password);
        TextInputEditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextInputEditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btn_confirm);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPassword = etNewPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();

                if (newPassword.isEmpty()) {
                    tilNewPassword.setError("请输入新密码");
                    return;
                }

                if (newPassword.length() < 6) {
                    tilNewPassword.setError("新密码不能少于6位");
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    tilConfirmPassword.setError("两次输入的密码不一致");
                    return;
                }

                modifyPassword(newPassword, dialog);
            }
        });

        dialog.show();
    }

    private void modifyPassword(String newPassword, AlertDialog dialog) {
        UserManager userManager = UserManager.getInstance(this);
        int userId = userManager.getUserId();
        String token = userManager.getAuthorizationHeader();

        String endpoint = "/user/update/" + userId;
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("password", newPassword);
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiUtil.put(endpoint, token, jsonBody.toString(), new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    int code = jsonResponse.optInt("code", -1);
                    String message = jsonResponse.optString("message", "修改失败");
                    runOnUiThread(() -> {
                        Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_LONG).show();
                        if (code == 20000) {
                            Log.d("SettingsActivity", "修改密码成功");
                            dialog.dismiss();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        Log.d("SettingsActivity", "修改密码失败" + e.getMessage());
                        Toast.makeText(SettingsActivity.this, "修改失败", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(SettingsActivity.this, "网络错误", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadUserData() {
        UserManager userManager = UserManager.getInstance(this);
        String phone = userManager.getPhone();
        String username = userManager.getUsername();

        String displayPhone = (phone != null && !phone.isEmpty()) ? phone : username;
        if (displayPhone != null && displayPhone.length() > 7) {
            displayPhone = displayPhone.substring(0, 3) + "****" + displayPhone.substring(7);
        }

        itemBindPhone.setValue(displayPhone != null ? displayPhone : "");
        itemNotification.showRedDot(true);
        itemVersion.setValue("V1.0.0");
    }
}