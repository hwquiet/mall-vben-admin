package com.taichu.yingjiguanli.modules.sys.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户创建请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class UserCreateDTO {

    /**
     * 用户名
     */
    @NotBlank(message = "{validation.username.not-blank}")
    @Size(min = 3, max = 50, message = "{validation.username.size}")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "{validation.username.pattern}")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "{validation.password.not-blank}")
    @Size(min = 6, max = 100, message = "{validation.password.size}")
    private String password;

    /**
     * 真实姓名
     */
    @Size(max = 50, message = "{validation.real-name.size}")
    private String realName;

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "{validation.phone.pattern}")
    private String phone;

    /**
     * 邮箱
     */
    @Pattern(regexp = "^[\\w-]+(\\.[\\w-]+)*@[\\w-]+(\\.[\\w-]+)+$", message = "{validation.email.pattern}")
    private String email;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 状态 (0禁用 1启用)
     */
    private Integer status = 1;

    /**
     * 角色ID列表
     */
    private List<Long> roleIds;
}
