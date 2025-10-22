package com.example.ecommerce.service;

import java.util.Random;

public class MockPaymentProvider implements PaymentProvider {
    private boolean luhnValid(String card) {
        int sum = 0; boolean alt = false;
        for (int i = card.length()-1; i >= 0; i--) {
            char c = card.charAt(i);
            if (!Character.isDigit(c)) continue;
            int n = c - '0';
            if (alt) { n *= 2; if (n > 9) n -= 9; }
            sum += n; alt = !alt;
        }
        return sum % 10 == 0;
    }

    public Result charge(int amountCents, String currency, String cardNumber, String cardHolder, String exp, String cvv) {
        Result r = new Result();
        if (!luhnValid(cardNumber)) {
            r.success = false; r.error = "Card declined"; return r;
        }
        r.success = new Random().nextInt(100) > 2; // simulate 98% success
        r.txnId = "MOCK-" + System.currentTimeMillis();
        if (!r.success) r.error = "Gateway timeout";
        return r;
    }
}
