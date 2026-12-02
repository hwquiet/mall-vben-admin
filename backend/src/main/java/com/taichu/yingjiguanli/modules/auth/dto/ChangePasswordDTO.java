package com.taichu.yingjiguanli.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码请求 DTO
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Data
public class ChangePasswordDTO {

    /**
     * 旧密码
     */
    @NotBlank(message = "{validation.old-password.not-blank}")
    private String oldPassword;

    /**
     * 新密码
     */
    @NotBlank(message = "{validation.new-password.not-blank}")
    @Size(min = 6, max = 100, message = "{validation.new-password.size}")
    private String newPassword;
}
