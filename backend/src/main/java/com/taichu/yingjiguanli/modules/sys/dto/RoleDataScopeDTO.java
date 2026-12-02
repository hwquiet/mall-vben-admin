package com.taichu.yingjiguanli.modules.sys.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 角色数据权限设置请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class RoleDataScopeDTO {

    /**
     * 数据权限范围
     * 1-全部数据 2-本部门数据 3-本部门及下级 4-仅本人数据 5-自定义
     */
    @NotNull(message = "{validation.data-scope.not-null}")
    @Min(value = 1, message = "{validation.data-scope.range}")
    @Max(value = 5, message = "{validation.data-scope.range}")
    private Integer dataScope;

    /**
     * 部门ID列表 (数据权限为自定义时使用)
     */
    private List<Long> deptIds;
}
