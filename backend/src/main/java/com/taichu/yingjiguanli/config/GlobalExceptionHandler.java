package com.taichu.yingjiguanli.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.taichu.yingjiguanli.common.ApiResponse;
import com.taichu.yingjiguanli.common.BusinessException;
import com.taichu.yingjiguanli.common.i18n.I18nService;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * @author CX
 * @since 2026-01-13
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final I18nService i18nService;

    /**
     * 处理未登录异常
     */
    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleNotLoginException(NotLoginException e) {
        String messageKey = switch (e.getType()) {
            case NotLoginException.NOT_TOKEN -> "error.auth.not-token";
            case NotLoginException.INVALID_TOKEN -> "error.auth.invalid-token";
            case NotLoginException.TOKEN_TIMEOUT -> "error.auth.token-timeout";
            case NotLoginException.BE_REPLACED -> "error.auth.be-replaced";
            case NotLoginException.KICK_OUT -> "error.auth.kick-out";
            default -> "error.auth.not-login";
        };
        String message = i18nService.getMessage(messageKey, "未登录");
        log.warn("未登录异常: type={}, message={}", e.getType(), message);
        return ApiResponse.error(401, message);
    }

    /**
     * 处理无权限异常
     */
    @ExceptionHandler(NotPermissionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleNotPermissionException(NotPermissionException e) {
        String message = i18nService.getMessage(
                "error.auth.no-permission", "无权限: {0}", e.getPermission());
        log.warn("无权限异常: permission={}, message={}", e.getPermission(), message);
        return ApiResponse.error(403, message);
    }

    /**
     * 处理无角色异常
     */
    @ExceptionHandler(NotRoleException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiResponse<Void> handleNotRoleException(NotRoleException e) {
        String message = i18nService.getMessage(
                "error.auth.no-role", "无角色: {0}", e.getRole());
        log.warn("无角色异常: role={}, message={}", e.getRole(), message);
        return ApiResponse.error(403, message);
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        String message = i18nService.getMessage(
                e.getMessageKey(), e.getMessageKey(), e.getArgs());
        log.warn("业务异常: code={}, message={}", e.getCode(), message);
        return ApiResponse.error(e.getCode(), message);
    }

    /**
     * 处理参数校验异常（@Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": "
                        + i18nService.resolveMessage(error.getDefaultMessage()))
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return ApiResponse.error(400, message);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleBindException(BindException e) {
        String message = e.getFieldErrors().stream()
                .map(error -> error.getField() + ": "
                        + i18nService.resolveMessage(error.getDefaultMessage()))
                .collect(Collectors.joining(", "));
        log.warn("绑定异常: {}", message);
        return ApiResponse.error(400, message);
    }

    /**
     * 处理约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath() + ": "
                        + i18nService.resolveMessage(v.getMessage()))
                .collect(Collectors.joining(", "));
        log.warn("约束违反: {}", message);
        return ApiResponse.error(400, message);
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return ApiResponse.error(500,
                i18nService.getMessage("error.system", "系统异常，请稍后重试"));
    }
}
