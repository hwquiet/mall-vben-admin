package com.taichu.yingjiguanli.modules.sys.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户更新请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class UserUpdateDTO {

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
    private Integer status;

    /**
     * 角色ID列表
     */
    private List<Long> roleIds;
}
