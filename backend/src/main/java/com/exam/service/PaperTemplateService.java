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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    /** 导出全部模板（与 templates.json 种子结构一致） */
    public List<PaperTemplateRequest> exportAll() {
        return templateRepository.findAllByOrderByIsDefaultDescUpdatedAtDesc()
                .stream()
                .map(entity -> PaperTemplateRequest.builder()
                        .name(entity.getName())
                        .description(entity.getDescription() != null ? entity.getDescription() : "")
                        .isDefault(Boolean.TRUE.equals(entity.getIsDefault()))
                        .config(deserializeConfig(entity.getConfigJson()))
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 导入模板列表
     *
     * @param requests 模板配置列表
     * @param replace  true=清空后全量替换；false=按模板名合并（同名更新、新名新增）
     */
    @Transactional
    public Map<String, Object> importAll(List<PaperTemplateRequest> requests, boolean replace) {
        if (requests == null || requests.isEmpty()) {
            throw new RuntimeException("导入文件为空或不包含任何模板");
        }

        // 先校验并按名称去重（保留最后一条），避免中途失败产生脏写
        Map<String, PaperTemplateRequest> deduplicated = new LinkedHashMap<>();
        for (int i = 0; i < requests.size(); i++) {
            PaperTemplateRequest req = requests.get(i);
            if (req == null) {
                throw new RuntimeException("第 " + (i + 1) + " 条模板数据为空");
            }
            String name = validateAndTrimName(req.getName());
            PaperTemplateConfigDTO config = validateConfig(req.getConfig());
            deduplicated.put(name, PaperTemplateRequest.builder()
                    .name(name)
                    .description(req.getDescription() != null ? req.getDescription().trim() : "")
                    .isDefault(Boolean.TRUE.equals(req.getIsDefault()))
                    .config(config)
                    .build());
        }

        List<PaperTemplateRequest> normalized = new ArrayList<>(deduplicated.values());
        String defaultName = normalized.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsDefault()))
                .map(PaperTemplateRequest::getName)
                .findFirst()
                .orElse(null);

        if (replace) {
            templateRepository.deleteAll();
            templateRepository.flush();
        } else if (defaultName != null) {
            templateRepository.clearDefaultFlag();
        }

        int createdCount = 0;
        int updatedCount = 0;
        for (PaperTemplateRequest item : normalized) {
            boolean itemIsDefault = item.getName().equals(defaultName);
            String configJson = serializeConfig(item.getConfig());

            if (!replace) {
                Optional<PaperTemplate> existingOpt = templateRepository.findByName(item.getName());
                if (existingOpt.isPresent()) {
                    PaperTemplate existing = existingOpt.get();
                    existing.setDescription(item.getDescription());
                    existing.setConfigJson(configJson);
                    if (defaultName != null) {
                        existing.setIsDefault(itemIsDefault);
                    }
                    templateRepository.save(existing);
                    updatedCount++;
                    continue;
                }
            }

            PaperTemplate entity = PaperTemplate.builder()
                    .name(item.getName())
                    .description(item.getDescription())
                    .isDefault(itemIsDefault)
                    .configJson(configJson)
                    .build();
            templateRepository.save(entity);
            createdCount++;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("createdCount", createdCount);
        result.put("updatedCount", updatedCount);
        result.put("totalCount", createdCount + updatedCount);
        return result;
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
