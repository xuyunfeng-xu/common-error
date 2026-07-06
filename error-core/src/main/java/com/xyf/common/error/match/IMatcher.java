package com.xyf.common.error.match;

/**
 * 匹配器接口
 */
public interface IMatcher {

    /**
     * 判断传入值是否匹配某个规则
     *
     * @param rule  规则
     * @param value 值
     * @return 匹配结果
     */
    MatchContext match(String rule, String value);
}