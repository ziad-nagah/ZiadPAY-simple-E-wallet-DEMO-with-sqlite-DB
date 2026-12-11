package com.ziad.pay.DAOs.risponse;

public class TransactionRisponseDAO {
    private int id;
    private double amount;
    private String type;
    private int sender;
    private int reciver;
    private String status;

    public TransactionRisponseDAO() {
    }

    public TransactionRisponseDAO(int id, double amount, String type, int sender, int reciver, String status) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.sender = sender;
        this.reciver = reciver;
        this.status = status;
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
}
