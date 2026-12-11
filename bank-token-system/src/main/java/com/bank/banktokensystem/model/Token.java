package com.bank.banktokensystem.model;

public class Token {
    private int tokenId;
    private String customerName;
    private String service;
    private TokenStatus status;
    private int counterNumber;

    public Token() {}

    public Token(int tokenId, String customerName, String service) {
        this.tokenId = tokenId;
        this.customerName = customerName;
        this.service = service;
        this.status = TokenStatus.WAITING;
        this.counterNumber = 0;
    }

    public int getTokenId() { return tokenId; }
    public void setTokenId(int tokenId) { this.tokenId = tokenId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public TokenStatus getStatus() { return status; }
    public void setStatus(TokenStatus status) { this.status = status; }

    public int getCounterNumber() { return counterNumber; }
    public void setCounterNumber(int counterNumber) { this.counterNumber = counterNumber; }
}
