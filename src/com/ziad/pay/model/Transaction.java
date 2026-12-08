package com.ziad.pay.model;

public class Transaction {
    private int id;
    private double amount;
    private String type;
    private int sender;
    private int reciver;
    private String status;

    public Transaction() {
    }

    public Transaction(double amount, String type, int sender, int reciver) {
        this.amount = amount;
        this.type = type;
        this.sender = sender;
        this.reciver = reciver;
    }

    public Transaction(int id, double amount, String type, int sender, int reciver) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.sender = sender;
        this.reciver = reciver;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getSender() {
        return sender;
    }

    public void setSender(int sender) {
        this.sender = sender;
    }

    public int getReciver() {
        return reciver;
    }

    public void setReciver(int reciver) {
        this.reciver = reciver;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Transaction ID("+ id +"){" +
                ", amount=" + amount +
                ", type='" + type + '\'' +
                ", sender=" + sender +
                ", reciver=" + reciver +
                '}';
    }
}
