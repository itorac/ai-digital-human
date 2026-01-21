package com.ai.digital.common.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.util.*;

public class MutableHttpServletRequest extends HttpServletRequestWrapper {

    private final Map<String, String> customHeaders = new HashMap<>();

    public MutableHttpServletRequest(HttpServletRequest request) {
        super(request);
    }

    // 添加自定义 header
    public void addHeader(String name, String value) {
        this.customHeaders.put(name, value);
    }

    @Override
    public String getHeader(String name) {
        String headerValue = customHeaders.get(name);
        if (headerValue != null) {
            return headerValue;
        }
        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        List<String> headers = new ArrayList<>();
        String customVal = customHeaders.get(name);
        if (customVal != null) {
            headers.add(customVal);
        }

        Enumeration<String> superHeaders = super.getHeaders(name);
        while (superHeaders.hasMoreElements()) {
            headers.add(superHeaders.nextElement());
        }

        return Collections.enumeration(headers);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        Set<String> headerNames = new HashSet<>(customHeaders.keySet());
        Enumeration<String> superHeaderNames = super.getHeaderNames();
        while (superHeaderNames.hasMoreElements()) {
            headerNames.add(superHeaderNames.nextElement());
        }
        return Collections.enumeration(headerNames);
    }
}