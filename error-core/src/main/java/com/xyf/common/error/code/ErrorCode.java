package com.xyf.common.error.code;

import lombok.Getter;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 结构化错误码
 */
@Getter
public class ErrorCode {

    private static final Pattern PATTERN = Pattern.compile("^(([A-Z0-9]+)-(([A-Z0-9]+)-)?)?([A-Z])(\\d{2})(\\d{2})(\\d{2})$");
    private static final String FULL_SEQ_FORMATTER = "%s%s%s";

    // 应用
    private final String app;

    // 功能模块
    private final String module;

    // 一级宏观错误码（责任方）
    private final String firstLevelCode;

    // 二级宏观错误码（分类）
    private final String secondLevelCode;

    // 三级宏观错误码（分类）
    private final String thirdLevelCode;

    // 错误序列
    private final String seq;

    /**
     * 获取完整错误序列（包含二级宏观错误码、三级宏观错误码和错误序列），做错误的比较判断时，可以使用该方法。
     * 1. 某些场景下二三级宏观错误码是不必要的（不需要分类），为保证错误码的规范性，在给错误分配序列时，依然需要填充宏观错误码部分
     * 2. 如无特殊的错误分类判断的需要，可以直接使用完整错误序列（无论是否有实际意义的二三宏观错误码分类设计）
     * @return 完整错误序列
     */
    public String getFullSeq() {
        return String.format(FULL_SEQ_FORMATTER, secondLevelCode, thirdLevelCode, seq);
    }

    private ErrorCode(String app, String module, String firstLevelCode, String secondLevelCode, String thirdLevelCode, String seq) {
        this.app = app;
        this.module = module;
        this.firstLevelCode = firstLevelCode;
        this.secondLevelCode = secondLevelCode;
        this.thirdLevelCode = thirdLevelCode;
        this.seq = seq;
    }

    /**
     * 解析错误码
     * @param express 错误码表达式
     * @return 错误码实例
     */
    public static ErrorCode parse(String express) {
        Matcher matcher = PATTERN.matcher(express);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid error code format: " + express);
        }
        String app = matcher.group(2);
        String module = matcher.group(4);
        String firstLevelCode = matcher.group(5);
        String secondLevelCode = matcher.group(6);
        String thirdLevelCode = matcher.group(7);
        String seq = matcher.group(8);
        return new ErrorCode(app, module, firstLevelCode, secondLevelCode, thirdLevelCode, seq);
    }

    @Override
    public int hashCode() {
        return Objects.hash(app, module, firstLevelCode, secondLevelCode, thirdLevelCode, seq);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ErrorCode errorCode = (ErrorCode) o;
        return Objects.equals(app, errorCode.app)
                && Objects.equals(module, errorCode.module)
                && Objects.equals(firstLevelCode, errorCode.firstLevelCode)
                && Objects.equals(secondLevelCode, errorCode.secondLevelCode)
                && Objects.equals(thirdLevelCode, errorCode.thirdLevelCode)
                && Objects.equals(seq, errorCode.seq);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (app != null) {
            sb.append(app).append('-');
        }
        if (module != null) {
            sb.append(module).append('-');
        }
        return sb.append(firstLevelCode).append(secondLevelCode).append(thirdLevelCode).append(seq).toString();
    }
}