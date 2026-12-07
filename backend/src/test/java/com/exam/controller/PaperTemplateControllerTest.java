package com.exam.controller;

import com.exam.dto.PaperTemplateConfigDTO;
import com.exam.dto.PaperTemplateDTO;
import com.exam.dto.PaperTemplateRequest;
import com.exam.service.PaperTemplateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaperTemplateController.class)
@ActiveProfiles("test")
public class PaperTemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PaperTemplateService templateService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testListTemplates() throws Exception {
        PaperTemplateDTO dto = PaperTemplateDTO.builder()
                .id(1L)
                .name("标准期末考试")
                .isDefault(true)
                .config(new PaperTemplateConfigDTO())
                .build();

        when(templateService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/paper-templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("标准期末考试"))
                .andExpect(jsonPath("$[0].isDefault").value(true));
    }

    @Test
    void testCreateTemplate() throws Exception {
        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("随堂测验")
                .description("快速测验")
                .isDefault(false)
                .config(new PaperTemplateConfigDTO())
                .build();

        PaperTemplateDTO dto = PaperTemplateDTO.builder()
                .id(2L)
                .name("随堂测验")
                .description("快速测验")
                .isDefault(false)
                .config(req.getConfig())
                .build();

        when(templateService.create(any(PaperTemplateRequest.class))).thenReturn(dto);

        mockMvc.perform(post("/api/paper-templates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("随堂测验"));
    }

    @Test
    void testUpdateAndSetDefaultAndDelete() throws Exception {
        PaperTemplateRequest req = PaperTemplateRequest.builder()
                .name("更新后模板")
                .config(new PaperTemplateConfigDTO())
                .build();

        PaperTemplateDTO updated = PaperTemplateDTO.builder()
                .id(2L)
                .name("更新后模板")
                .isDefault(true)
                .config(req.getConfig())
                .build();

        when(templateService.update(eq(2L), any(PaperTemplateRequest.class))).thenReturn(updated);
        when(templateService.setDefault(2L)).thenReturn(updated);
        doNothing().when(templateService).delete(2L);

        mockMvc.perform(put("/api/paper-templates/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("更新后模板"));

        mockMvc.perform(put("/api/paper-templates/2/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isDefault").value(true));

        mockMvc.perform(delete("/api/paper-templates/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("模板已删除"));
    }

    @Test
    void testExportAndImportTemplates() throws Exception {
        PaperTemplateRequest seed = PaperTemplateRequest.builder()
                .name("标准期末考试")
                .description("期末模板")
                .isDefault(true)
                .config(new PaperTemplateConfigDTO())
                .build();

        when(templateService.exportAll()).thenReturn(List.of(seed));

        mockMvc.perform(get("/api/paper-templates/export"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=templates.json"))
                .andExpect(jsonPath("$[0].name").value("标准期末考试"));

        byte[] content = objectMapper.writeValueAsString(List.of(seed)).getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "templates.json", MediaType.APPLICATION_JSON_VALUE, content);

        when(templateService.importAll(any(), anyBoolean()))
                .thenReturn(Map.of("createdCount", 1, "updatedCount", 0, "totalCount", 1));

        mockMvc.perform(multipart("/api/paper-templates/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }
}
