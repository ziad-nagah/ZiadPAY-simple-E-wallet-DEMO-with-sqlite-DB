package com.ziad.pay.model;

public class User {
    private int id;
    private String name;
    private String phone;
    private String passwd;

    public User() {
    }

    public User(String name, String phone, String passwd) {
        this.name = name;
        this.phone = phone;
        this.passwd = passwd;
    }

    public User(int id, String name, String phone, String passwd) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.passwd = passwd;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    @Override
    public String toString() {
        return "User ID("+ id +"){"+
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", passwd='" + passwd + '\'' +
                '}';
    }
}