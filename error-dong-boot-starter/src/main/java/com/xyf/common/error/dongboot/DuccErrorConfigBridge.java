package com.xyf.common.error.dongboot;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;
import com.xyf.common.error.impl.source.InMemoryConfigSource;
import com.jd.laf.config.spring.annotation.LafValue;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
public class DuccErrorConfigBridge {

    private final InMemoryConfigSource configSource;

    public DuccErrorConfigBridge(InMemoryConfigSource configSource) {
        this.configSource = configSource;
    }

    @LafValue("errorExtractConfigList")
    public void onErrorExtractConfigList(String errorExtractConfigList) {
        try {
            log.info("DuccErrorConfigBridge.errorExtractConfigList onChange value:{}", errorExtractConfigList);
            Map<String, ErrorExtractConfig> newConfigs = JSON.parseObject(errorExtractConfigList,
                    new TypeReference<Map<String, ErrorExtractConfig>>() {});
            configSource.setExtractConfigs(newConfigs);
        } catch (Exception e) {
            log.error("DuccErrorConfigBridge.errorExtractConfigList onChange failed value:{}", errorExtractConfigList, e);
        }
    }

    @LafValue("errorConvertConfigList")
    public void onErrorConvertConfigList(String errorConvertConfigList) {
        try {
            log.info("DuccErrorConfigBridge.errorConvertConfigList onChange value:{}", errorConvertConfigList);
            List<ErrorConvertConfig> newConfigs = JSON.parseObject(errorConvertConfigList,
                    new TypeReference<List<ErrorConvertConfig>>() {});
            configSource.setConvertConfigs(newConfigs);
        } catch (Exception e) {
            log.error("DuccErrorConfigBridge.errorConvertConfigList onChange failed value:{}", errorConvertConfigList, e);
        }
    }
}
