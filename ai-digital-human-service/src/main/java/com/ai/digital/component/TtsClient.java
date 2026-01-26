package com.ai.digital.component;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class TtsClient {

    private final OkHttpClient httpClient;
    private final String ttsBaseUrl;

    public TtsClient(@Value("${tts.server.url:http://127.0.0.1:5001/tts}") String ttsBaseUrl) {
        this.ttsBaseUrl = ttsBaseUrl;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)   // TTS 可能较慢
                .writeTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    /**
     * 生成 TTS 音频并返回字节数组
     */
    public byte[] generateAudio(String text, String voice) throws IOException {
        return generateAudio(text, voice, null);
    }

    /**
     * 生成 TTS 音频（可选 outputPath）
     */
    public byte[] generateAudio(String text, String voice, String outputPath) throws IOException {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty");
        }
        // 手动构建带编码参数的 URL（OkHttp 不自动编码 query）
        StringBuilder url = new StringBuilder(ttsBaseUrl);
        url.append("?text=").append(encode(text));
        url.append("&voice=").append(encode(voice));
        if (outputPath != null && !outputPath.trim().isEmpty()) {
            url.append("&output_path=").append(encode(outputPath));
        }
        log.info("Calling TTS service: {}", url);
        Request request = new Request.Builder()
                .url(url.toString())
                .get()
                .build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("TTS service error: {} - {}", response.code(), errorBody);
                throw new IOException("TTS service returned " + response.code() + ": " + errorBody);
            }
            ResponseBody body = response.body();
            if (body == null) {
                throw new IOException("Empty response from TTS service");
            }
            byte[] audioData = body.bytes();
            if (audioData.length == 0) {
                throw new IOException("Received empty audio data");
            }
            log.info("TTS success, audio size: {} bytes", audioData.length);
            return audioData;
        }
    }

    /**
     * 安全的 UTF-8 URL 编码（替换 + 为 %20，避免空格问题）
     *
     * @param value 参数
     * @return String
     */
    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20")      // 替换空格
                .replace("*", "%2A")      // 保留 *
                .replace("%7E", "～");     // 保留 ～
    }

    /**
     * 保存音频到本地文件
     */
    public void saveAudioToFile(byte[] audioData, String localFilePath) throws IOException {
        if (audioData == null || audioData.length == 0) {
            throw new IllegalArgumentException("Audio data is null or empty");
        }

        Path path = Paths.get(localFilePath).toAbsolutePath();
        // 创建父目录（使用 Files 更安全）
        Files.createDirectories(path.getParent());
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(path.toFile());
            fos.write(audioData);
            fos.flush(); // 显式 flush（虽对 FileOutputStream 非必需，但语义清晰）
            log.info("Audio saved to: {}, size: {} bytes", path, audioData.length);
        } finally {
            if (fos != null) {
                try {
                    fos.close(); // 显式关闭
                } catch (IOException e) {
                    // 可选：记录关闭异常（通常可忽略，除非有特殊需求）
                    log.warn("Failed to close FileOutputStream for: {}", path, e);
                }
            }
        }
    }

    /**
     * 调用 Edge-TTS SSML 服务生成音频
     *
     * @param ssml 完整的 SSML 文本，必须包含 <voice> 标签
     * @return mp3 音频 bytes
     */
    public byte[] generateAudio(String ssml) throws IOException {
        if (ssml == null || ssml.trim().isEmpty()) {
            throw new IllegalArgumentException("SSML text cannot be empty");
        }
        String url = ttsBaseUrl + "/ssml"; // e.g., http://127.0.0.1:5001/tts/ssml
        RequestBody body = RequestBody.create(
                ssml,
                MediaType.parse("application/ssml+xml; charset=utf-8")
        );
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("TTS service error: {} - {}", response.code(), errorBody);
                throw new IOException("TTS service returned " + response.code() + ": " + errorBody);
            }
            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Empty response from TTS service");
            }
            byte[] audioData = responseBody.bytes();
            if (audioData.length == 0) {
                throw new IOException("Received empty audio data from TTS service");
            }

            log.info("SSML TTS success, audio size: {} bytes", audioData.length);
            return audioData;
        }
    }
}