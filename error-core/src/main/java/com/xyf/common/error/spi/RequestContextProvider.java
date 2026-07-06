package com.xyf.common.error.spi;

/**
 * 请求上下文提供者
 * 宿主应用可注入基于 RequestContextHolder、ThreadLocal 或其他机制的实现。
 */
@FunctionalInterface
public interface RequestContextProvider {

    /**
     * 当前请求标识（一般是 URI），供白/黑名单匹配；可返回 null。
     *
     * @return 当前请求标识，或 null
     */
    String getCurrentRequest();
}