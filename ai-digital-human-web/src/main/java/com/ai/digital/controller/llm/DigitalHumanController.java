package com.ai.digital.controller.llm;
import com.ai.digital.api.DigitalHumanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class DigitalHumanController {

    @Autowired
    private DigitalHumanService aiService;

    /**
     * ask
     * @param prompt
     *  提示词
     * @return
     *  返回结果
     */
    @GetMapping("/chat")
    public String ask(@RequestParam("prompt") String prompt) {
        String answer = aiService.generateResponse(prompt);
        return "Provider: " + aiService.getProvider() + "\nAnswer: " + answer;
    }
}