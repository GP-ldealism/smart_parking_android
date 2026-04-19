package cn.gp.smart_parking_cloud.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

import cn.gp.smart_parking_cloud.model.User;

public class UserManager {
    private static final String PREF_NAME = "user";
    private static final String KEY_USER = "user_data";

    private final SharedPreferences prefs;
    private final Gson gson;
    private static UserManager instance;

    private UserManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public static synchronized UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context);
        }
        return instance;
    }

    public void saveUser(User user) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply();
    }

    public User getUser() {
        String userJson = prefs.getString(KEY_USER, null);
        if (userJson == null) {
            return null;
        }
        return gson.fromJson(userJson, User.class);
    }

    public boolean isLoggedIn() {
        User user = getUser();
        return user != null && user.getToken() != null && !user.getToken().isEmpty();
    }

    public int getUserId() {
        User user = getUser();
        return user != null ? user.getId() : -1;
    }

    public String getUsername() {
        User user = getUser();
        return user != null && user.getUsername() != null ? user.getUsername() : "";
    }

    public String getNickname() {
        User user = getUser();
        return user != null && user.getNickname() != null ? user.getNickname() : "";
    }

    public String getPhone() {
        User user = getUser();
        return user != null && user.getPhone() != null ? user.getPhone() : "";
    }

    public int getRole() {
        User user = getUser();
        return user != null ? user.getRole() : -1;
    }

    public String getToken() {
        User user = getUser();
        return user != null && user.getToken() != null ? user.getToken() : "";
    }

    public String getAuthorizationHeader() {
        String token = getToken();
        return token.isEmpty() ? null : token;
    }

    public void logout() {
        prefs.edit().remove(KEY_USER).apply();
    }
}