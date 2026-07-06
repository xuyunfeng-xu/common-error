package com.xyf.common.error.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 错误转换配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorConvertConfig {

    /**
     * 请求白名单列表（正则表达式）
     */
    private List<String> requestWhiteList;

    /**
     * 请求黑名单列表（正则表达式）
     */
    private List<String> requestBlackList;

    /**
     * 错误匹配配置
     * ！！！要求所有配置项都匹配才允许转换
     */
    private List<ErrorMatchConfig> matchConfigList;

    /**
     * 错误格式化配置
     * ！！！仅格式化申明的错误元素（该配置），没有申明的则继承原来的错误元素
     */
    private List<ErrorFormatConfig> formatConfigList;
}