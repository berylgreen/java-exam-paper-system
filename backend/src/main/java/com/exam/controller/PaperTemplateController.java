package com.exam.controller;

import com.exam.dto.PaperTemplateDTO;
import com.exam.dto.PaperTemplateRequest;
import com.exam.service.PaperTemplateService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.util.DefaultIndenter;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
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
    private final ObjectMapper objectMapper;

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

    /** 导出全部模板为 templates.json 文件下载 */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTemplates() throws Exception {
        log.info("[API] GET /api/paper-templates/export");
        List<PaperTemplateRequest> exportData = templateService.exportAll();
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter();
        printer.indentArraysWith(DefaultIndenter.SYSTEM_LINEFEED_INSTANCE);
        byte[] json = objectMapper.writer(printer).writeValueAsBytes(exportData);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=templates.json")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    /** 导入模板 JSON 文件（默认按模板名合并；replace=true 时全量替换） */
    @PostMapping("/import")
    public Map<String, Object> importTemplates(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "replace", defaultValue = "false") boolean replace) throws Exception {
        log.info("[API] POST /api/paper-templates/import replace={}", replace);
        List<PaperTemplateRequest> requests = objectMapper.readValue(
                file.getInputStream(), new TypeReference<>() {});
        Map<String, Object> stats = templateService.importAll(requests, replace);
        int created = (int) stats.get("createdCount");
        int updated = (int) stats.get("updatedCount");
        int total = (int) stats.get("totalCount");

        String message = replace
                ? "已替换导入 " + total + " 个模板"
                : "导入完成：新增 " + created + " 个，更新 " + updated + " 个";

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("count", total);
        response.put("createdCount", created);
        response.put("updatedCount", updated);
        response.put("message", message);
        return response;
    }
}
