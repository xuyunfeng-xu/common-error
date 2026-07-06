package com.xyf.common.error.impl.format;

import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.match.MatchContext;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

/**
 * 默认格式化 - String.format
 */
public class DefaultFormatter implements Formatter {

    @Override
    public String format(String template, String startPlaceholder, String endPlaceholder, MatchContext matchContext) {
        List<String> catchArgumentList = matchContext.getCatchArgumentList();
        if (CollectionUtils.isEmpty(catchArgumentList)) {
            return template;
        }
        return String.format(template, catchArgumentList.toArray());
    }
}