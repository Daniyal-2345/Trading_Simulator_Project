package com.mycompany.tradingsim;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

public class FaqChatBot {

    private static final int BATCH_SIZE = 3;
    private static final double RESPONSE_DELAY_SECONDS = 1.5;

    public static Button createOpenButton() {
        Button openBtn = new Button("💬 FAQ Chatbot");
        openBtn.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        openBtn.setOnAction(e -> openChatWindow());
        return openBtn;
    }

    public static Button createFloatingButton() {
        Button floatingBtn = new Button("💬");
        floatingBtn.setTooltip(new Tooltip("Open FAQ Chatbot"));
        floatingBtn.setPrefSize(52, 52);
        floatingBtn.setMinSize(52, 52);
        floatingBtn.setMaxSize(52, 52);
        floatingBtn.setStyle(
            "-fx-background-color: #1976d2; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 26; " +
            "-fx-border-color: #64b5f6; " +
            "-fx-border-radius: 26; " +
            "-fx-border-width: 1.5; " +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.55), 12, 0.2, 0, 4); " +
            "-fx-cursor: hand;"
        );
        floatingBtn.setOnAction(e -> openChatWindow());
        return floatingBtn;
    }

    public static void openChatWindow() {
        FaqServer.startInBackground();

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("TradeSim Chatbot");

        VBox root = new VBox(10);
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #181818;");

        Label header = new Label("🤖 TradeSim Chatbot");
        header.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

        VBox chatStream = new VBox(10);
        chatStream.setPadding(new Insets(10));
        chatStream.setStyle("-fx-background-color: #1e1e1e;");

        ScrollPane chatScrollPane = new ScrollPane(chatStream);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setStyle("-fx-background: #1e1e1e; -fx-background-color: #1e1e1e; -fx-border-color: #2e2e2e;");
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);

        // Manual message input bar at the bottom
        TextField manualInput = new TextField();
        manualInput.setPromptText("Type your question here...");
        manualInput.setStyle(
            "-fx-background-color: #262628; " +
            "-fx-text-fill: white; " +
            "-fx-prompt-text-fill: #8e8e93; " +
            "-fx-background-radius: 16; " +
            "-fx-border-color: #3a3a3c; " +
            "-fx-border-radius: 16; " +
            "-fx-padding: 8 12 8 12;"
        );
        HBox.setHgrow(manualInput, Priority.ALWAYS);

        Button sendBtn = new Button("Send");
        sendBtn.setStyle(
            "-fx-background-color: #1976d2; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 16; " +
            "-fx-padding: 8 16 8 16; " +
            "-fx-cursor: hand;"
        );

        HBox inputBar = new HBox(8, manualInput, sendBtn);
        inputBar.setAlignment(Pos.CENTER);

        final int[] currentOffset = {0};
        final VBox[] activeOptionsContainer = {null};
        final Runnable[] appendFaqOptionsRef = new Runnable[1];

        // Shared handler for both clicked FAQ buttons and manually typed text
        final java.util.function.Consumer<String> submitQuestion = (questionText) -> {
            String trimmed = questionText == null ? "" : questionText.trim();
            if (trimmed.isEmpty()) return;

            if (activeOptionsContainer[0] != null) {
                chatStream.getChildren().remove(activeOptionsContainer[0]);
                activeOptionsContainer[0] = null;
            }

            // 1. User capsule on the right
            chatStream.getChildren().add(createCapsule(trimmed, true));

            // 2. Temporary typing capsule during 1.5s delay
            HBox typingCapsule = createCapsule("Bot is typing...", false);
            chatStream.getChildren().add(typingCapsule);
            scrollToBottom(chatScrollPane);

            // Fetch answer over socket from FaqServer
            String answer = FaqClient.askServerForAnswer(trimmed);

            PauseTransition delay = new PauseTransition(Duration.seconds(RESPONSE_DELAY_SECONDS));
            delay.setOnFinished(doneEvent -> {
                chatStream.getChildren().remove(typingCapsule);
                chatStream.getChildren().add(createCapsule(answer, false));
                chatStream.getChildren().add(createCapsule("What else would you like to ask?", false));

                currentOffset[0] = 0;
                appendFaqOptionsRef[0].run();
                scrollToBottom(chatScrollPane);
            });
            delay.play();
        };

        sendBtn.setOnAction(ev -> {
            String typed = manualInput.getText();
            manualInput.clear();
            submitQuestion.accept(typed);
        });

        manualInput.setOnAction(ev -> {
            String typed = manualInput.getText();
            manualInput.clear();
            submitQuestion.accept(typed);
        });

        appendFaqOptionsRef[0] = () -> {
            if (activeOptionsContainer[0] != null) {
                chatStream.getChildren().remove(activeOptionsContainer[0]);
            }

            VBox optionsBox = new VBox(6);
            optionsBox.setPadding(new Insets(4, 0, 4, 0));

            FaqClient.FaqPage page = FaqClient.getQuestionsPage(currentOffset[0], BATCH_SIZE);
            for (String question : page.questions) {
                Button qBtn = new Button(question);
                qBtn.setMaxWidth(Double.MAX_VALUE);
                qBtn.setWrapText(true);
                qBtn.setStyle(
                    "-fx-background-color: #2b2b2b; " +
                    "-fx-text-fill: #f0f0f0; " +
                    "-fx-alignment: CENTER_LEFT; " +
                    "-fx-background-radius: 16; " +
                    "-fx-border-color: #444444; " +
                    "-fx-border-radius: 16; " +
                    "-fx-padding: 8 14 8 14; " +
                    "-fx-cursor: hand;"
                );
                qBtn.setOnAction(ev -> submitQuestion.accept(question));
                optionsBox.getChildren().add(qBtn);
            }

            currentOffset[0] += page.questions.size();

            if (page.hasMore) {
                Button showMoreBtn = new Button("Show More FAQs");
                showMoreBtn.setMaxWidth(Double.MAX_VALUE);
                showMoreBtn.setStyle(
                    "-fx-background-color: #2e7d32; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 16; " +
                    "-fx-padding: 8 14 8 14; " +
                    "-fx-cursor: hand;"
                );
                showMoreBtn.setOnAction(ev -> {
                    chatStream.getChildren().remove(optionsBox);
                    activeOptionsContainer[0] = null;
                    appendFaqOptionsRef[0].run();
                    scrollToBottom(chatScrollPane);
                });
                optionsBox.getChildren().add(showMoreBtn);
            }

            activeOptionsContainer[0] = optionsBox;
            chatStream.getChildren().add(optionsBox);
            scrollToBottom(chatScrollPane);
        };

        chatStream.getChildren().add(createCapsule("Hello, I am TradeSim Chatbot, what you want?", false));
        appendFaqOptionsRef[0].run();

        root.getChildren().addAll(header, chatScrollPane, inputBar);

        stage.setScene(new Scene(root, 460, 580));
        stage.show();
    }

    private static HBox createCapsule(String text, boolean isUser) {
        Label msgLabel = new Label(text);
        msgLabel.setWrapText(true);
        msgLabel.setMaxWidth(310);
        msgLabel.setPadding(new Insets(9, 14, 9, 14));

        if (isUser) {
            msgLabel.setStyle(
                "-fx-background-color: #1976d2; " +
                "-fx-text-fill: white; " +
                "-fx-font-size: 12px; " +
                "-fx-background-radius: 18 18 4 18;"
            );
        } else {
            msgLabel.setStyle(
                "-fx-background-color: #2c2c2e; " +
                "-fx-text-fill: #e5e5ea; " +
                "-fx-font-size: 12px; " +
                "-fx-background-radius: 18 18 18 4;"
            );
        }

        HBox row = new HBox(msgLabel);
        row.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return row;
    }

    private static void scrollToBottom(ScrollPane scrollPane) {
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }
}