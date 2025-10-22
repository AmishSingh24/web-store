package com.example.ecommerce.service;

import com.example.ecommerce.dao.CartDAO;
import com.example.ecommerce.dao.ProductDAO;
import com.example.ecommerce.model.Product;

public class CartService {
    private final CartDAO cartDAO = new CartDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public void addToCart(int userId, int productId, int qty) throws Exception {
        Product p = productDAO.getById(productId);
        if (p == null || !p.active) throw new IllegalArgumentException("Product not available");
        if (qty <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        if (p.stockQty < qty) throw new IllegalArgumentException("Insufficient stock");
        cartDAO.addOrIncrement(userId, productId, p.priceCents, qty);
    }
}
