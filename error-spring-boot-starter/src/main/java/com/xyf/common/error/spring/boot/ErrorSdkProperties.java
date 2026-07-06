package com.xyf.common.error.spring.boot;

import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "error-sdk")
public class ErrorSdkProperties {

    private boolean enabled = true;

    private Map<String, ErrorExtractConfig> extractConfigs;

    private List<ErrorConvertConfig> convertConfigs;
}
