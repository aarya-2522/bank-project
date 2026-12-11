package com.bank.banktokensystem.model;

public class Counter {
    private int counterNumber;
    private Token currentToken;

    public Counter() {}

    public Counter(int counterNumber) {
        this.counterNumber = counterNumber;
    }

    public int getCounterNumber() { return counterNumber; }
    public void setCounterNumber(int counterNumber) { this.counterNumber = counterNumber; }

    public Token getCurrentToken() { return currentToken; }
    public void setCurrentToken(Token currentToken) { this.currentToken = currentToken; }
}
