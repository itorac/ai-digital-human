package com.ai.digital.controller.tts;

import cn.hutool.core.util.StrUtil;
import com.ai.digital.common.component.OkHttpTtsClient;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.dto.tts.TtsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/tts")
public class TtsController {


    private static final String AUDIO_SAVE_FILE = "D:/tts_output";

    private static final String VOICE = "zh-CN-XiaoxiaoNeural";

    @Autowired
    private OkHttpTtsClient ttsClient;


    /**
     * 生成语音
     *
     * @param ttsRequest 请求参数
     * @return 返回ResultResponse<String>
     */
    @PostMapping(value = "/saveAudio")
    public ResultResponse<String> saveAudio(@RequestBody TtsRequest ttsRequest) {
        try {
            if (ttsRequest == null) {
                return ResultResponse.fail("TTS参数异常");
            }
            if (StrUtil.isEmpty(ttsRequest.getTitle())) {
                ttsRequest.setTitle("audio");
            }
            if (StrUtil.isEmpty(ttsRequest.getText())) {
                ttsRequest.setText("你好,我是由SpringBoot调用的数字人！");
            }
            byte[] audio = ttsClient.generateAudio(ttsRequest.getText(), VOICE);
            String filePath = AUDIO_SAVE_FILE + "/" + ttsRequest.getTitle() + ".wav";
            ttsClient.saveAudioToFile(audio, filePath);
            log.info("TTS 成功生成！");
            return ResultResponse.success("TTS 成功生成！路径:" + filePath);
        } catch (IOException e) {
            log.error("TTS 失败:{}", e.getMessage());
            e.printStackTrace();
        }
        return ResultResponse.fail("tts生成失败");
    }


    /**
     * 生成语音
     *
     * @param name 名字
     * @param text 内容
     * @return ResponseEntity返回
     */
    @GetMapping(value = "/speak", produces = "audio/mpeg")
    public ResponseEntity<byte[]> speak(@RequestParam(defaultValue = "speech") String name, @RequestParam(defaultValue = "你好,我是由 Spring Boot 调用的数字人！") String text) {
        try {
            byte[] audio = ttsClient.generateAudio(text, VOICE);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "inline; filename=" + name + ".wav")
                    .body(audio);
        } catch (IOException e) {
            log.error("TTS生成失败:{}", e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }
}