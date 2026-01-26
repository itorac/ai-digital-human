package com.ai.digital.common.utils;

public class EmotionTextProcessor {

    public static String process(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String t = text.trim();

        // 1. 统一中文标点
        t = t.replaceAll("[，,]", "，")
                .replaceAll("[。！？]", "。");

        // 2. 长句拆分（15字左右）
        t = t.replaceAll("(.{12,18}?)([，。])", "$1$2<break time=\"300ms\"/>");

        // 3. 情绪关键词加强停顿
        t = t.replaceAll("(但是|可是|然而)", "<break time=\"400ms\"/>$1<break time=\"300ms\"/>");
        t = t.replaceAll("(其实|真的|我觉得)", "<break time=\"250ms\"/>$1");

        // 4. 结尾拉长
        if (!t.endsWith("<break")) {
            t += "<break time=\"500ms\"/>";
        }

        return t;
    }
}