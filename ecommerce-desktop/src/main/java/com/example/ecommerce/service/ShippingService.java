package com.example.ecommerce.service;

import com.example.ecommerce.util.Config;

public class ShippingService {
    public int flatRateCents() {
        return Config.getInt("shipping.flat_rate_cents", 799);
    }
}
