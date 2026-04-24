package cn.gp.smart_parking_cloud.util;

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

public class ApiUtil {
    // 192.168.2.8 192.168.2.12
    private static final String BASE_URL = "http://192.168.2.9:9003/smart-parking";
    private static final MediaType JSON = MediaType.parse("application/json; charset=UTF-8");

    private static OkHttpClient client;

    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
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