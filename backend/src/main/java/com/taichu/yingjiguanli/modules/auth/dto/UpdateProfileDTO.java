package com.taichu.yingjiguanli.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新个人资料请求 DTO
 *
 * <p>仅允许用户修改自己的基础资料，部门、角色、状态等字段不在修改范围内。</p>
 *
 * @author hwquiet
 * @since 2026-12-02
 */
@Data
public class UpdateProfileDTO {

    /**
     * 真实姓名
     */
    @NotBlank(message = "{validation.real-name.not-blank}")
    @Size(max = 50, message = "{validation.real-name.size}")
    private String realName;

    /**
     * 手机号 (允许为空，填写时必须符合格式)
     */
    @Pattern(
            regexp = "^$|^1[3-9]\\d{9}$",
            message = "{validation.phone.pattern}"
    )
    private String phone;

    /**
     * 邮箱 (允许为空，填写时必须符合格式)
     */
    @Pattern(
            regexp = "^$|^[\\w-]+(\\.[\\w-]+)*@[\\w-]+(\\.[\\w-]+)+$",
            message = "{validation.email.pattern}"
    )
    private String email;
}
