package com.ai.digital.ai.dto;
import lombok.Data;
import java.util.List;

@Data
public class ZhipuChatResponse {

    private List<Choice> choices;

    public static class Choice {
        private Message message;

        public Message getMessage() { return message; }
    }

    public static class Message {
        private String content;

        public String getContent() { return content; }
    }

    public String getContent() {
        if (choices != null && !choices.isEmpty()) {
            return choices.get(0).getMessage().getContent();
        }
        return "";
    }
}