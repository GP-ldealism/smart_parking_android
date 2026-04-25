package cn.gp.smart_parking_cloud;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import cn.gp.smart_parking_cloud.databinding.ActivityMainBinding;
import cn.gp.smart_parking_cloud.util.LocationHelper;
import cn.gp.smart_parking_cloud.util.UserManager;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";

    private ActivityMainBinding binding;
    private LocationHelper locationHelper;
    private double currentLatitude = 0;
    private double currentLongitude = 0;
    private boolean isLocating = false;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocation = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarseLocation = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);

                if (fineLocation != null && fineLocation) {
                    startLocation();
                } else if (coarseLocation != null && coarseLocation) {
                    startLocation();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "onCreate: MainActivity starting");
        super.onCreate(savedInstanceState);

        if (!UserManager.getInstance(this).isLoggedIn()) {
            Log.d(TAG, "User not logged in, redirecting to LoginActivity");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 初始化定位服务
        locationHelper = new LocationHelper(this);
        checkAndRequestLocationPermission();
        Log.d(TAG, "Location service initialized");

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
                String fragmentName = "";

                int itemId = item.getItemId();
                if (itemId == R.id.navigation_home) {
                    fragment = new HomeFragment();
                    fragmentName = "HomeFragment";
                } else if (itemId == R.id.navigation_map) {
                    fragment = new MapFragment();
                    fragmentName = "MapFragment";
                } else if (itemId == R.id.navigation_find) {
                    fragment = new FindParkingFragment();
                    fragmentName = "FindParkingFragment";
                } else if (itemId == R.id.navigation_profile) {
                    fragment = new ProfileFragment();
                    fragmentName = "ProfileFragment";
                }

                if (fragment != null) {
                    Log.d(TAG, "Navigating to: " + fragmentName);
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.nav_host_fragment_activity_main, fragment)
                            .commit();
                }

                return true;
            }
        });

        // 初始加载首页
        Log.d(TAG, "Loading initial HomeFragment");
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_fragment_activity_main, new HomeFragment())
                .commit();
    }

    private boolean hasLocationPermission() {
        boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        Log.d(TAG, "hasLocationPermission: " + hasPermission);
        return hasPermission;
    }

    private void checkAndRequestLocationPermission() {
        Log.d(TAG, "checkAndRequestLocationPermission: Checking location permission");
        if (hasLocationPermission()) {
            Log.d(TAG, "Permission granted, starting location");
            startLocation();
        } else {
            Log.d(TAG, "Permission not granted, requesting permission");
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void startLocation() {
        if (!hasLocationPermission()) {
            Log.d(TAG, "startLocation: No permission, aborting");
            return;
        }

        Log.d(TAG, "startLocation: Starting location service");
        isLocating = true;
        locationHelper.startLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationSuccess(double latitude, double longitude) {
                isLocating = false;
                currentLatitude = latitude;
                currentLongitude = longitude;
                Log.d(TAG, "Location success: " + latitude + ", " + longitude);
            }

            @Override
            public void onLocationFail(String error) {
                isLocating = false;
                Log.e(TAG, "Location failed: " + error);
            }
        });
    }

    public double getCurrentLatitude() {
        return currentLatitude;
    }

    public double getCurrentLongitude() {
        return currentLongitude;
    }

    public boolean hasLocation() {
        return currentLatitude != 0 && currentLongitude != 0;
    }

    public void updateLocation(double latitude, double longitude) {
        this.currentLatitude = latitude;
        this.currentLongitude = longitude;
    }

    public void refreshLocation() {
        Log.d(TAG, "refreshLocation: Requesting location refresh");
        if (!hasLocationPermission()) {
            Log.d(TAG, "refreshLocation: No permission, aborting");
            return;
        }
        startLocation();
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy: MainActivity destroying");
        super.onDestroy();
        if (locationHelper != null) {
            locationHelper.stopLocation();
            Log.d(TAG, "Location service stopped");
        }
    }

}