package com.exam.config;

import com.exam.enums.Difficulty;
import com.exam.enums.QuestionType;
import com.exam.repository.ChapterRepository;
import com.exam.repository.PaperTemplateRepository;
import com.exam.repository.QuestionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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

        @Test
        void shouldLoadAllMetadataChaptersAndQuestionsWithoutError() {
                DataInitializer initializer = new DataInitializer(
                                questionRepository,
                                chapterRepository,
                                paperTemplateRepository,
                                objectMapper,
                                metadataConfig);

                initializer.run();

                assertThat(chapterRepository.count()).isEqualTo(15);
                assertThat(questionRepository.count()).isEqualTo(939);

                long studentMaterialCount = questionRepository.findAll().stream()
                                .filter(q -> "AI生成依据学生材料".equals(q.getSource()))
                                .count();
                assertThat(studentMaterialCount).isEqualTo(337);

                long distinctTypes = questionRepository.findAll().stream()
                                .filter(q -> "AI生成依据学生材料".equals(q.getSource()))
                                .map(q -> q.getType())
                                .distinct()
                                .count();
                assertThat(distinctTypes).isEqualTo(QuestionType.values().length);

                var comprehensiveQuestions = questionRepository.findAll().stream()
                                .filter(q -> q.getChapter() != null && "第13章 综合项目".equals(q.getChapter().getName()))
                                .toList();
                assertThat(comprehensiveQuestions).hasSize(72);
                assertThat(comprehensiveQuestions).noneMatch(q -> q.getDifficulty() == Difficulty.HARD);
                assertThat(comprehensiveQuestions.stream().map(q -> q.getType()).distinct().count())
                                .isEqualTo(QuestionType.values().length);

                var ch14Questions = questionRepository.findAll().stream()
                                .filter(q -> q.getChapter() != null
                                                && "第14章 AI辅助编程与Git".equals(q.getChapter().getName()))
                                .toList();
                assertThat(ch14Questions).hasSize(49);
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
}
