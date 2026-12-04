package com.exam.repository;

import com.exam.entity.PaperTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 自动组卷规则模板仓储接口
 */
@Repository
public interface PaperTemplateRepository extends JpaRepository<PaperTemplate, Long> {

    /** 查询全部模板（默认模板置顶，其余按更新时间倒序） */
    List<PaperTemplate> findAllByOrderByIsDefaultDescUpdatedAtDesc();

    /** 根据名称查找模板 */
    Optional<PaperTemplate> findByName(String name);

    /** 检查模板名称是否已存在 */
    boolean existsByName(String name);

    /** 检查除指定 ID 外是否存在同名模板 */
    boolean existsByNameAndIdNot(String name, Long id);

    /** 清除当前默认模板标记 */
    @Modifying
    @Query("UPDATE PaperTemplate t SET t.isDefault = false WHERE t.isDefault = true")
    void clearDefaultFlag();
}
