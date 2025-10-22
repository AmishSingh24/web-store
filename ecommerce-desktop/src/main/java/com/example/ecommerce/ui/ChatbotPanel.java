package com.example.ecommerce.ui;

import com.example.ecommerce.service.ChatbotService;

import javax.swing.*;
import java.awt.*;

public class ChatbotPanel extends JPanel {
    private final JTextArea transcript = new JTextArea();
    private final JTextField input = new JTextField();
    private final ChatbotService bot = new ChatbotService();

    public ChatbotPanel() {
        setLayout(new BorderLayout());
        transcript.setEditable(false);
        add(new JScrollPane(transcript), BorderLayout.CENTER);
        add(input, BorderLayout.SOUTH);
        input.addActionListener(e -> send());
    }

    private void send() {
        String text = input.getText().trim();
        if (text.isBlank()) return;
        transcript.append("You: " + text + "\n");
        String reply = bot.reply(text);
        transcript.append("Bot: " + reply + "\n\n");
        input.setText("");
    }
}
