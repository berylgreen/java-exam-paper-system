package com.exam.config;

import com.exam.dto.PaperTemplateConfigDTO;
import com.exam.entity.*;
import com.exam.enums.*;
import com.exam.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 数据初始化器 — 首次启动时从 JSON 文件加载基础章节、题库及默认组卷模板
 *
 * 题库数据存放在 resources/questions.json
 * 可直接使用导出的 JSON 文件替换此文件来更新题库，重启即可重新初始化。
 */
@Slf4j
@Component
@org.springframework.context.annotation.Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final QuestionRepository qRepo;
    private final ChapterRepository chapterRepository;
    private final PaperTemplateRepository paperTemplateRepository;
    private final ObjectMapper objectMapper;
    private final MetadataConfig metadataConfig;

    @Override
    public void run(String... args) {
        initQuestionBankIfEmpty();
        initDefaultTemplatesIfEmpty();
    }

    private void initQuestionBankIfEmpty() {
        if (qRepo.count() > 0) {
            log.info("题库已存在，跳过题库初始化");
            return;
        }

        log.info("从 metadata.json 初始化基础章节...");
        for (MetadataConfig.ChapterPreset cp : metadataConfig.getChapters()) {
            if (chapterRepository.findByName(cp.getName()).isEmpty()) {
                chapterRepository.save(Chapter.builder().name(cp.getName()).sortOrder(cp.getSortOrder()).build());
            }
        }

        log.info("开始从 JSON 文件初始化题库...");

        List<Question> allQuestions = loadQuestions("questions.json");
        qRepo.saveAll(allQuestions);
        log.info("题库初始化完成，共 {} 道题", allQuestions.size());
    }

    private void initDefaultTemplatesIfEmpty() {
        if (paperTemplateRepository.count() > 0) {
            return;
        }
        try {
            List<Chapter> allChapters = chapterRepository.findAllByOrderBySortOrderAsc();
            Pattern chapterNumPattern = Pattern.compile("^第(\\d+)章");

            List<String> defaultChapters = allChapters.stream()
                    .map(Chapter::getName)
                    .filter(name -> {
                        Matcher m = chapterNumPattern.matcher(name);
                        if (!m.find()) return false;
                        int num = Integer.parseInt(m.group(1));
                        return num >= 1 && num <= 7;
                    })
                    .collect(Collectors.toList());

            String ch2 = allChapters.stream().map(Chapter::getName).filter(n -> n.startsWith("第2章")).findFirst().orElse("");
            String ch3 = allChapters.stream().map(Chapter::getName).filter(n -> n.startsWith("第3章")).findFirst().orElse("");
            String ch7 = allChapters.stream().map(Chapter::getName).filter(n -> n.startsWith("第7章")).findFirst().orElse("");
            List<String> progChapters = new ArrayList<>();
            if (!ch2.isEmpty()) progChapters.add(ch2);
            if (!ch3.isEmpty()) progChapters.add(ch3);
            if (!ch7.isEmpty()) progChapters.add(ch7);

            PaperTemplateConfigDTO defaultConfig = PaperTemplateConfigDTO.builder()
                    .durationMinutes(120)
                    .singleChoiceCount(15).singleChoiceScore(2)
                    .multipleChoiceCount(0).multipleChoiceScore(4)
                    .trueFalseCount(0).trueFalseScore(2)
                    .fillBlankCount(5).fillBlankScore(2)
                    .shortAnswerCount(0).shortAnswerScore(10)
                    .codeReadingCount(2).codeReadingScore(5)
                    .programmingCount(3).programmingScore(null)
                    .maxChapter(7)
                    .chapters(defaultChapters)
                    .easyPercent(30).mediumPercent(50).hardPercent(20)
                    .textbookPercent(80).networkPercent(20)
                    .mustIncludeProject(true)
                    .specificProgrammingChapters(true)
                    .programmingQuestionChapters(progChapters)
                    .build();

            PaperTemplate template = PaperTemplate.builder()
                    .name("标准期末考试")
                    .description("默认期末试卷组卷规则：单选15题、填空5题、程序分析2题、编程3题（含项目题），覆盖第1-7章。")
                    .isDefault(true)
                    .configJson(objectMapper.writeValueAsString(defaultConfig))
                    .build();
            paperTemplateRepository.save(template);
            log.info("初始化默认组卷模板完成: {}", template.getName());
        } catch (Exception e) {
            log.error("初始化默认组卷模板失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 从 classpath 中的 JSON 文件加载题目列表
     */
    private List<Question> loadQuestions(String filename) {
        try {
            InputStream is = new ClassPathResource(filename).getInputStream();
            List<Map<String, Object>> rawList = objectMapper.readValue(is, new TypeReference<>() {});
            List<Question> questions = new ArrayList<>();
            Map<String, Chapter> chapterCache = new HashMap<>();

            for (Map<String, Object> raw : rawList) {
                // options 字段：JSON 文件中存储为数组，需转回 JSON 字符串存入数据库
                String optionsStr = null;
                Object opts = raw.get("options");
                if (opts != null) {
                    optionsStr = objectMapper.writeValueAsString(opts);
                }

                String chapterName = (String) raw.get("chapter");
                Chapter chapter = null;
                if (chapterName != null && !chapterName.trim().isEmpty()) {
                    chapter = chapterCache.computeIfAbsent(chapterName, name -> {
                        return chapterRepository.findByName(name)
                                .orElseThrow(() -> new IllegalArgumentException("未知的章节名: " + name + "，请先在 metadata.json 中预设"));
                    });
                }

                Question q = Question.builder()
                        .type(QuestionType.valueOf((String) raw.get("type")))
                        .chapter(chapter)
                        .difficulty(Difficulty.valueOf((String) raw.get("difficulty")))
                        .content((String) raw.get("content"))
                        .options(optionsStr)
                        .answer((String) raw.get("answer"))
                        .explanation((String) raw.get("explanation"))
                        .defaultScore((Integer) raw.get("defaultScore"))
                        .source((String) raw.get("source"))
                        .projectPath((String) raw.get("projectPath"))
                        .answerProjectPath((String) raw.get("answerProjectPath"))
                        .build();
                questions.add(q);
            }
            return questions;
        } catch (Exception e) {
            log.error("加载题库文件 {} 失败: {}", filename, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

}
