package cn.gp.smart_parking_cloud.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;

public class LocationHelper {

    private static final String TAG = "LocationHelper";
    public static final int REQUEST_CODE_LOCATION = 1001;

    private Context context;
    private AMapLocationClient locationClient;

    public interface LocationCallback {
        void onLocationSuccess(double latitude, double longitude);
        void onLocationFail(String error);
    }

    public LocationHelper(Context context) {
        this.context = context;
    }

    public boolean hasLocationPermission() {
        boolean fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        return fineLocation || coarseLocation;
    }

    public void startLocation(LocationCallback callback) {
        if (!hasLocationPermission()) {
            if (callback != null) {
                callback.onLocationFail("缺少定位权限");
            }
            return;
        }

        if (locationClient != null) {
            locationClient.stopLocation();
            locationClient.onDestroy();
        }

        try {
            AMapLocationClient.updatePrivacyShow(context, true, true);
            AMapLocationClient.updatePrivacyAgree(context, true);

            locationClient = new AMapLocationClient(context);
            locationClient.setLocationListener(new AMapLocationListener() {
                @Override
                public void onLocationChanged(AMapLocation aMapLocation) {
                    if (aMapLocation != null) {
                        int errorCode = aMapLocation.getErrorCode();
                        String errorInfo = aMapLocation.getErrorInfo();

                        Log.d(TAG, "定位结果: errorCode=" + errorCode + ", errorInfo=" + errorInfo);

                        if (errorCode == 0) {
                            double latitude = aMapLocation.getLatitude();
                            double longitude = aMapLocation.getLongitude();
                            Log.d(TAG, "定位成功: latitude=" + latitude + ", longitude=" + longitude);
                            if (callback != null) {
                                callback.onLocationSuccess(latitude, longitude);
                            }
                        } else {
                            Log.e(TAG, "定位失败: errorCode=" + errorCode + ", errorInfo=" + errorInfo);
                            if (callback != null) {
                                callback.onLocationFail("定位失败(" + errorCode + "): " + errorInfo);
                            }
                        }
                    } else {
                        if (callback != null) {
                            callback.onLocationFail("定位结果为空");
                        }
                    }
                }
            });

            AMapLocationClientOption option = new AMapLocationClientOption();
            option.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
            option.setOnceLocation(true);
            option.setOnceLocationLatest(true);
//            option.setHttpTimeout(30000);
            option.setLocationCacheEnable(false);

            locationClient.setLocationOption(option);
            locationClient.startLocation();

            Log.d(TAG, "开始定位...");
        } catch (Exception e) {
            Log.e(TAG, "定位异常: " + e.getMessage(), e);
            if (callback != null) {
                callback.onLocationFail("定位初始化异常: " + e.getMessage());
            }
        }
    }

    public void stopLocation() {
        if (locationClient != null) {
            locationClient.stopLocation();
            locationClient.onDestroy();
            locationClient = null;
        }
    }

    public static String getErrorDescription(int errorCode) {
        switch (errorCode) {
            case 1:
                return "权限检查失败";
            case 2:
                return "网络异常";
            case 3:
                return "GPS异常";
            case 4:
                return "位置服务关闭";
            case 5:
                return "蓝牙定位失败";
            case 6:
                return "用户拒绝定位";
            case 7:
                return "服务器异常";
            case 8:
                return "解析XML失败";
            case 9:
                return "key错误";
            case 10:
                return "缺少定位权限";
            case 11:
                return "签名或包名错误";
            case 12:
                return "应用不存在或签名不匹配";
            case 13:
                return "key被禁用";
            case 14:
                return "key类型不匹配";
            case 15:
                return "key不存在";
            case 16:
                return "未开启GPS或没有位置权限";
            default:
                return "未知错误(" + errorCode + ")";
        }
    }
}