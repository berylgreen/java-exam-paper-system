package com.exam.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 自动组卷规则模板响应 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperTemplateDTO {

    private Long id;

    private String name;

    private String description;

    private Boolean isDefault;

    private PaperTemplateConfigDTO config;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
