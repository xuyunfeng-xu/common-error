package com.xyf.common.error.enums;

/**
 * 格式化类型
 */
public enum FormatType {

    /**
     * 无格式化
     */
    NO_FORMAT,

    /**
     * 默认格式化-前缀格式化，String.format
     */
    DEFAULT,

    /**
     * 根据传入序列的序号进行格式化 MessageFormat.format
     */
    BY_SEQUENCE,

    /**
     * 根据名称进行格式化，String.replace
     */
    BY_NAME,
}