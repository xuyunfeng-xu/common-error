package com.xyf.common.error.enums;

/**
 * 错误等级
 */
public enum ErrorLevel {

    /**
     * 严重错误，导致系统不可用
     */
    FATAL,

    /**
     * 普通错误，业务失败
     */
    ERROR,

    /**
     * 警告错误，当前系统判断无业务影响，但需要调用方关注若干事项
     * 1. 客户端升级
     * 2. 数据迁移
     * 3. 功能下线
     */
    WARNING,
}