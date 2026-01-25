package com.ai.digital.dto.tts;

import lombok.Data;

@Data
public class Wav2LipRequest {

    // 本地视频/图片路径
    private String facePath;

    // 本地音频路径
    private String audioPath;

    private Integer resizeFactor = 1;

    private Integer fps = 25;

    private String pads = "0 10 0 0";

    private String outName;

    private String outputPath;
}
