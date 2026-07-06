package com.xyf.common.error.impl;

import com.xyf.common.error.code.ErrorDetail;
import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorExtractConfig;
import com.xyf.common.error.enums.FormatType;
import com.xyf.common.error.enums.MatchType;
import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.match.IMatcher;
import com.xyf.common.error.spi.ConfigSource;
import com.xyf.common.error.spi.RequestContextProvider;
import com.xyf.common.error.impl.source.EmptyConfigSource;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 错误服务门面
 */
public final class ErrorService {

    private final ConfigSource configSource;
    private final RequestContextProvider requestContextProvider;
    private final ErrorConverter errorConverter;

    private ErrorService(ConfigSource configSource, RequestContextProvider requestContextProvider, ErrorConverter errorConverter) {
        this.configSource = configSource;
        this.requestContextProvider = requestContextProvider;
        this.errorConverter = errorConverter;
    }

    /**
     * 提取错误信息
     *
     * @param response 响应对象
     * @return 错误信息，未提取到返回 null
     */
    public ErrorDetail extract(Object response) {
        if (response == null || configSource == null) {
            return null;
        }
        Map<String, ErrorExtractConfig> extractConfigs = configSource.getExtractConfigs();
        if (extractConfigs == null) {
            return null;
        }
        ErrorExtractConfig errorExtractConfig = extractConfigs.get(response.getClass().getName());
        if (errorExtractConfig == null) {
            return null;
        }
        // 提取错误码
        String errorCode = ReflectExtractor.extractFieldValue(response, errorExtractConfig.getCodeField());
        // 如果成功提取到错误码，则提取错误信息，并返回 ErrorDetail
        if (errorCode != null && !errorCode.equals(errorExtractConfig.getSuccessCode())) {
            String errorMessage = ReflectExtractor.extractFieldValue(response, errorExtractConfig.getMessageField());
            return new ErrorDetail(errorCode, errorMessage);
        }
        return null;
    }

    /**
     * 转换错误码和错误信息
     *
     * @param code    错误码
     * @param message 错误信息
     * @return 转换后的 ErrorDetail，未匹配返回 null
     */
    public ErrorDetail convert(String code, String message) {
        List<ErrorConvertConfig> convertConfigs = configSource != null ? configSource.getConvertConfigs() : null;
        if (convertConfigs == null) {
            return null;
        }
        String currentRequest = requestContextProvider != null ? requestContextProvider.getCurrentRequest() : null;
        for (ErrorConvertConfig config : convertConfigs) {
            if (!matchRequest(config.getRequestWhiteList(), config.getRequestBlackList(), currentRequest)) {
                continue;
            }
            ErrorDetail converted = errorConverter.convert(config, ErrorDetail.builder().code(code).message(message).build());
            if (converted != null) {
                return converted;
            }
        }
        return null;
    }

    /**
     * 请求匹配（白/黑名单）
     * 修复：对 request == null 增加健壮性处理
     */
    private boolean matchRequest(List<String> whiteList, List<String> blackList, String request) {
        if (request == null) {
            // 请求上下文不可用时，仅当白名单为空时才应用
            return CollectionUtils.isEmpty(whiteList);
        }
        if (CollectionUtils.isNotEmpty(blackList)) {
            boolean hitBlack = blackList.stream().anyMatch(black -> Pattern.compile(black).matcher(request).matches());
            if (hitBlack) {
                return false;
            }
        }
        if (CollectionUtils.isEmpty(whiteList)) {
            return true;
        }
        return whiteList.stream().anyMatch(white -> Pattern.compile(white).matcher(request).matches());
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private ConfigSource configSource;
        private RequestContextProvider requestContextProvider;
        private final ErrorConverter errorConverter = new ErrorConverter();

        public Builder configSource(ConfigSource cs) {
            this.configSource = cs;
            return this;
        }

        public Builder requestContextProvider(RequestContextProvider rcp) {
            this.requestContextProvider = rcp;
            return this;
        }

        public Builder registerMatcher(MatchType type, IMatcher m) {
            this.errorConverter.registerMatcher(type, m);
            return this;
        }

        public Builder registerFormatter(FormatType type, Formatter f) {
            this.errorConverter.registerFormatter(type, f);
            return this;
        }

        public ErrorService build() {
            if (this.configSource == null) {
                this.configSource = new EmptyConfigSource();
            }
            if (this.requestContextProvider == null) {
                this.requestContextProvider = () -> null;
            }
            return new ErrorService(this.configSource, this.requestContextProvider, this.errorConverter);
        }
    }
}