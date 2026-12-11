package com.ziad.pay.DAOs.request;

public class NotificationRequestDAO {
    private String type;
    private int user;
    private String msg;
    private String title;
    private boolean seen;

    public NotificationRequestDAO() {
    }

    public NotificationRequestDAO(String type, int user, String msg, String title, boolean seen) {
        this.type = type;
        this.user = user;
        this.msg = msg;
        this.title = title;
        this.seen = seen;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getUser() {
        return user;
    }

    public void setUser(int user) {
        this.user = user;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }

}
