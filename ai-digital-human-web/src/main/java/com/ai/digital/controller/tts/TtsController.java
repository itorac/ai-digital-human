package com.ai.digital.controller.tts;

import cn.hutool.core.util.StrUtil;
import com.ai.digital.api.DigitalHumanService;
import com.ai.digital.common.utils.EmotionTextProcessor;
import com.ai.digital.common.utils.SsmlBuilder;
import com.ai.digital.component.AsrClient;
import com.ai.digital.component.SadTalkerClient;
import com.ai.digital.component.TtsClient;
import com.ai.digital.common.response.ResultResponse;
import com.ai.digital.component.Wav2LipClient;
import com.ai.digital.dto.tts.TtsRequest;
import com.ai.digital.dto.tts.Wav2LipRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RestController
@RequestMapping("/tts")
public class TtsController {


    private static final String AUDIO_SAVE_FILE = "D:/tts_output";

    private static final String VOICE = "zh-CN-XiaoxiaoNeural";

    @Autowired
    private TtsClient ttsClient;

    @Autowired
    private AsrClient asrClient;


    @Autowired
    private SadTalkerClient sadTalkerClient;


    @Autowired
    private DigitalHumanService llmService;

    @Autowired
    private Wav2LipClient wav2LipClient;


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
            String processedText = EmotionTextProcessor.process(ttsRequest.getText());
            String ssml = SsmlBuilder.build(
                    processedText,
                    VOICE,
                    "calm",
                    "-8%",
                    "+4Hz"
            );
            byte[] audio = ttsClient.generateAudio(ttsRequest.getText(), StrUtil.isEmpty(ttsRequest.getVoice()) ? VOICE : ttsRequest.getVoice());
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
            String answer = llmService.generateResponse(text);
            log.info("answer----->:{}", answer);
            String processedText = EmotionTextProcessor.process(answer);
            String ssml = SsmlBuilder.build(
                    processedText,
                    VOICE,
                    "calm",
                    "-8%",
                    "+4Hz"
            );
            byte[] audio = ttsClient.generateAudio(answer, VOICE);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "inline; filename=" + name + ".wav")
                    .body(audio);
        } catch (IOException e) {
            log.error("TTS生成失败:{}", e.getMessage());
            return ResponseEntity.status(500).build();
        }
    }


    @GetMapping("/video/{taskId}")
    public ResponseEntity<Resource> getVideo(@PathVariable String taskId) throws MalformedURLException {
        String videoPath = "D:/temp/videos/xxx.mp4";
        Path path = Paths.get(videoPath);
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }


    @PostMapping("/transcribe")
    public ResponseEntity<?> transcribe(@RequestParam("audio") MultipartFile audio) {
        try {
            String text = asrClient.transcribe(audio);
            return ResponseEntity.ok(Map.of("text", text));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // 存储任务结果（生产环境建议用 Redis）
    private final Map<String, String> taskResults = new ConcurrentHashMap<>();

    @PostMapping("/transcribe-async")
    public ResponseEntity<?> transcribeAsync(@RequestParam("audio") MultipartFile audio) {
        String taskId = UUID.randomUUID().toString();
        // 提交异步任务
        asrClient.transcribeAsync(audio)
                .thenAccept(result -> taskResults.put(taskId, result)) // 成功时存结果
                .exceptionally(ex -> {
                    taskResults.put(taskId, "ERROR: " + ex.getMessage()); // 失败时存错误
                    return null;
                });
        // 立即返回任务 ID
        return ResponseEntity.accepted()
                .body(Map.of("taskId", taskId, "status", "processing"));
    }

    // 前端轮询这个接口查结果
    @GetMapping("/transcribe-result/{taskId}")
    public ResultResponse<?> getTranscribeResult(@PathVariable String taskId) {
        String result = taskResults.get(taskId);
        if (result == null) {
            return ResultResponse.fail(400, "Task not found or still processing");
        }
        if (result.startsWith("ERROR:")) {
            return ResultResponse.fail(500, result);
        }
        return ResultResponse.success(Map.of("text", result));
    }


    @PostMapping("/create-avatar")
    public ResultResponse<Map<String, Object>> createAvatar(@RequestParam String text,
                                                            @RequestParam MultipartFile image) {
        try {
            String videoUrl = sadTalkerClient.generateVideo(text, image);
            return ResultResponse.success(Map.of("video_url", videoUrl));
        } catch (Exception e) {
            return ResultResponse.fail(e.getMessage());
        }
    }


    /**
     * wav2lip生成
     * {
     * "facePath": "D:/tts_output/abc.jpg",
     * "audioPath": "D:/tts_output/abc.wav",
     * "resizeFactor": 2,
     * "fps": 25,
     * "pads": "0 20 0 0",
     * "outName": "abc_output.mp4",
     * "outputPath": "D:/tts_output"
     * }
     *
     * @param options 参数
     * @return String
     * @throws Exception 异常
     */
    @PostMapping("/wav2lip")
    public ResultResponse<Map<String, Object>> generate(@RequestBody Wav2LipRequest options) throws Exception {
        return ResultResponse.success(wav2LipClient.generate(options));
    }
}