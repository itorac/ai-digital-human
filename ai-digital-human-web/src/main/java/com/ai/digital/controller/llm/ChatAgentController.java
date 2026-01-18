package com.ai.digital.controller.llm;

import com.ai.digital.ai.function.QwenAgentService;
import com.ai.digital.ai.function.QwenFunctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatAgentController {

    @Autowired
    private QwenAgentService qwenAgentService;

    @Autowired
    private QwenFunctionService qwenFunctionService;

    @GetMapping
    @RequestMapping("/agent")
    public String chatAgent(@RequestParam String msg) {
        return qwenAgentService.chat(msg);
    }

    @GetMapping
    @RequestMapping("/fun")
    public String chatFun(@RequestParam String msg) {
        return qwenFunctionService.chat(msg);
    }
}
