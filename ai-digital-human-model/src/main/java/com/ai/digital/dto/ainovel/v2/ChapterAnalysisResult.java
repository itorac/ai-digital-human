package com.ai.digital.dto.ainovel.v2;

import lombok.Data;

import java.util.List;

@Data
public class ChapterAnalysisResult {
    private String summary;
    private List<String> keyEvents;
    private List<CharacterStateDTO> characterStates;

    @Data
    public static class CharacterStateDTO {
        private String name;
        private String mood;
        private String goal;
        private String relationship;
    }
}
