package com.xyf.common.error.impl.format;

import com.xyf.common.error.format.Formatter;
import com.xyf.common.error.match.MatchContext;
import org.apache.commons.collections4.CollectionUtils;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * 按捕获序列编号进行格式化 - MessageFormat.format
 * (1)(2)(3(4)(5))?
 */
public class SequenceFormatter implements Formatter {

    /**
     * @param template        xxx{1}xxxx{4}
     * @param startPlaceholder 起始占位符
     * @param endPlaceholder   结束占位符
     * @param matchContext     匹配上下文
     * @return 格式化结果
     */
    @Override
    public String format(String template, String startPlaceholder, String endPlaceholder, MatchContext matchContext) {
        List<String> catchArgumentList = matchContext.getCatchArgumentList();
        if (CollectionUtils.isEmpty(catchArgumentList)) {
            return template;
        }
        List<String> sequence = new ArrayList<>(catchArgumentList);
        sequence.add(0, matchContext.getOrigin());
        return MessageFormat.format(template, sequence.toArray());
    }
}