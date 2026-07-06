package com.xyf.common.error.impl;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * 字段反射提取器
 */
public class ReflectExtractor {

    /**
     * 从对象中提取指定字段的值
     *
     * @param obj       目标对象
     * @param fieldName 字段名
     * @return 字段值的字符串表示，提取失败返回 null
     */
    public static String extractFieldValue(Object obj, String fieldName) {
        if (obj == null || fieldName == null) {
            return null;
        }

        try {
            // 如果是 Map 类型
            if (obj instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) obj;
                Object value = map.get(fieldName);
                return value != null ? value.toString() : null;
            }

            // 如果是普通 Java 对象，使用反射获取字段值
            Class<?> clazz = obj.getClass();
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            return value != null ? value.toString() : null;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            // 字段不存在或访问失败
            return null;
        }
    }
}