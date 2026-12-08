package com.ziad.pay.model;

public class Notification {
    private int id;
    private String type;
    private int user;
    private String msg;
    private String title;
    private boolean seen;

    public Notification() {
    }

    public Notification(String type, int user, String msg,String title, boolean seen) {
        this.type = type;
        this.user = user;
        this.msg = msg;
        this.title = title;
        this.seen = seen;
    }

    public Notification(int id, String type, int user, String msg, boolean seen) {
        this.id = id;
        this.type = type;
        this.user = user;
        this.msg = msg;
        this.seen = seen;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    @Override
    public String toString() {
        return "Notification ID("+ id +"){" +

                 ", title='" + title + '\'' +
                ", type='" + type + '\'' +
                ", user=" + user +
                ", msg='" + msg + '\'' +
                ", seen=" + seen +
                '}';
    }
}