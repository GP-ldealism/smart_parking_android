package cn.gp.smart_parking_cloud.util;

import android.content.Context;
import android.content.Intent;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Response;

import cn.gp.smart_parking_cloud.LoginActivity;

public class ApiUtil {
    // 192.168.2.8 192.168.2.12
    private static final String BASE_URL = "http://192.168.2.9:9003/smart-parking";
    private static final MediaType JSON = MediaType.parse("application/json; charset=UTF-8");

    private static OkHttpClient client;
    private static Context applicationContext;

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    /**
     * 初始化ApiUtil，需要在Application中调用
     */
    public static void init(Context context) {
        applicationContext = context.getApplicationContext();
    }

    /**
     * 处理401错误，清除本地token并跳转登录
     */
    private static void handle401Error() {
        if (applicationContext != null) {
            // 清除本地用户信息和token
            UserManager.getInstance(applicationContext).logout();
            
            // 跳转到登录页面
            Intent intent = new Intent(applicationContext, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            applicationContext.startActivity(intent);
        }
    }

    /**
     * 获取当前用户角色
     */
    private static int getCurrentUserRole() {
        if (applicationContext != null) {
            return UserManager.getInstance(applicationContext).getRole();
        }
        return -1;
    }

    /**
     * 判断当前用户是否为管理员
     */
    private static boolean isAdmin() {
        return getCurrentUserRole() == 1; // 1=管理员，0=车主
    }
    private static OkHttpClient getClient() {
        if (client == null) {
            client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .writeTimeout(10, TimeUnit.SECONDS)
                    .build();
        }
        return client;
    }

    public static void post(String endpoint, String jsonBody, String token, ApiCallback callback) {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request.Builder requestBuilder = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body);

        // 修复：正确添加Bearer前缀
        if (token != null && !token.isEmpty()) {
            String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
            requestBuilder.addHeader("Authorization", authHeader);
        }

        Request request = requestBuilder.build();
        getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络不佳，稍后再试");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    callback.onSuccess(responseBody);
                } else {
                    // 检查是否是401错误（token过期）
                    if (response.code() == 401) {
                        handle401Error();
                    }
                    String errorBody = response.body() != null ? response.body().string() : "";
                    callback.onError("请求失败: " + response.code() + " - " + errorBody);
                }
            }
        });
    }

    public static void post(String endpoint, String jsonBody, ApiCallback callback) {
        post(endpoint, jsonBody, null, callback);
    }

    public static void put(String endpoint, String token, String jsonBody, ApiCallback callback) {
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request.Builder requestBuilder = new Request.Builder()
                .url(BASE_URL + endpoint)
                .put(body);

        // 修复：正确添加Bearer前缀
        if (token != null && !token.isEmpty()) {
            String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
            requestBuilder.addHeader("Authorization", authHeader);
        }

        Request request = requestBuilder.build();

        getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NotNull Call call, @NotNull IOException e) {
                callback.onError("网络错误: " + e.getMessage());
            }

            @Override
            public void onResponse(@NotNull Call call, @NotNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    callback.onSuccess(responseBody);
                } else {
                    // 检查是否是401错误（token过期）
                    if (response.code() == 401) {
                        handle401Error();
                    }
                    String errorBody = response.body() != null ? response.body().string() : "";
                    callback.onError("请求失败: " + response.code() + " - " + errorBody);
                }
            }
        });
    }

    public static void put(String endpoint, String jsonBody, ApiCallback callback) {
        put(endpoint, null, jsonBody, callback);
    }

    public static void get(String endpoint, String token, ApiCallback callback) {
        Request.Builder requestBuilder = new Request.Builder()
                .url(BASE_URL + endpoint)
                .get();

        // 修复：正确添加Bearer前缀
        if (token != null && !token.isEmpty()) {
            String authHeader = token.startsWith("Bearer ") ? token : "Bearer " + token;
            requestBuilder.addHeader("Authorization", authHeader);
        }

        Request request = requestBuilder.build();
        getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onError("网络不佳，稍后再试");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    callback.onSuccess(responseBody);
                } else {
                    // 检查是否是401错误（token过期）
                    if (response.code() == 401) {
                        handle401Error();
                    }
                    String errorBody = response.body() != null ? response.body().string() : "";
                    callback.onError("请求失败: " + response.code() + " - " + errorBody);
                }
            }
        });
    }

    public static void get(String endpoint, ApiCallback callback) {
        get(endpoint, null, callback);
    }
}