package com.xyf.common.error.impl.match;

import com.xyf.common.error.match.MatchContext;
import com.xyf.common.error.match.IMatcher;

import java.util.Objects;

/**
 * 判断相等
 */
public class EqualsIMatcher implements IMatcher {

    @Override
    public MatchContext match(String rule, String value) {
        return MatchContext.builder().match(Objects.equals(rule, value)).build();
    }
}