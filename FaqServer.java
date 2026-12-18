package com.mycompany.tradingsim;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.LinkedHashMap;
import java.util.Map;

public class FaqServer {

    private static final int PORT = 5050;
    private static volatile boolean running = false;

    private static final Map<String, String> FAQ_ANSWERS = new LinkedHashMap<>();

    static {
        FAQ_ANSWERS.put(
            "How do I place a BUY or SELL trade?",
            "Select an asset from the dropdown, enter your volume (lots), and click Buy or Sell on the right order panel."
        );
        FAQ_ANSWERS.put(
            "What is the starting demo balance?",
            "Guest users start with a $100,000.00 virtual balance, and registered users also receive $100,000.00."
        );
        FAQ_ANSWERS.put(
            "Where can I view executed trades?",
            "Check the bottom Ledger Feed or open the Chain Ledger window to view SHA-256 hashed trade blocks."
        );
        FAQ_ANSWERS.put(
            "Why are crypto prices updating live?",
            "The terminal periodically fetches live ticker prices from the Binance API and updates market prices."
        );
        FAQ_ANSWERS.put(
            "How do I switch between BTC/USD, ETH/USD, and EUR/USD?",
            "Use the top asset tabs or the asset selector dropdown inside the order panel."
        );
        FAQ_ANSWERS.put(
            "What happens if I try to sell more than I hold?",
            "AccountManager rejects the order due to insufficient asset quantity and keeps your holdings unchanged."
        );
        FAQ_ANSWERS.put(
            "How is my user wallet anonymized on the ledger?",
            "Usernames are hashed with SHA-256 and prefixed with 'Xcb' so your identity stays masked in ledger entries."
        );
        FAQ_ANSWERS.put(
            "How can I contact support?",
            "Click 'Contact Us' or 'Support' in the toolbar to submit a message stored in the support_messages table."
        );
    }

    public static synchronized void startInBackground() {
        if (running) return;
        running = true;

        Thread serverThread = new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                System.out.println("FAQ Answer Server listening on port " + PORT);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    handleClient(clientSocket);
                }
            } catch (IOException e) {
                running = false;
                System.err.println("FAQ Server error: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    private static void handleClient(Socket socket) {
        try (
            Socket s = socket;
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            PrintWriter out = new PrintWriter(s.getOutputStream(), true)
        ) {
            String request = in.readLine();
            if (request == null) return;

            if (request.startsWith("ASK:")) {
                String question = request.substring("ASK:".length()).trim();
                String answer = findAnswer(question);
                out.println(answer);
            } else {
                out.println("Unknown command.");
            }
        } catch (Exception e) {
            System.err.println("Client handler error: " + e.getMessage());
        }
    }

    private static String findAnswer(String question) {
        // 1. Exact match
        if (FAQ_ANSWERS.containsKey(question)) {
            return FAQ_ANSWERS.get(question);
        }

        // 2. Case-insensitive match
        for (Map.Entry<String, String> entry : FAQ_ANSWERS.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(question)) {
                return entry.getValue();
            }
        }

        // 3. Simple keyword matching for manually typed questions
        String lower = question.toLowerCase();
        if (lower.contains("buy") || lower.contains("sell") || lower.contains("trade") || lower.contains("order")) {
            return FAQ_ANSWERS.get("How do I place a BUY or SELL trade?");
        }
        if (lower.contains("balance") || lower.contains("demo") || lower.contains("100000") || lower.contains("100,000")) {
            return FAQ_ANSWERS.get("What is the starting demo balance?");
        }
        if (lower.contains("ledger") || lower.contains("history") || lower.contains("chain") || lower.contains("hash")) {
            return FAQ_ANSWERS.get("Where can I view executed trades?");
        }
        if (lower.contains("binance") || lower.contains("price") || lower.contains("live")) {
            return FAQ_ANSWERS.get("Why are crypto prices updating live?");
        }
        if (lower.contains("btc") || lower.contains("eth") || lower.contains("eur") || lower.contains("switch") || lower.contains("asset")) {
            return FAQ_ANSWERS.get("How do I switch between BTC/USD, ETH/USD, and EUR/USD?");
        }
        if (lower.contains("insufficient") || lower.contains("more than") || lower.contains("exceed")) {
            return FAQ_ANSWERS.get("What happens if I try to sell more than I hold?");
        }
        if (lower.contains("wallet") || lower.contains("xcb") || lower.contains("anonym") || lower.contains("sha")) {
            return FAQ_ANSWERS.get("How is my user wallet anonymized on the ledger?");
        }
        if (lower.contains("support") || lower.contains("contact") || lower.contains("help")) {
            return FAQ_ANSWERS.get("How can I contact support?");
        }

        return "I don't have a direct answer for \"" + question + "\" yet. Try one of the FAQ buttons or ask about balance, buy/sell, ledger, prices, wallet, or support.";
    }
}