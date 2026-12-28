package com.technomarket.app;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Api {
    // 10.0.2.2 это адрес компьютера из эмулятора
    static final String BASE = "http://10.0.2.2:8000/api/";

    static String call(String method, String path, String body, String token) throws Exception {
        URL url = new URL(path.startsWith("http") ? path : BASE + path);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(5000);
        c.setReadTimeout(5000);
        if (token != null) c.setRequestProperty("Authorization", "Token " + token);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            try (OutputStream out = c.getOutputStream()) { out.write(body.getBytes("UTF-8")); }
        }
        int code = c.getResponseCode();
        InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream();
        String text = "";
        if (in != null) try (Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A")) { text = s.hasNext() ? s.next() : ""; }
        if (code >= 400) throw new IllegalStateException(text);
        return text;
    }
}
