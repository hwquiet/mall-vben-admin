package com.taichu.yingjiguanli.modules.sys.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 部门创建请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class DeptCreateDTO {

    /**
     * 父部门ID (0为顶级部门)
     */
    private Long parentId;

    /**
     * 部门名称
     */
    @NotBlank(message = "{validation.dept-name.not-blank}")
    @Size(max = 50, message = "{validation.dept-name.size}")
    private String deptName;

    /**
     * 负责人
     */
    @Size(max = 50, message = "{validation.leader.size}")
    private String leader;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "{validation.dept-phone.size}")
    private String phone;

    /**
     * 排序 (前端字段名为 orderNum)
     */
    @JsonProperty("orderNum")
    private Integer sort;

    /**
     * 状态 (0禁用 1启用)
     */
    private Integer status;
}
