package com.xyf.common.error.impl.match;

import com.xyf.common.error.match.MatchContext;
import com.xyf.common.error.match.IMatcher;

/**
 * 字符串包含匹配
 */
public class ContainsIMatcher implements IMatcher {

    @Override
    public MatchContext match(String rule, String value) {
        return MatchContext.builder().match(rule != null && value != null && value.contains(rule)).build();
    }
}