package cn.gp.smart_parking_cloud.model;

public class Notification {
    private int id;
    private int userId;
    private String title;
    private String content;
    private int type;
    private int isRead;
    private String bizId;
    private int version;
    private int createBy;
    private String createTime;
    private Object updateBy;
    private String updateTime;
    private int isDeleted;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getIsRead() {
        return isRead;
    }

    public void setIsRead(int isRead) {
        this.isRead = isRead;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getFormattedTime() {
        if (createTime == null || createTime.isEmpty()) {
            return "";
        }
        try {
            String datePart = createTime.substring(0, 10);
            return datePart;
        } catch (Exception e) {
            return createTime;
        }
    }

    public String getTypeName() {
        switch (type) {
            case 0:
                return "系统通知";
            case 1:
                return "停车订单";
            case 2:
                return "预约提醒";
            default:
                return "通知";
        }
    }

}