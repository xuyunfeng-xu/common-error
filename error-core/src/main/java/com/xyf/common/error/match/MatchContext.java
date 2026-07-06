package com.xyf.common.error.match;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 匹配上下文
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchContext {

    /**
     * 是否匹配
     */
    private boolean match;

    /**
     * 原始值
     */
    private String origin;

    /**
     * 参数列表（按捕获组顺序）
     */
    private List<String> catchArgumentList;

    /**
     * 含变量名的参数 map（命名捕获组）
     */
    private Map<String, String> catchArgumentMap;

    public static MatchContext success() {
        return MatchContext.builder().match(true).build();
    }

    public static MatchContext failed() {
        return MatchContext.builder().match(false).build();
    }
}