package com.xyf.common.error.impl;

import com.xyf.common.error.code.ErrorDetail;
import com.xyf.common.error.code.ErrorElement;
import com.xyf.common.error.config.ErrorConvertConfig;
import com.xyf.common.error.config.ErrorFormatConfig;
import com.xyf.common.error.config.ErrorMatchConfig;
import com.xyf.common.error.enums.FormatType;
import com.xyf.common.error.enums.MatchType;
import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.impl.format.DefaultFormatter;
import com.xyf.common.error.impl.format.NameFormatter;
import com.xyf.common.error.impl.format.NoFormatter;
import com.xyf.common.error.impl.format.SequenceFormatter;
import com.xyf.common.error.match.MatchContext;
import com.xyf.common.error.match.IMatcher;
import com.xyf.common.error.impl.match.ContainsIMatcher;
import com.xyf.common.error.impl.match.EqualsIgnoreCaseIMatcher;
import com.xyf.common.error.impl.match.EqualsIMatcher;
import com.xyf.common.error.impl.match.RegexIMatcher;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 错误码转义器
 */
public class ErrorConverter {

    private final Map<MatchType, IMatcher> matcherMap = new HashMap<>();
    private final Map<FormatType, Formatter> formatterMap = new HashMap<>();

    public ErrorConverter() {
        registerMatcher(MatchType.EQUALS, new EqualsIMatcher());
        registerMatcher(MatchType.EQUALS_IGNORE_CASE, new EqualsIgnoreCaseIMatcher());
        registerMatcher(MatchType.CONTAINS, new ContainsIMatcher());
        registerMatcher(MatchType.REGEX, new RegexIMatcher());

        registerFormatter(FormatType.NO_FORMAT, new NoFormatter());
        registerFormatter(FormatType.DEFAULT, new DefaultFormatter());
        registerFormatter(FormatType.BY_SEQUENCE, new SequenceFormatter());
        registerFormatter(FormatType.BY_NAME, new NameFormatter());
    }

    public void registerMatcher(MatchType matchType, IMatcher IMatcher) {
        matcherMap.put(matchType, IMatcher);
    }

    public void registerFormatter(FormatType formatType, Formatter formatter) {
        formatterMap.put(formatType, formatter);
    }

    /**
     * 根据转换配置，转换错误详情
     *
     * @param config      转换配置
     * @param errorDetail 原始错误详情
     * @return 转换后的错误详情，如果结果为 null，说明未进行转换
     */
    public ErrorDetail convert(ErrorConvertConfig config, ErrorDetail errorDetail) {
        List<ErrorMatchConfig> matchConfigList = config.getMatchConfigList();
        List<ErrorFormatConfig> formatConfigList = config.getFormatConfigList();
        if (CollectionUtils.isEmpty(matchConfigList) || CollectionUtils.isEmpty(formatConfigList)) {
            return null;
        }
        // 匹配
        Map<ErrorElement, MatchContext> matchContextMap = new HashMap<>(matchConfigList.size());
        boolean match = matchConfigList.stream().allMatch(matchConfig -> {
            MatchType matchType = Optional.ofNullable(matchConfig.getMatchType()).orElse(MatchType.EQUALS);
            IMatcher IMatcher = matcherMap.get(matchType);
            if (IMatcher == null) {
                return false;
            }
            MatchContext matchContext = IMatcher.match(matchConfig.getRule(), errorDetail.read(matchConfig.getTarget()));
            if (matchContext == null || !matchContext.isMatch()) {
                return false;
            }
            matchContext.setOrigin(errorDetail.read(matchConfig.getTarget()));
            matchContextMap.put(matchConfig.getTarget(), matchContext);
            return true;
        });
        if (!match) {
            return null;
        }
        // 格式化
        Map<ErrorElement, String> formatMap = new HashMap<>(formatConfigList.size());
        formatConfigList.forEach(formatConfig -> {
            FormatType formatType = Optional.ofNullable(formatConfig.getFormatType()).orElse(FormatType.NO_FORMAT);
            Formatter formatter = formatterMap.get(formatType);
            if (formatter == null) {
                return;
            }
            MatchContext matchContext = matchContextMap.get(formatConfig.getTarget());
            if (matchContext == null) {
                matchContext = new MatchContext();
            }
            String format = formatter.format(
                    formatConfig.getFormatTemplate(),
                    formatConfig.getStartPlaceholder(),
                    formatConfig.getEndPlaceholder(),
                    matchContext
            );
            formatMap.put(formatConfig.getTarget(), format);
        });
        if (MapUtils.isEmpty(formatMap)) {
            return null;
        }
        // 使用手写 copy 替代 fastjson 深拷贝
        ErrorDetail convertErrorDetail = errorDetail.copy();
        formatMap.forEach(convertErrorDetail::write);
        return convertErrorDetail;
    }
}