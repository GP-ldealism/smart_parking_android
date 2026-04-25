package cn.gp.smart_parking_cloud.model;

public class Coupon {
    private int id;
    private String name;
    private int type; // 0: 满减券, 1: 折扣券
    private double value; // 优惠值
    private double minAmount; // 最低消费金额
    private String startTime;
    private String endTime;
    private int status; // 0: 未使用, 1: 已使用, 2: 已过期
    private String code; // 优惠码

    public Coupon() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public double getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(double minAmount) {
        this.minAmount = minAmount;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTypeText() {
        return type == 0 ? "满减券" : "折扣券";
    }

    public String getStatusText() {
        switch (status) {
            case 0:
                return "未使用";
            case 1:
                return "已使用";
            case 2:
                return "已过期";
            default:
                return "未知";
        }
    }

    public String getDiscountText() {
        if (type == 0) {
            return "满" + (int)minAmount + "减" + (int)value;
        } else {
            return (int)(value * 10) + "折";
        }
    }
}
