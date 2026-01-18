package com.ai.digital.ai.dto;
import lombok.Data;

import java.util.List;

@Data
public class ZhipuChatRequest {

    private String model = "glm-4";
    private List<Message> messages;

    public ZhipuChatRequest(String prompt) {
        this.messages = List.of(new Message("user", prompt));
    }

    public static class Message {
        private String role;
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() { return role; }
        public String getContent() { return content; }
    }

}