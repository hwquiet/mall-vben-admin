package com.taichu.yingjiguanli.modules.sys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 重置密码请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class ResetPasswordDTO {

    /**
     * 新密码
     */
    @NotBlank(message = "{validation.new-password.not-blank}")
    @Size(min = 6, max = 100, message = "{validation.new-password.size}")
    private String newPassword;
}
