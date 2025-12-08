package com.scanner.nlp;

import NLP.TextAnalyzerPOA;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class TextAnalyzerImpl extends TextAnalyzerPOA {

    @Override
    public String analyze(String text) {
        System.out.println("BRIDGE (Java): Received CORBA request for: " + text);
        return callPythonService(text);
    }

    private String callPythonService(String text) {
        try {
            URL url = new URL("http://localhost:5000/analyze");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setDoOutput(true);

            String jsonInputString = "{\"text\": \"" + text + "\"}";

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8.name())) {
                String responseBody = scanner.useDelimiter("\\A").next();
                // Simple JSON parsing (Hack for demo, assume structure {"result": "..."})
                // In prod use Gson
                return responseBody.contains("result")
                        ? responseBody.split("\"result\":")[1].replace("}", "").replace("\"", "").trim()
                        : responseBody;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "BRIDGE ERROR: Could not reach Python Service (" + e.getMessage() + ")";
        }
    }
}
