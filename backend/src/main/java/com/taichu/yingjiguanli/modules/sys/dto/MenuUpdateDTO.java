package com.taichu.yingjiguanli.modules.sys.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 菜单更新请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class MenuUpdateDTO {

    /**
     * 父菜单ID (0为顶级菜单)
     */
    private Long parentId;

    /**
     * 菜单名称
     */
    @Size(max = 50, message = "{validation.menu-name.size}")
    private String menuName;

    /**
     * 菜单类型 (0目录 1菜单 2按钮)
     */
    @Min(value = 0, message = "{validation.menu-type.range}")
    @Max(value = 2, message = "{validation.menu-type.range}")
    private Integer menuType;

    /**
     * 路由路径
     */
    @Size(max = 255, message = "{validation.path.size}")
    private String path;

    /**
     * 组件路径
     */
    @Size(max = 255, message = "{validation.component.size}")
    private String component;

    /**
     * 权限标识
     */
    @Size(max = 100, message = "{validation.permission.size}")
    private String permission;

    /**
     * 图标
     */
    @Size(max = 50, message = "{validation.icon.size}")
    private String icon;

    /**
     * 排序 (前端字段名为 orderNum)
     */
    @JsonProperty("orderNum")
    private Integer sort;

    /**
     * 是否可见 (0隐藏 1显示)
     */
    private Integer visible;

    /**
     * 状态 (0禁用 1启用)
     */
    private Integer status;
}
