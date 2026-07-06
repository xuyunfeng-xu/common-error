package com.xyf.common.error.spi;

import com.xyf.common.error.code.ErrorDetail;

/**
 * 异常翻译器
 * SDK 不提供默认实现，由宿主决定翻译后的异常类型。
 */
@FunctionalInterface
public interface ExceptionTranslator {

    /**
     * 将 ErrorDetail 翻译为运行时异常
     *
     * @param detail 错误详情
     * @return 翻译后的运行时异常
     */
    RuntimeException translate(ErrorDetail detail);
}