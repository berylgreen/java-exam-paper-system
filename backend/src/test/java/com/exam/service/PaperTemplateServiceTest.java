package com.exam.service;

import com.exam.dto.PaperTemplateConfigDTO;
import com.exam.dto.PaperTemplateDTO;
import com.exam.dto.PaperTemplateRequest;
import com.exam.entity.PaperTemplate;
import com.exam.repository.PaperTemplateRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaperTemplateServiceTest {

    @Mock
    private PaperTemplateRepository templateRepository;

    private ObjectMapper objectMapper;
    private PaperTemplateService templateService;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();
        templateService = new PaperTemplateService(templateRepository, objectMapper);
    }

    @Test
    void testCreateTemplateAndSetDefault() {
        PaperTemplateConfigDTO config = PaperTemplateConfigDTO.builder()
                .durationMinutes(90)
                .singleChoiceCount(10)
                .singleChoiceScore(3)
                .fillBlankCount(5)
                .fillBlankScore(2)
                .programmingCount(2)
                .chapters(List.of("第1章 Java概述与环境", "第2章 JAVA编程基本功"))
                .build();

        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("  期中测试模板  ")
                .description("期中考试使用")
                .isDefault(true)
                .config(config)
                .build();

        when(templateRepository.existsByName("期中测试模板")).thenReturn(false);
        when(templateRepository.save(any(PaperTemplate.class))).thenAnswer(inv -> {
            PaperTemplate entity = inv.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        PaperTemplateDTO result = templateService.create(req);

        verify(templateRepository).clearDefaultFlag();
        assertEquals(1L, result.getId());
        assertEquals("期中测试模板", result.getName());
        assertTrue(result.getIsDefault());
        assertEquals(90, result.getConfig().getDurationMinutes());
        assertEquals(10, result.getConfig().getSingleChoiceCount());
        assertEquals(2, result.getConfig().getChapters().size());
    }

    @Test
    void testCreateDuplicateNameThrows() {
        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("标准期末考试")
                .config(new PaperTemplateConfigDTO())
                .build();

        when(templateRepository.existsByName("标准期末考试")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> templateService.create(req));
        assertTrue(ex.getMessage().contains("已存在"));
        verify(templateRepository, never()).save(any());
    }

    @Test
    void testUpdateTemplate() throws Exception {
        PaperTemplate existing = PaperTemplate.builder()
                .id(2L)
                .name("旧模板")
                .description("旧描述")
                .isDefault(false)
                .configJson(objectMapper.writeValueAsString(new PaperTemplateConfigDTO()))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        PaperTemplateConfigDTO updatedConfig = PaperTemplateConfigDTO.builder()
                .durationMinutes(60)
                .singleChoiceCount(20)
                .singleChoiceScore(5)
                .programmingCount(0)
                .build();

        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("随堂测验")
                .description("纯选择")
                .isDefault(true)
                .config(updatedConfig)
                .build();

        when(templateRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(templateRepository.existsByNameAndIdNot("随堂测验", 2L)).thenReturn(false);
        when(templateRepository.save(any(PaperTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        PaperTemplateDTO dto = templateService.update(2L, req);

        verify(templateRepository).clearDefaultFlag();
        assertEquals("随堂测验", dto.getName());
        assertTrue(dto.getIsDefault());
        assertEquals(60, dto.getConfig().getDurationMinutes());
        assertEquals(20, dto.getConfig().getSingleChoiceCount());
    }

    @Test
    void testSetDefault() throws Exception {
        PaperTemplate existing = PaperTemplate.builder()
                .id(3L)
                .name("模板B")
                .isDefault(false)
                .configJson(objectMapper.writeValueAsString(new PaperTemplateConfigDTO()))
                .build();

        when(templateRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(templateRepository.save(any(PaperTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        PaperTemplateDTO dto = templateService.setDefault(3L);

        verify(templateRepository).clearDefaultFlag();
        ArgumentCaptor<PaperTemplate> captor = ArgumentCaptor.forClass(PaperTemplate.class);
        verify(templateRepository).save(captor.capture());
        assertTrue(captor.getValue().getIsDefault());
        assertTrue(dto.getIsDefault());
    }

    @Test
    void testDeleteNotFoundThrows() {
        when(templateRepository.existsById(99L)).thenReturn(false);
        assertThrows(RuntimeException.class, () -> templateService.delete(99L));
    }

    @Test
    void testExportAll() throws Exception {
        PaperTemplateConfigDTO config = PaperTemplateConfigDTO.builder()
                .durationMinutes(90)
                .singleChoiceCount(10)
                .build();
        PaperTemplate entity = PaperTemplate.builder()
                .id(1L)
                .name("标准期末考试")
                .description("期末模板")
                .isDefault(true)
                .configJson(objectMapper.writeValueAsString(config))
                .build();

        when(templateRepository.findAllByOrderByIsDefaultDescUpdatedAtDesc()).thenReturn(List.of(entity));

        List<PaperTemplateRequest> exported = templateService.exportAll();
        assertEquals(1, exported.size());
        assertEquals("标准期末考试", exported.get(0).getName());
        assertEquals("期末模板", exported.get(0).getDescription());
        assertTrue(exported.get(0).getIsDefault());
        assertEquals(90, exported.get(0).getConfig().getDurationMinutes());
    }

    @Test
    void testImportAllMergeMode() throws Exception {
        PaperTemplate existing = PaperTemplate.builder()
                .id(1L)
                .name("标准期末考试")
                .description("旧描述")
                .isDefault(true)
                .configJson(objectMapper.writeValueAsString(new PaperTemplateConfigDTO()))
                .build();

        PaperTemplateRequest updateReq = PaperTemplateRequest.builder()
                .name("标准期末考试")
                .description("新描述")
                .isDefault(false)
                .config(new PaperTemplateConfigDTO())
                .build();
        PaperTemplateRequest createReq = PaperTemplateRequest.builder()
                .name("随堂测验")
                .description("新增模板")
                .isDefault(true)
                .config(new PaperTemplateConfigDTO())
                .build();

        when(templateRepository.findByName("标准期末考试")).thenReturn(Optional.of(existing));
        when(templateRepository.findByName("随堂测验")).thenReturn(Optional.empty());
        when(templateRepository.save(any(PaperTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> result = templateService.importAll(List.of(updateReq, createReq), false);

        verify(templateRepository).clearDefaultFlag();
        verify(templateRepository, never()).deleteAll();
        assertEquals(1, result.get("createdCount"));
        assertEquals(1, result.get("updatedCount"));
        assertEquals(2, result.get("totalCount"));
        assertEquals("新描述", existing.getDescription());
        assertFalse(existing.getIsDefault());
    }

    @Test
    void testImportAllReplaceMode() {
        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("期中考试")
                .description("替换导入")
                .isDefault(true)
                .config(new PaperTemplateConfigDTO())
                .build();

        when(templateRepository.save(any(PaperTemplate.class))).thenAnswer(inv -> inv.getArgument(0));

        Map<String, Object> result = templateService.importAll(List.of(req), true);

        verify(templateRepository).deleteAll();
        verify(templateRepository).flush();
        assertEquals(1, result.get("createdCount"));
        assertEquals(0, result.get("updatedCount"));
        assertEquals(1, result.get("totalCount"));
    }
}
