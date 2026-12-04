package com.exam.service;

import com.exam.dto.PaperTemplateConfigDTO;
import com.exam.dto.PaperTemplateDTO;
import com.exam.dto.PaperTemplateRequest;
import com.exam.entity.PaperTemplate;
import com.exam.repository.PaperTemplateRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 自动组卷规则模板业务服务
 */
@Service
@RequiredArgsConstructor
public class PaperTemplateService {

    private final PaperTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;

    /** 获取全部模板列表（默认模板置顶） */
    public List<PaperTemplateDTO> findAll() {
        return templateRepository.findAllByOrderByIsDefaultDescUpdatedAtDesc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /** 根据 ID 获取单个模板 */
    public PaperTemplateDTO findById(Long id) {
        PaperTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模板不存在: id=" + id));
        return toDTO(template);
    }

    /** 新建模板 */
    @Transactional
    public PaperTemplateDTO create(PaperTemplateRequest request) {
        String name = validateAndTrimName(request.getName());
        if (templateRepository.existsByName(name)) {
            throw new RuntimeException("模板名称已存在: " + name);
        }
        PaperTemplateConfigDTO config = validateConfig(request.getConfig());

        boolean setAsDefault = Boolean.TRUE.equals(request.getIsDefault());
        if (setAsDefault) {
            templateRepository.clearDefaultFlag();
        }

        PaperTemplate entity = PaperTemplate.builder()
                .name(name)
                .description(request.getDescription() != null ? request.getDescription().trim() : "")
                .isDefault(setAsDefault)
                .configJson(serializeConfig(config))
                .build();

        PaperTemplate saved = templateRepository.save(entity);
        return toDTO(saved);
    }

    /** 更新模板 */
    @Transactional
    public PaperTemplateDTO update(Long id, PaperTemplateRequest request) {
        PaperTemplate entity = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模板不存在: id=" + id));

        String name = validateAndTrimName(request.getName());
        if (templateRepository.existsByNameAndIdNot(name, id)) {
            throw new RuntimeException("模板名称已存在: " + name);
        }
        PaperTemplateConfigDTO config = validateConfig(request.getConfig());

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            templateRepository.clearDefaultFlag();
            entity.setIsDefault(true);
        } else if (request.getIsDefault() != null) {
            entity.setIsDefault(false);
        }

        entity.setName(name);
        entity.setDescription(request.getDescription() != null ? request.getDescription().trim() : "");
        entity.setConfigJson(serializeConfig(config));

        PaperTemplate saved = templateRepository.save(entity);
        return toDTO(saved);
    }

    /** 设为默认模板 */
    @Transactional
    public PaperTemplateDTO setDefault(Long id) {
        PaperTemplate entity = templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("模板不存在: id=" + id));

        templateRepository.clearDefaultFlag();
        entity.setIsDefault(true);
        PaperTemplate saved = templateRepository.save(entity);
        return toDTO(saved);
    }

    /** 删除模板 */
    @Transactional
    public void delete(Long id) {
        if (!templateRepository.existsById(id)) {
            throw new RuntimeException("模板不存在: id=" + id);
        }
        templateRepository.deleteById(id);
    }

    private String validateAndTrimName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            throw new RuntimeException("模板名称不能为空");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() > 100) {
            throw new RuntimeException("模板名称不能超过 100 个字符");
        }
        return trimmed;
    }

    private PaperTemplateConfigDTO validateConfig(PaperTemplateConfigDTO config) {
        if (config == null) {
            throw new RuntimeException("模板规则配置不能为空");
        }
        return config;
    }

    private String serializeConfig(PaperTemplateConfigDTO config) {
        try {
            return objectMapper.writeValueAsString(config);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化模板配置失败: " + e.getMessage(), e);
        }
    }

    private PaperTemplateConfigDTO deserializeConfig(String configJson) {
        try {
            return objectMapper.readValue(configJson, PaperTemplateConfigDTO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("解析模板配置失败: " + e.getMessage(), e);
        }
    }

    private PaperTemplateDTO toDTO(PaperTemplate entity) {
        return PaperTemplateDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .isDefault(entity.getIsDefault())
                .config(deserializeConfig(entity.getConfigJson()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
