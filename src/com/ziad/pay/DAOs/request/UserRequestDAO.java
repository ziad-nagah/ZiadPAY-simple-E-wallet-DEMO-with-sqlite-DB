package com.ziad.pay.DAOs.request;

public class UserRequestDAO {
    private String name;
    private String phone;
    private String passwd;

    public UserRequestDAO() {
    }

    public UserRequestDAO(String name, String phone, String passwd) {
        this.name = name;
        this.phone = phone;
        this.passwd = passwd;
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
}
