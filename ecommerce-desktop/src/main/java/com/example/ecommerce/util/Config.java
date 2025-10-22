package com.example.ecommerce.util;

import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Properties props = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/app.properties")) {
            if (in != null) props.load(in);
        } catch (Exception ignored) {}
    }

    public static String get(String key, String def) {
        return props.getProperty(key, def);
    }

    public static int getInt(String key, int def) {
        try { return Integer.parseInt(props.getProperty(key, String.valueOf(def))); }
        catch (Exception e) { return def; }
    }
}
