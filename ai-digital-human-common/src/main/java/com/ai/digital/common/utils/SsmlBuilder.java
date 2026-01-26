package com.ai.digital.common.utils;

public class SsmlBuilder {

    public static String build(
            String text,
            String voice,
            String style,
            String rate,
            String pitch
    ) {
        return """
        <speak version="1.0"
               xmlns="http://www.w3.org/2001/10/synthesis"
               xmlns:mstts="http://www.w3.org/2001/mstts"
               xml:lang="zh-CN">
          <voice name="%s">
            <prosody rate="%s" pitch="%s">
              <mstts:express-as style="%s">
                %s
              </mstts:express-as>
            </prosody>
          </voice>
        </speak>
        """.formatted(voice, rate, pitch, style, text);
    }
}
