package com.exam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 自动组卷规则配置 DTO（序列化存入 PaperTemplate.configJson）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PaperTemplateConfigDTO {

    /** 考试科目名称（答题纸展示） */
    @Builder.Default
    private String subjectName = "";

    /** 考试时长 (分钟) */
    @Builder.Default
    private Integer durationMinutes = 120;

    /** 各题型数量 */
    @Builder.Default
    private Integer singleChoiceCount = 15;

    @Builder.Default
    private Integer multipleChoiceCount = 0;

    @Builder.Default
    private Integer trueFalseCount = 0;

    @Builder.Default
    private Integer fillBlankCount = 5;

    @Builder.Default
    private Integer shortAnswerCount = 2;

    @Builder.Default
    private Integer programmingCount = 3;

    /** 各题型每题分值（programmingScore 为空表示采用动态计分规则） */
    @Builder.Default
    private Integer singleChoiceScore = 2;

    @Builder.Default
    private Integer multipleChoiceScore = 4;

    @Builder.Default
    private Integer trueFalseScore = 2;

    @Builder.Default
    private Integer fillBlankScore = 2;

    @Builder.Default
    private Integer shortAnswerScore = 5;

    private Integer programmingScore;

    /** 默认考到第几章（用于快捷章节选择） */
    @Builder.Default
    private Integer maxChapter = 7;

    /** 章节范围 (为空则从全部章节抽取) */
    @Builder.Default
    private List<String> chapters = new ArrayList<>();

    /** 难度比例: 简单/中等/困难 (百分比) */
    @Builder.Default
    private Integer easyPercent = 30;

    @Builder.Default
    private Integer mediumPercent = 50;

    @Builder.Default
    private Integer hardPercent = 20;

    /** 来源比例: 课后习题/网络来源 (百分比) */
    @Builder.Default
    private Integer textbookPercent = 80;

    @Builder.Default
    private Integer networkPercent = 20;

    /** 是否必须包含项目题 */
    @Builder.Default
    private Boolean mustIncludeProject = true;

    /** 是否分别指定每道编程题的章节 */
    @Builder.Default
    private Boolean specificProgrammingChapters = true;

    /** 每道编程题对应的章节列表 */
    @Builder.Default
    private List<String> programmingQuestionChapters = new ArrayList<>();

    /** 每道编程题对应的自定义分值列表（元素为 null 表示沿用默认/动态分值） */
    @Builder.Default
    private List<Integer> programmingQuestionScores = new ArrayList<>();
}
