package cn.gp.smart_parking_cloud;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import cn.gp.smart_parking_cloud.model.User;
import cn.gp.smart_parking_cloud.util.ApiUtil;
import cn.gp.smart_parking_cloud.util.UserManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etPhone;
    private EditText etPassword;
    private MaterialButton btnLogin;
    private TextView tvForgotPassword;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupListeners();
    }

    private void initViews() {
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvRegister = findViewById(R.id.tv_register);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "忘记密码功能暂未实现", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void performLogin() {
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (phone.isEmpty()) {
            Toast.makeText(this, "请输入手机号", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.length() != 11) {
            Toast.makeText(this, "请输入正确的手机号", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("登录中...");

        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("username", phone);
            requestBody.put("password", password);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        ApiUtil.post("/user/login", requestBody.toString(), new ApiUtil.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }

                    btnLogin.setEnabled(true);
                    btnLogin.setText("登录");

                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        int code = jsonResponse.optInt("code", -1);
                        String message = jsonResponse.optString("message", "未知错误");

                        if (code == 20000) {
                            JSONObject data = jsonResponse.optJSONObject("data");
                            if (data != null) {
                                User user = new User();
                                user.setId(data.optInt("id", -1));
                                user.setUsername(data.optString("username", ""));
                                user.setNickname(data.optString("nickname", ""));
                                user.setPhone(data.optString("phone", ""));
                                user.setRole(data.optInt("role", -1));
                                user.setToken(data.optString("token", ""));

                                UserManager.getInstance(LoginActivity.this).saveUser(user);

                                Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this, "登录失败: 数据格式错误", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "解析响应失败", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    if (isFinishing()) {
                        return;
                    }

                    btnLogin.setEnabled(true);
                    btnLogin.setText("登录");
                    Toast.makeText(LoginActivity.this, error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}