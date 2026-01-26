package com.ai.digital.component;

import com.ai.digital.entity.scenario.ChatHistory;
import com.ai.digital.entity.scenario.LoverCharacter;
import com.ai.digital.entity.scenario.PromptTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PromptBuilder {

    public String buildPrompt(
            PromptTemplate tpl,
            LoverCharacter character,
            String emotion,
            List<ChatHistory> history,
            String userInput
    ) {
        String chatHistory = history.stream()
                .map(h -> h.getRole() + ": " + h.getContent())
                .collect(Collectors.joining("\n"));

        return tpl.getTemplate()
                .replace("{{character_name}}", character.getName())
                .replace("{{gender}}", character.getGender())
                .replace("{{personality}}", character.getPersonality())
                .replace("{{description}}", character.getDescription())
                .replace("{{emotion}}", emotion)
                .replace("{{chat_history}}", chatHistory)
                .replace("{{user_input}}", userInput);
    }
}
