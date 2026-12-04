package com.exam.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 自动组卷规则模板实体
 */
@Entity
@Table(name = "paper_template")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 模板名称（唯一） */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** 模板描述 */
    @Column(length = 500)
    private String description;

    /** 是否为默认模板 */
    @Column(nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    /** 组卷规则配置 JSON */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String configJson;

    /** 创建时间 */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /** 更新时间 */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (isDefault == null) {
            isDefault = false;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
