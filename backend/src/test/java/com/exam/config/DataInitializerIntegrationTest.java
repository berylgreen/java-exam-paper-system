package com.exam.config;

import com.exam.dto.PaperTemplateConfigDTO;
import com.exam.enums.Difficulty;
import com.exam.enums.QuestionType;
import com.exam.repository.ChapterRepository;
import com.exam.repository.PaperTemplateRepository;
import com.exam.repository.QuestionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证 metadata.json 与 questions.json 可通过 DataInitializer 完整反序列化并入库。
 */
@SpringBootTest(properties = {
                "spring.datasource.url=jdbc:h2:mem:init_test_db;DB_CLOSE_DELAY=-1",
                "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class DataInitializerIntegrationTest {

        @Autowired
        private QuestionRepository questionRepository;

        @Autowired
        private ChapterRepository chapterRepository;

        @Autowired
        private PaperTemplateRepository paperTemplateRepository;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private MetadataConfig metadataConfig;

        @Autowired
        private JdbcTemplate jdbcTemplate;

        @BeforeEach
        void cleanUp() {
                questionRepository.deleteAll();
                paperTemplateRepository.deleteAll();
                chapterRepository.deleteAll();
        }

        @Test
        void shouldLoadAllMetadataChaptersAndQuestionsWithoutError() {
                DataInitializer initializer = new DataInitializer(
                                questionRepository,
                                chapterRepository,
                                paperTemplateRepository,
                                objectMapper,
                                metadataConfig,
                                jdbcTemplate);

                initializer.run();

                assertThat(chapterRepository.count()).isEqualTo(15);
                assertThat(questionRepository.count()).isEqualTo(1067);

                long studentMaterialCount = questionRepository.findAll().stream()
                                .filter(q -> "AI生成依据学生材料".equals(q.getSource()))
                                .count();
                assertThat(studentMaterialCount).isEqualTo(446);

                long distinctTypes = questionRepository.findAll().stream()
                                .filter(q -> "AI生成依据学生材料".equals(q.getSource()))
                                .map(q -> q.getType())
                                .distinct()
                                .count();
                assertThat(distinctTypes).isEqualTo(QuestionType.values().length);

                var comprehensiveQuestions = questionRepository.findAll().stream()
                                .filter(q -> q.getChapter() != null && "第13章 综合项目".equals(q.getChapter().getName()))
                                .toList();
                assertThat(comprehensiveQuestions).hasSize(122);
                assertThat(comprehensiveQuestions).noneMatch(q -> q.getDifficulty() == Difficulty.HARD);
                assertThat(comprehensiveQuestions.stream().map(q -> q.getType()).distinct().count())
                                .isEqualTo(QuestionType.values().length);

                var ch14Questions = questionRepository.findAll().stream()
                                .filter(q -> q.getChapter() != null
                                                && "第14章 AI辅助编程与Git".equals(q.getChapter().getName()))
                                .toList();
                assertThat(ch14Questions).hasSize(79);
                assertThat(ch14Questions).noneMatch(q -> q.getDifficulty() == Difficulty.HARD);
                assertThat(ch14Questions.stream().map(q -> q.getType()).distinct().count())
                                .isEqualTo(QuestionType.values().length);

                var lab2026Questions = questionRepository.findAll().stream()
                                .filter(q -> "2026实验原题".equals(q.getSource()))
                                .toList();
                assertThat(lab2026Questions).hasSize(17);
                assertThat(lab2026Questions).allMatch(
                                q -> q.getDifficulty() == Difficulty.EASY && q.getType() == QuestionType.PROGRAMMING);

                var similarLabQuestions = questionRepository.findAll().stream()
                                .filter(q -> "2026实验原题同类型题".equals(q.getSource()))
                                .toList();
                assertThat(similarLabQuestions).hasSize(102);
                assertThat(similarLabQuestions).allMatch(q -> q.getType() == QuestionType.PROGRAMMING);

                // 验证 templates.json 已加载并入库
                var templates = paperTemplateRepository.findAll();
                assertThat(templates).isNotEmpty();
                assertThat(templates).anyMatch(t -> Boolean.TRUE.equals(t.getIsDefault()));
                assertThat(templates).anyMatch(t -> "标准期末考试".equals(t.getName()));
        }

        @Test
        void shouldMigrateLegacyCodeReadingQuestionsAndTemplates() throws Exception {
                jdbcTemplate.update("INSERT INTO chapter (name, sort_order) VALUES (?, ?)", "第1章 Java简介", 1);
                Long chapterId = jdbcTemplate.queryForObject("SELECT id FROM chapter WHERE name = ?", Long.class, "第1章 Java简介");

                jdbcTemplate.update(
                                "INSERT INTO question (type, chapter_id, difficulty, content, answer, default_score, source) VALUES (?, ?, ?, ?, ?, ?, ?)",
                                "CODE_READING", chapterId, "MEDIUM", "阅读代码并写出输出", "输出 42", 5, "课后习题原题");

                String legacyConfig = "{\"singleChoiceCount\":15,\"shortAnswerCount\":0,\"shortAnswerScore\":10,\"codeReadingCount\":2,\"codeReadingScore\":5,\"programmingCount\":3}";
                jdbcTemplate.update(
                                "INSERT INTO paper_template (name, description, is_default, config_json, created_at, updated_at) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
                                "历史模板", "含程序分析2题", true, legacyConfig);

                DataInitializer initializer = new DataInitializer(
                                questionRepository,
                                chapterRepository,
                                paperTemplateRepository,
                                objectMapper,
                                metadataConfig,
                                jdbcTemplate);
                initializer.run();

                var questions = questionRepository.findAll();
                assertThat(questions).hasSize(1);
                assertThat(questions.get(0).getType()).isEqualTo(QuestionType.SHORT_ANSWER);

                var templates = paperTemplateRepository.findAll();
                assertThat(templates).hasSize(1);
                assertThat(templates.get(0).getDescription()).isEqualTo("含简答2题");
                assertThat(templates.get(0).getConfigJson()).doesNotContain("codeReading");

                PaperTemplateConfigDTO cfg = objectMapper.readValue(templates.get(0).getConfigJson(), PaperTemplateConfigDTO.class);
                assertThat(cfg.getShortAnswerCount()).isEqualTo(2);
                assertThat(cfg.getShortAnswerScore()).isEqualTo(5);
        }
}
