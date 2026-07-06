package com.xyf.common.error.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 错误提取配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorExtractConfig {

    /**
     * RPC 响应类名
     */
    private String className;

    /**
     * 错误码字段
     */
    private String codeField;

    /**
     * 错误信息字段
     */
    private String messageField;

    /**
     * 请求成功的错误码
     */
    private String successCode = "0";
}