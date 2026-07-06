package com.xyf.common.error.format;

import com.xyf.common.error.match.MatchContext;

/**
 * 格式化器接口（原 IFormatter，去掉 I 前缀）
 */
public interface Formatter {

    String format(String template, String startPlaceholder, String endPlaceholder, MatchContext matchContext);
}