package com.example.ecommerce.service;

import java.util.*;

public class ChatbotService {
    private final Map<String,String> kb = new LinkedHashMap<>();

    public ChatbotService() {
        kb.put("track order", "You can track your order in the Orders tab. Once shipped, a tracking number appears.");
        kb.put("return policy", "Returns are accepted within 30 days if items are unused and in original packaging.");
        kb.put("payment methods", "We currently accept major credit/debit cards. COD can be added easily.");
        kb.put("shipping time", "Standard shipping takes 3-5 business days. Express options can be added.");
        kb.put("contact", "Email support@local or use the Notifications panel to message admins.");
    }

    public String reply(String userMsg) {
        String q = userMsg.toLowerCase();
        for (var e : kb.entrySet()) {
            if (q.contains(e.getKey())) return e.getValue();
        }
        return "I'm not sure yet. Try keywords like: track order, return policy, shipping time.";
    }
}
