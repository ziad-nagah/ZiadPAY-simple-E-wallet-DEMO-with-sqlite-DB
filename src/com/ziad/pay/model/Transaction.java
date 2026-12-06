package com.ziad.pay.model;

public class Transaction {
    private int id;
    private double amount;
    private String type;
    private int from;
    private int to;
    private String status;

    public Transaction() {
    }

    public Transaction(double amount, String type, int from, int to) {
        this.amount = amount;
        this.type = type;
        this.from = from;
        this.to = to;
    }

    public Transaction(int id, double amount, String type, int from, int to) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.from = from;
        this.to = to;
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

    public int getFrom() {
        return from;
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public int getTo() {
        return to;
    }

    public void setTo(int to) {
        this.to = to;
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
                ", from=" + from +
                ", to=" + to +
                '}';
    }
}
