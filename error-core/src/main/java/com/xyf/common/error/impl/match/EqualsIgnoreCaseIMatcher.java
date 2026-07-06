package com.xyf.common.error.impl.match;

import com.xyf.common.error.match.MatchContext;
import com.xyf.common.error.match.IMatcher;

import java.util.Objects;

/**
 * 忽略大小写相等
 */
public class EqualsIgnoreCaseIMatcher implements IMatcher {

    @Override
    public MatchContext match(String rule, String value) {
        return MatchContext.builder().match(equalsIgnoreCase(rule, value)).build();
    }

    private boolean equalsIgnoreCase(String rule, String value) {
        if (Objects.isNull(value) && Objects.isNull(rule)) {
            return true;
        }
        if (Objects.isNull(value) || Objects.isNull(rule)) {
            return false;
        }
        return value.equalsIgnoreCase(rule);
    }
}