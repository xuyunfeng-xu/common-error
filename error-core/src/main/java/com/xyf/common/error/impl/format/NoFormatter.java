package com.xyf.common.error.impl.format;

import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.match.MatchContext;

/**
 * 无格式化
 */
public class NoFormatter implements Formatter {

    @Override
    public String format(String template, String startPlaceholder, String endPlaceholder, MatchContext matchContext) {
        return template;
    }
}