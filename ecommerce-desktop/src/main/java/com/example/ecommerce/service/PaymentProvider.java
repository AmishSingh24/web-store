package com.example.ecommerce.service;

public interface PaymentProvider {
    class Result {
        public boolean success;
        public String txnId;
        public String error;
    }
    Result charge(int amountCents, String currency, String cardNumber, String cardHolder, String exp, String cvv);
}
