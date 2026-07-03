package com.jiawa.train.business.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties()
public class TokenRateProperties {
    private double tokenRate;
}
