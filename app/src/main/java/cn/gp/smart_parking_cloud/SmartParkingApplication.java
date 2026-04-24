package cn.gp.smart_parking_cloud;

import android.app.Application;
import cn.gp.smart_parking_cloud.util.ApiUtil;

/**
 * 智慧停车云平台Application类
 * 用于初始化全局配置
 */
public class SmartParkingApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 初始化ApiUtil
//        ApiUtil.init(this);
    }
}
