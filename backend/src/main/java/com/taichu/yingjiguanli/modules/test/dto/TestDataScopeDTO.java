package com.taichu.yingjiguanli.modules.test.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 数据权限测试 - 创建/更新 DTO
 *
 * @author CX
 * @since 2026-01-16
 */
@Data
public class TestDataScopeDTO {

    /**
     * 标题
     */
    @NotBlank(message = "{validation.title.not-blank}")
    @Size(max = 100, message = "{validation.title.size}")
    private String title;

    /**
     * 内容
     */
    @Size(max = 500, message = "{validation.content.size}")
    private String content;
}
