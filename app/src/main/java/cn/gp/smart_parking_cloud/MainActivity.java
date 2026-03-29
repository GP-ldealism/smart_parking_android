package cn.gp.smart_parking_cloud;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import cn.gp.smart_parking_cloud.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查登录状态
        boolean isLoggedIn = getSharedPreferences("user", MODE_PRIVATE)
                .getBoolean("isLoggedIn", false);

        if (!isLoggedIn) {
            // 未登录，跳转到登录页面
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 隐藏默认的工具栏
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // 设置底部导航栏
        BottomNavigationView navView = findViewById(R.id.nav_view);

        // 设置默认选中首页
        navView.setSelectedItemId(R.id.navigation_home);

        // 底部导航栏点击事件
        navView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment = null;

                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    fragment = new HomeFragment();
                } else if (itemId == R.id.navigation_map) {
                    fragment = new MapFragment();
                } else if (itemId == R.id.navigation_find) {
                    fragment = new FindParkingFragment();
                } else if (itemId == R.id.navigation_profile) {
                    fragment = new ProfileFragment();
                }

                if (fragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_activity_main, fragment)
                            .commit();
                }

                return true;
            }
        });

        // 初始加载首页
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_fragment_activity_main, new HomeFragment())
                .commit();
    }

}