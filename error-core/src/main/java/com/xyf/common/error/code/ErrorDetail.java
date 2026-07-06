package com.xyf.common.error.code;

import com.xyf.common.error.enums.ErrorLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 错误详情
 * <p>
 * 注意：code 字段始终为 String 类型。如需整数化，由宿主在 ExceptionTranslator 中完成。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDetail {

    /**
     * 错误等级
     */
    private ErrorLevel level;

    /**
     * 错误码
     */
    private String code;

    /**
     * 错误信息
     */
    private String message;

    /**
     * 错误信息上下文，用于 message 中占位符或正则表达式的替换
     */
    private Map<String, Object> messageContext;

    /**
     * 错误原因
     */
    private String reason;

    /**
     * 错误原因上下文，用于 reason 中占位符或正则表达式的替换
     */
    private Map<String, Object> reasonContext;

    /**
     * 建议信息
     */
    private String proposal;

    /**
     * 建议信息上下文，用于 proposal 中占位符或正则表达式的替换
     */
    private Map<String, Object> proposalContext;

    /**
     * 上游错误详情，如果需要，可以构建为错误栈
     */
    private ErrorDetail origin;

    public ErrorDetail(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 读取指定错误元素的值（取代原 getElement / @JSONField 方案，避免依赖 fastjson/jackson 注解）
     *
     * @param element 错误元素
     * @return 元素值
     */
    public String read(ErrorElement element) {
        if (element == null) {
            return this.message;
        }
        switch (element) {
            case MESSAGE:
                return this.message;
            case CODE:
                return this.code;
            default:
                return this.message;
        }
    }

    /**
     * 写入指定错误元素的值（取代原 setElement / @JSONField 方案）
     *
     * @param element 错误元素
     * @param value   元素值
     */
    public void write(ErrorElement element, String value) {
        if (element == null) {
            setMessage(value);
            return;
        }
        switch (element) {
            case MESSAGE:
                setMessage(value);
                return;
            case CODE:
                setCode(value);
                return;
            default:
                setMessage(value);
        }
    }

    /**
     * 手写浅拷贝（含 origin 链路递归），脱钩 fastjson 深拷贝
     *
     * @return 拷贝实例
     */
    public ErrorDetail copy() {
        ErrorDetail copied = ErrorDetail.builder()
                .level(this.level)
                .code(this.code)
                .message(this.message)
                .messageContext(this.messageContext)
                .reason(this.reason)
                .reasonContext(this.reasonContext)
                .proposal(this.proposal)
                .proposalContext(this.proposalContext)
                .origin(this.origin != null ? this.origin.copy() : null)
                .build();
        return copied;
    }
}