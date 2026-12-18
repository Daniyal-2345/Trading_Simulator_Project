package com.mycompany.tradingsim;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class FaqClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5050;

    // Every single question here has a matching answer in FaqServer
    private static final List<String> FAQ_QUESTIONS = List.of(
        "How do I place a BUY or SELL trade?",
        "What is the starting demo balance?",
        "Where can I view executed trades?",
        "Why are crypto prices updating live?",
        "How do I switch between BTC/USD, ETH/USD, and EUR/USD?",
        "What happens if I try to sell more than I hold?",
        "How is my user wallet anonymized on the ledger?",
        "How can I contact support?"
    );

    public static class FaqPage {
        public final List<String> questions = new ArrayList<>();
        public final boolean hasMore;

        public FaqPage(List<String> questions, boolean hasMore) {
            this.questions.addAll(questions);
            this.hasMore = hasMore;
        }
    }

    public static FaqPage getQuestionsPage(int offset, int limit) {
        int safeOffset = Math.max(0, Math.min(offset, FAQ_QUESTIONS.size()));
        int end = Math.min(safeOffset + Math.max(1, limit), FAQ_QUESTIONS.size());
        List<String> slice = FAQ_QUESTIONS.subList(safeOffset, end);
        boolean hasMore = end < FAQ_QUESTIONS.size();
        return new FaqPage(slice, hasMore);
    }

    public static String askServerForAnswer(String question) {
        if (question == null || question.trim().isEmpty()) {
            return "Please type or select a question first.";
        }
        try (
            Socket socket = new Socket(HOST, PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println("ASK:" + question.trim());
            String response = in.readLine();
            return response != null ? response : "Empty response from FAQ server.";
        } catch (Exception e) {
            System.err.println("Socket client error: " + e.getMessage());
            return "Unable to connect to FAQ server on port " + PORT + ".";
        }
    }
}