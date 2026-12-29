package com.example.mall.common;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * 规格 JSON 与可读文本互转工具。
 * 例如 {"颜色":"曜石黑","容量":"256GB"} -> "曜石黑 / 256GB"。
 */
public class SpecUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String toText(String specJson) {
        if (specJson == null || specJson.trim().isEmpty()) {
            return "";
        }
        try {
            Map<String, Object> map = MAPPER.readValue(specJson, Map.class);
            StringBuilder sb = new StringBuilder();
            for (Object value : map.values()) {
                if (value != null) {
                    if (sb.length() > 0) {
                        sb.append(" / ");
                    }
                    sb.append(value.toString());
                }
            }
            return sb.toString();
        } catch (Exception e) {
            // 规格 JSON 非法时直接返回原文，不影响主流程
            return specJson;
        }
    }
}
