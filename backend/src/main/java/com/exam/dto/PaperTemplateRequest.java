package com.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建 / 更新组卷规则模板请求 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperTemplateRequest {

    /** 模板名称 */
    private String name;

    /** 模板描述 */
    private String description;

    /** 是否设为默认模板 */
    private Boolean isDefault;

    /** 规则配置 */
    private PaperTemplateConfigDTO config;
}
