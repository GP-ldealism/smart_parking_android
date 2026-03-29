package cn.gp.smart_parking_cloud.model;

import java.util.ArrayList;
import java.util.List;

public class DataProvider {

    public static List<ParkingLot> getNearbyParkingLots() {
        List<ParkingLot> parkingLots = new ArrayList<>();

        List<String> features1 = new ArrayList<>();
        features1.add("24小时");
        features1.add("充电桩");
        features1.add("有遮挡");

        List<String> features2 = new ArrayList<>();
        features2.add("24小时");
        features2.add("有遮挡");
        features2.add("电梯直达");

        List<String> features3 = new ArrayList<>();
        features3.add("24小时");
        features3.add("价格优惠");

        List<String> features4 = new ArrayList<>();
        features4.add("充电桩");
        features4.add("有遮挡");
        features4.add("24小时");

        List<String> features5 = new ArrayList<>();
        features5.add("地铁直达");
        features5.add("24小时");

        List<String> features6 = new ArrayList<>();
        features6.add("室内");
        features6.add("充电桩");

        List<String> features7 = new ArrayList<>();
        features7.add("24小时");
        features7.add("室外");

        List<String> features8 = new ArrayList<>();
        features8.add("室内");
        features8.add("电梯直达");

        parkingLots.add(new ParkingLot(
                1,
                "江夏永汇停车场",
                "0.3km",
                45,
                120,
                "4元/小时",
                4.5,
                "武汉市江夏区文化大道108号",
                features1,
                30.459,
                114.408
        ));

        parkingLots.add(new ParkingLot(
                2,
                "联投广场停车场",
                "0.5km",
                23,
                80,
                "5元/小时",
                4.8,
                "武汉市江夏区文化大道88号联投广场",
                features2,
                30.463,
                114.412
        ));

        parkingLots.add(new ParkingLot(
                3,
                "江夏中央公园停车场",
                "0.8km",
                67,
                200,
                "3元/小时",
                4.2,
                "武汉市江夏区文化大道与熊廷弼路交叉口",
                features3,
                30.465,
                114.405
        ));

        parkingLots.add(new ParkingLot(
                4,
                "九全嘉国际广场停车场",
                "1.0km",
                12,
                150,
                "5元/小时",
                4.6,
                "武汉市江夏区纸坊大街与古驿道交叉口",
                features4,
                30.458,
                114.415
        ));

        parkingLots.add(new ParkingLot(
                5,
                "新世纪广场停车场",
                "1.2km",
                89,
                180,
                "4元/小时",
                4.4,
                "武汉市江夏区纸坊大街102号",
                features5,
                30.456,
                114.402
        ));

        parkingLots.add(new ParkingLot(
                6,
                "江夏市民之家停车场",
                "0.6km",
                56,
                100,
                "免费",
                4.7,
                "武汉市江夏区齐心路59号",
                features6,
                30.462,
                114.410
        ));

        parkingLots.add(new ParkingLot(
                7,
                "江夏中百仓储停车场",
                "0.4km",
                34,
                60,
                "3元/小时",
                4.3,
                "武汉市江夏区纸坊大街168号中百仓储",
                features7,
                30.460,
                114.407
        ));

        parkingLots.add(new ParkingLot(
                8,
                "江夏体育馆停车场",
                "1.5km",
                78,
                200,
                "2元/小时",
                4.5,
                "武汉市江夏区文化路28号江夏体育馆",
                features8,
                30.467,
                114.413
        ));

        return parkingLots;
    }

    public static List<ParkingLot> getParkingLotsForMap() {
        return getNearbyParkingLots();
    }

    public static List<ParkingLot> getParkingLotsForFind() {
        return getNearbyParkingLots();
    }
}