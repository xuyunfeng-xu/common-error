package com.xyf.common.error.impl.source;

import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;
import com.xyf.common.error.spi.ConfigSource;

import java.util.List;
import java.util.Map;

/**
 * 内存配置源
 * 集成方（DUCC / Apollo / Nacos / 文件 watcher）按各自机制写入
 */
public class InMemoryConfigSource implements ConfigSource {

    private volatile Map<String, ErrorExtractConfig> extractConfigs;
    private volatile List<ErrorConvertConfig> convertConfigs;

    public InMemoryConfigSource() {
    }

    public InMemoryConfigSource(Map<String, ErrorExtractConfig> extractConfigs, List<ErrorConvertConfig> convertConfigs) {
        this.extractConfigs = extractConfigs;
        this.convertConfigs = convertConfigs;
    }

    @Override
    public Map<String, ErrorExtractConfig> getExtractConfigs() {
        return extractConfigs;
    }

    @Override
    public List<ErrorConvertConfig> getConvertConfigs() {
        return convertConfigs;
    }

    /**
     * 推送提取配置（由集成方调用）
     */
    public void setExtractConfigs(Map<String, ErrorExtractConfig> extractConfigs) {
        this.extractConfigs = extractConfigs;
    }

    /**
     * 推送转换配置（由集成方调用）
     */
    public void setConvertConfigs(List<ErrorConvertConfig> convertConfigs) {
        this.convertConfigs = convertConfigs;
    }
}