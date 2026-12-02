package com.taichu.yingjiguanli.modules.sys.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 用户状态更新请求 DTO
 *
 * @author CX
 * @since 2026-01-13
 */
@Data
public class UserStatusDTO {

    /**
     * 状态 (0禁用 1启用)
     */
    @NotNull(message = "{validation.status.not-null}")
    @Min(value = 0, message = "{validation.status.range}")
    @Max(value = 1, message = "{validation.status.range}")
    private Integer status;
}
