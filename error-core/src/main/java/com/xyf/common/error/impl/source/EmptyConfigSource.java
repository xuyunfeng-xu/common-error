package com.xyf.common.error.impl.source;

import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;
import com.xyf.common.error.spi.ConfigSource;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 空配置源，返回空配置
 */
public class EmptyConfigSource implements ConfigSource {

    @Override
    public Map<String, ErrorExtractConfig> getExtractConfigs() {
        return Collections.emptyMap();
    }

    @Override
    public List<ErrorConvertConfig> getConvertConfigs() {
        return Collections.emptyList();
    }
}