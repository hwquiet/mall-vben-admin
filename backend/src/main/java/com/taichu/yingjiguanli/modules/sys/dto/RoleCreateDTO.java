package com.taichu.yingjiguanli.modules.sys.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 角色创建请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class RoleCreateDTO {

    /**
     * 角色名称
     */
    @NotBlank(message = "{validation.role-name.not-blank}")
    @Size(max = 50, message = "{validation.role-name.size}")
    private String roleName;

    /**
     * 角色编码
     */
    @NotBlank(message = "{validation.role-code.not-blank}")
    @Size(max = 50, message = "{validation.role-code.size}")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]*$", message = "{validation.role-code.pattern}")
    private String roleCode;

    /**
     * 数据权限范围
     * 1-全部数据 2-本部门数据 3-本部门及下级 4-仅本人数据 5-自定义
     */
    private Integer dataScope = 1;

    /**
     * 排序 (前端字段名为 orderNum)
     */
    @JsonProperty("orderNum")
    private Integer sort = 0;

    /**
     * 状态 (0禁用 1启用)
     */
    private Integer status = 1;

    /**
     * 备注
     */
    @Size(max = 255, message = "{validation.remark.size}")
    private String remark;

    /**
     * 菜单ID列表
     */
    private List<Long> menuIds;

    /**
     * 部门ID列表 (数据权限为自定义时使用)
     */
    private List<Long> deptIds;
}
