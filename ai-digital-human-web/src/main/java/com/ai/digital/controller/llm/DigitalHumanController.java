package com.ai.digital.controller.llm;
import com.ai.digital.api.DigitalHumanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ai")
public class DigitalHumanController {

    @Autowired
    private DigitalHumanService llmService;

    /**
     * ask
     * @param prompt
     *  提示词
     * @return
     *  返回结果
     */
    @GetMapping("/chat")
    public String ask(@RequestParam("prompt") String prompt) {
        String answer = llmService.generateResponse(prompt);
        return "Provider: " + llmService.getProvider() + "\nAnswer: " + answer;
    }
}