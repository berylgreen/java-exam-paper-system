package com.exam.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;

/**
 * 自动组卷请求 DTO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AutoGenerateRequest {
    /** 试卷标题 */
    private String title;

    /** 考试科目名称 */
    private String subjectName;

    /** 考试时长 (分钟) */
    private Integer durationMinutes = 120;

    /** 单选题数量 */
    private Integer singleChoiceCount = 10;

    /** 多选题数量 */
    private Integer multipleChoiceCount = 0;

    /** 判断题数量 */
    private Integer trueFalseCount = 0;

    /** 填空题数量 */
    private Integer fillBlankCount = 5;

    /** 简答题数量 */
    private Integer shortAnswerCount = 2;

    /** 编程题数量 */
    private Integer programmingCount = 3;

    /** 单选题每题分值 */
    private Integer singleChoiceScore;

    /** 多选题每题分值 */
    private Integer multipleChoiceScore;

    /** 判断题每题分值 */
    private Integer trueFalseScore;

    /** 填空题每题分值 */
    private Integer fillBlankScore;

    /** 简答题每题分值 */
    private Integer shortAnswerScore;

    /** 编程题每题分值（如果统一设置） */
    private Integer programmingScore;

    /** 章节范围 (为空则从全部章节抽取) */
    private List<String> chapters;

    /** 是否指定每一道编程题的章节 */
    private Boolean specificProgrammingChapters = false;

    /** 每一道编程题对应的章节列表 (长度应等于 programmingCount) */
    private List<String> programmingQuestionChapters;

    /** 每一道编程题对应的自定义分值列表 (元素为空或 <=0 时回退统一/默认分值) */
    private List<Integer> programmingQuestionScores;

    /** 难度比例: 简单/中等/困难 (百分比，总和应为100) */
    private Integer easyPercent = 30;
    private Integer mediumPercent = 50;
    private Integer hardPercent = 20;

    /** 来源比例 (百分比，总和应为100) */
    private Integer textbookPercent = 80;
    private Integer networkPercent = 20;

    /** 是否必须有一题带项目题 */
    private Boolean mustIncludeProject = true;
}
