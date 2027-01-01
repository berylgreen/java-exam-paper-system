package com.exam.service;

import com.exam.config.AiProperties;
import com.exam.dto.PaperDTO;
import com.exam.enums.QuestionType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 试卷评分标准 AI 生成服务
 */
@Service
@RequiredArgsConstructor
public class GradingRubricAiService {

    private final ObjectMapper objectMapper;
    private final AiProperties aiProperties;
    private final RestTemplateBuilder restTemplateBuilder;
    private RestTemplate restTemplate;

    public String generateRubric(PaperDTO paper) {
        validateConfig();

        RestTemplate restTemplate = getRestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", aiProperties.getModel());
        body.put("stream", false);
        // 不强制使用 json_object，因为我们需要的是一篇排版良好的 Markdown 文档
        body.put("messages", List.of(
                Map.of("role", "system", "content", buildSystemPrompt()),
                Map.of("role", "user", "content", buildUserPrompt(paper))
        ));

        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化 AI 请求失败", e);
        }

        try {
            String rawBody = restTemplate.postForObject(
                    normalizeBaseUrl(aiProperties.getBaseUrl()) + "/chat/completions",
                    new HttpEntity<>(jsonBody, headers),
                    String.class
            );
            return parseAiResponse(rawBody);
        } catch (org.springframework.web.client.RestClientResponseException e) {
            int statusCode = e.getStatusCode().value();
            if (statusCode == 401) {
                throw new RuntimeException("AI 服务调用失败：API Key 错误或无效，请检查配置。");
            } else if (statusCode == 429) {
                throw new RuntimeException("AI 服务调用失败：请求过于频繁或额度已用尽。");
            } else {
                throw new RuntimeException("AI 服务响应异常 (状态码 " + statusCode + ")：" + e.getResponseBodyAsString(), e);
            }
        } catch (RestClientException e) {
            throw new RuntimeException("AI 服务网络异常或不可达: " + e.getMessage(), e);
        }
    }

    private void validateConfig() {
        if (aiProperties.getBaseUrl() == null || aiProperties.getBaseUrl().isBlank()) {
            throw new RuntimeException("AI 服务地址未配置");
        }
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().isBlank()) {
            throw new RuntimeException("AI 服务密钥未配置");
        }
    }

    private RestTemplate getRestTemplate() {
        if (restTemplate == null) {
            long timeoutMillis = aiProperties.getTimeout() > 0 ? aiProperties.getTimeout() : 600000;
            restTemplate = restTemplateBuilder
                    .setConnectTimeout(Duration.ofMillis(timeoutMillis))
                    .setReadTimeout(Duration.ofMillis(timeoutMillis))
                    .build();
        }
        return restTemplate;
    }

    private String buildSystemPrompt() {
        return """
                你是 Java 程序设计基础课程主讲教师，请按给定大题顺序生成可直接打印的 Markdown《评分标准及参考答案细则》。

                ## 硬性约束
                1. 不输出文档总标题、开场白、结语、“总分汇总”、“阅卷补充说明”、Markdown 表格或 HTML 标签，直接从 `## 一、...` 开始。
                2. 严格沿用输入的大题标题、大题顺序和组内 `1..N` 小题编号；未出现的题型不输出。
                3. 所有给分点与扣分分值必须为正整数（严禁出现 0.5 分等小数分），且简答题与编程题各得分点分值之和必须严格等于该题总分。

                ## 各题型统一模板（严格遵守，不得更换版式）

                ### 1. 客观题（单选题 / 多选题 / 判断题 / 填空题）
                不逐题解析；每行 5 题横向排列，题间双空格分隔（判断用 `对`/`错`，填空代码用行内代码），末尾附一行统一评分标准：
                ```markdown
                ## {大题序号}、{题型名称}（共{N}题，共{S}分）

                1. A  2. B  3. C  4. D  5. A
                6. B  7. C  8. D  9. A  10. B

                **评分标准**：每题{单题分值}分，答对得分，错答/漏答/未作答不得分。（填空题补充：代码拼写与大小写须正确，中文等价表述酌情给分。）
                ```

                ### 2. 简答题（答案与采分点合一）
                ```markdown
                ## {大题序号}、简答题（共{N}题，共{S}分）

                ### 第1题（{score}分）
                **参考答案与给分点**：
                1. 要点一的准确表述。（2分）
                2. 要点二的准确表述。（3分）
                **扣分说明**：意思相近酌情给分；漏答或概念错误按对应采分点扣分。
                ```

                ### 3. 编程题（代码分段标分 + 精简清单）
                ````markdown
                ## {大题序号}、编程题（共{N}题，共{S}分）

                ### 第1题（{score}分）
                **参考代码**：
                ```java
                // 【步骤1：核心模块一（6分）】
                // 【步骤2：核心模块二（8分）】
                // 【步骤3：异常与边界处理（4分）】
                ```
                **评分标准**：
                - **核心模块一（6分）**：说明给分条件与主要扣分情形。
                - **核心模块二（8分）**：说明给分条件与主要扣分情形。
                - **异常与边界处理（4分）**：说明给分条件与主要扣分情形。
                - **代码规范与运行（2分）**：命名规范、逻辑清晰、能正常编译运行。
                ````
                """;
    }

    private String buildUserPrompt(PaperDTO paper) {
        StringBuilder sb = new StringBuilder();
        sb.append("试卷名称：").append(paper.getTitle()).append("\n");
        sb.append("总分：").append(paper.getTotalScore()).append("\n");
        sb.append("考试时长：").append(paper.getDurationMinutes()).append("分钟\n\n");
        sb.append("以下是按最终导出试卷顺序分组后的全部大题与题目信息（请严格保持大题顺序与大题内小题编号一致）：\n\n");

        // 与试卷 Word/PDF 导出保持完全一致的大题顺序和组内顺序
        QuestionType[] typeOrder = {
                QuestionType.SINGLE_CHOICE, QuestionType.MULTIPLE_CHOICE,
                QuestionType.TRUE_FALSE, QuestionType.FILL_BLANK,
                QuestionType.SHORT_ANSWER, QuestionType.PROGRAMMING
        };
        String[] sectionNums = {"一", "二", "三", "四", "五", "六", "七"};

        List<PaperDTO.PaperQuestionDTO> sortedQuestions = paper.getQuestions().stream()
                .sorted(Comparator.comparing(
                        pq -> pq.getQuestionOrder() != null ? pq.getQuestionOrder() : Integer.MAX_VALUE))
                .collect(Collectors.toList());

        Map<QuestionType, List<PaperDTO.PaperQuestionDTO>> grouped = sortedQuestions.stream()
                .collect(Collectors.groupingBy(
                        pq -> pq.getQuestion().getType(),
                        LinkedHashMap::new,
                        Collectors.toList()));

        int sectionIdx = 0;
        for (QuestionType type : typeOrder) {
            List<PaperDTO.PaperQuestionDTO> questions = grouped.get(type);
            if (questions == null || questions.isEmpty()) {
                continue;
            }
            int sectionScore = questions.stream()
                    .mapToInt(pq -> pq.getScore() != null ? pq.getScore() : 0)
                    .sum();
            String sectionNo = sectionIdx < sectionNums.length
                    ? sectionNums[sectionIdx]
                    : String.valueOf(sectionIdx + 1);
            sb.append("## ").append(sectionNo).append("、").append(type.getLabel())
                    .append("（共").append(questions.size()).append("题，共").append(sectionScore).append("分）\n\n");

            for (int i = 0; i < questions.size(); i++) {
                PaperDTO.PaperQuestionDTO pq = questions.get(i);
                sb.append(i + 1).append(". [").append(type.getLabel()).append("] ");
                sb.append("（").append(pq.getScore()).append("分）\n");
                sb.append("题干：").append(pq.getQuestion().getContent()).append("\n");
                if (pq.getQuestion().getAnswer() != null) {
                    sb.append("简要答案：").append(pq.getQuestion().getAnswer()).append("\n");
                }
                sb.append("\n");
            }
            sectionIdx++;
        }
        return sb.toString();
    }

    private String parseAiResponse(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            throw new RuntimeException("AI 服务未返回结果");
        }

        try {
            JsonNode raw = objectMapper.readTree(rawBody);
            JsonNode choicesNode = raw.get("choices");
            if (choicesNode == null || !choicesNode.isArray() || choicesNode.isEmpty()) {
                throw new RuntimeException("AI 返回结果缺少 choices");
            }
            JsonNode choiceNode = choicesNode.get(0);
            JsonNode contentNode = choiceNode.path("message").get("content");
            if (contentNode != null && contentNode.isTextual()) {
                return contentNode.asText();
            }
            return rawBody;
        } catch (Exception e) {
            throw new RuntimeException("解析 AI 返回内容失败", e);
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
