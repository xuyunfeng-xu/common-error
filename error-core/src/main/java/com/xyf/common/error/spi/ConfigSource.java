package com.xyf.common.error.spi;

import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;

import java.util.List;
import java.util.Map;

/**
 * 配置源
 * 采用拉取契约：SDK 核心只读，集成方按各自机制写入。
 */
public interface ConfigSource {

    /**
     * 获取错误提取配置
     */
    Map<String, ErrorExtractConfig> getExtractConfigs();

    /**
     * 获取错误转换配置
     */
    List<ErrorConvertConfig> getConvertConfigs();
}