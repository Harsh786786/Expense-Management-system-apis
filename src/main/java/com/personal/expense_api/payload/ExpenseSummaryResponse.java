package com.personal.expense_api.payload;

public class ExpenseSummaryResponse {
    private double totalAmount;
    private int month;
    private int year;

    public ExpenseSummaryResponse(double totalAmount, int month, int year) {
        this.totalAmount = totalAmount;
        this.month = month;
        this.year = year;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }
}
