package com.xyf.common.error.exception;

import com.xyf.common.error.code.ErrorDetail;
import lombok.Getter;

/**
 * 基础异常，预期新版错误码的异常都继承自该异常
 */
@Getter
public class BaseException extends RuntimeException {

    private final ErrorDetail errorDetail;

    public BaseException(ErrorDetail errorDetail) {
        this.errorDetail = errorDetail;
    }

    @Override
    public String toString() {
        return errorDetail == null ? super.toString() : errorDetail.getMessage();
    }
}