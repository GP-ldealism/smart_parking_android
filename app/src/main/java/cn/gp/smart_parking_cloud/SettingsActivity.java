package cn.gp.smart_parking_cloud;

import android.content.SharedPreferences;
import android.os.Bundle;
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

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sharedPreferences = getSharedPreferences("user", MODE_PRIVATE);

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

        TextInputLayout tilOldPassword = dialogView.findViewById(R.id.et_old_password);
        TextInputLayout tilNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextInputLayout tilConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);
        TextInputEditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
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
                String oldPassword = etOldPassword.getText().toString().trim();
                String newPassword = etNewPassword.getText().toString().trim();
                String confirmPassword = etConfirmPassword.getText().toString().trim();

                if (oldPassword.isEmpty()) {
                    tilOldPassword.setError("请输入当前密码");
                    return;
                }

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

                String savedPassword = sharedPreferences.getString("password", "123456");

                if (!oldPassword.equals(savedPassword)) {
                    tilOldPassword.setError("当前密码错误");
                    return;
                }

                sharedPreferences.edit().putString("password", newPassword).apply();

                Toast.makeText(SettingsActivity.this, "密码修改成功", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void loadUserData() {
        String userPhone = sharedPreferences.getString("userPhone", "138****8888");

        itemBindPhone.setValue(userPhone);
        itemNotification.showRedDot(true);
        itemVersion.setValue("V1.0.0");
    }
}