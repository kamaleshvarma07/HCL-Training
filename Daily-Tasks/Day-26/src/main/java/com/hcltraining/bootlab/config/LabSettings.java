package com.hcltraining.bootlab.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("lab")
public record LabSettings(String banner, int pageSize, boolean showTips) {
}
