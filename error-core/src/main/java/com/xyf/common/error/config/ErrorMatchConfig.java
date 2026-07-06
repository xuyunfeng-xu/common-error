package com.xyf.common.error.config;

import com.xyf.common.error.code.ErrorElement;
import com.xyf.common.error.enums.MatchType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 错误匹配配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorMatchConfig {

    /**
     * 指定转换的错误元素
     */
    private ErrorElement target = ErrorElement.MESSAGE;

    /**
     * 规则
     */
    private String rule;

    /**
     * 匹配类型，规则匹配，该转换配置才生效
     */
    private MatchType matchType = MatchType.EQUALS;
}