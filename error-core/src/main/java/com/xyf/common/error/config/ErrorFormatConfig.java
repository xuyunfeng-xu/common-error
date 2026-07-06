package com.xyf.common.error.config;

import com.xyf.common.error.code.ErrorElement;
import com.xyf.common.error.enums.FormatType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 错误格式化配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorFormatConfig {

    /**
     * 指定格式化的错误元素
     */
    private ErrorElement target = ErrorElement.MESSAGE;

    /**
     * 格式化类型，默认不格式化，即输出原始值
     */
    private FormatType formatType = FormatType.NO_FORMAT;

    /**
     * 格式化模版，如果不指定模版，默认使用原始值作为模块，即在原始值上进行修改，通常有「加密」动作
     */
    private String formatTemplate;

    /**
     * 格式化时，指定起止占位符
     */
    private String startPlaceholder = "";
    private String endPlaceholder = "";
}