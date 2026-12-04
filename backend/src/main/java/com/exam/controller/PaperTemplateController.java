package com.exam.controller;

import com.exam.dto.PaperTemplateDTO;
import com.exam.dto.PaperTemplateRequest;
import com.exam.service.PaperTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 自动组卷规则模板管理 API
 */
@Slf4j
@RestController
@RequestMapping("/api/paper-templates")
@RequiredArgsConstructor
public class PaperTemplateController {

    private final PaperTemplateService templateService;

    /** 获取所有模板 */
    @GetMapping
    public List<PaperTemplateDTO> list() {
        return templateService.findAll();
    }

    /** 获取单个模板详情 */
    @GetMapping("/{id}")
    public PaperTemplateDTO getById(@PathVariable("id") Long id) {
        return templateService.findById(id);
    }

    /** 新建模板 */
    @PostMapping
    public PaperTemplateDTO create(@RequestBody PaperTemplateRequest request) {
        log.info("[API] POST /api/paper-templates name={}", request.getName());
        return templateService.create(request);
    }

    /** 更新模板 */
    @PutMapping("/{id}")
    public PaperTemplateDTO update(@PathVariable("id") Long id, @RequestBody PaperTemplateRequest request) {
        log.info("[API] PUT /api/paper-templates/{} name={}", id, request.getName());
        return templateService.update(id, request);
    }

    /** 设为默认模板 */
    @PutMapping("/{id}/default")
    public PaperTemplateDTO setDefault(@PathVariable("id") Long id) {
        log.info("[API] PUT /api/paper-templates/{}/default", id);
        return templateService.setDefault(id);
    }

    /** 删除模板 */
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable("id") Long id) {
        log.info("[API] DELETE /api/paper-templates/{}", id);
        templateService.delete(id);
        return Map.of("message", "模板已删除");
    }
}
