package com.taichu.yingjiguanli.common;

import lombok.Getter;

/**
 * 业务异常
 *
 * <p>messageKey 为国际化消息键，由全局异常处理器按当前请求语言解析；
 * 若消息键不存在则直接展示该字符串（兼容直接传入中文文案的写法）。</p>
 *
 * @author CX
 * @since 2026-01-13
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private final int code;

    /**
     * 国际化消息键（或直接使用的文案）
     */
    private final String messageKey;

    /**
     * 消息参数
     */
    private final Object[] args;

    /**
     * 构造函数（默认错误码 500）
     *
     * @param messageKey 国际化消息键
     * @param args       消息参数
     */
    public BusinessException(String messageKey, Object... args) {
        this(500, messageKey, args);
    }

    /**
     * 构造函数（自定义错误码）
     *
     * @param code       错误码
     * @param messageKey 国际化消息键
     * @param args       消息参数
     */
    public BusinessException(int code, String messageKey, Object... args) {
        super(messageKey);
        this.code = code;
        this.messageKey = messageKey;
        this.args = args;
    }
}
