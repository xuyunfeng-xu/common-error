package com.xyf.common.error.impl.format;

import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.match.MatchContext;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * 按参数名称进行格式化 - String.replace
 */
public class NameFormatter implements Formatter {

    /**
     * @param template         **name**
     * @param startPlaceholder  起始占位符
     * @param endPlaceholder    结束占位符
     * @param matchContext      匹配上下文
     * @return 格式化结果
     */
    @Override
    public String format(String template, String startPlaceholder, String endPlaceholder, MatchContext matchContext) {
        Map<String, String> catchArgumentMap = matchContext.getCatchArgumentMap();
        if (MapUtils.isEmpty(catchArgumentMap)) {
            return template;
        }
        String formatted = template;
        for (String argument : catchArgumentMap.keySet()) {
            if (catchArgumentMap.get(argument) == null) {
                continue;
            }
            formatted = formatted.replace(startPlaceholder + argument + endPlaceholder, matchContext.getCatchArgumentMap().get(argument));
        }
        return formatted;
    }
}