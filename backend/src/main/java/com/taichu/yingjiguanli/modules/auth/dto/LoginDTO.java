package com.taichu.yingjiguanli.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class LoginDTO {

    /**
     * 用户名
     */
    @NotBlank(message = "{validation.username.not-blank}")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "{validation.password.not-blank}")
    private String password;
}
