package com.exam.service;

import com.exam.dto.AutoGenerateRequest;
import com.exam.dto.PaperDTO;
import com.exam.entity.Chapter;
import com.exam.entity.Question;
import com.exam.enums.Difficulty;
import com.exam.enums.QuestionType;
import com.exam.repository.ExamPaperRepository;
import com.exam.repository.PaperQuestionRepository;
import com.exam.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExamPaperServiceTest {

    @Mock
    private ExamPaperRepository paperRepository;

    @Mock
    private PaperQuestionRepository paperQuestionRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private ExamPaperService examPaperService;

    private List<Question> mockSingleChoice;
    private List<Question> mockProgramming;

    @BeforeEach
    public void setup() {
        mockSingleChoice = new ArrayList<>();
        Chapter ch1 = Chapter.builder().id(1L).name("第1章").build();
        for (int i = 0; i < 10; i++) {
            Question q = Question.builder()
                    .id((long) i)
                    .type(QuestionType.SINGLE_CHOICE)
                    .chapter(ch1)
                    .difficulty(i < 5 ? Difficulty.EASY : Difficulty.MEDIUM)
                    .content("Question " + i)
                    .defaultScore(2)
                    .source(i % 2 == 0 ? "课后习题原题" : "网络")
                    .build();
            mockSingleChoice.add(q);
        }

        mockProgramming = new ArrayList<>();
        Question pq = Question.builder()
                .id(100L)
                .type(QuestionType.PROGRAMMING)
                .chapter(ch1)
                .difficulty(Difficulty.MEDIUM)
                .content("Programming 1")
                .defaultScore(10)
                .projectPath("path/to/project")
                .build();
        mockProgramming.add(pq);
    }

    @Test
    public void testPreviewGenerate_Success() {
        // Arrange
        AutoGenerateRequest request = new AutoGenerateRequest();
        request.setTitle("Auto Generated Test");
        request.setSingleChoiceCount(5);
        request.setMultipleChoiceCount(0);
        request.setTrueFalseCount(0);
        request.setFillBlankCount(0);
        request.setShortAnswerCount(0);
        request.setCodeReadingCount(0);
        request.setProgrammingCount(1);
        request.setEasyPercent(50);
        request.setMediumPercent(50);
        request.setHardPercent(0);
        request.setTextbookPercent(50);
        request.setNetworkPercent(50);
        request.setMustIncludeProject(true);

        when(questionRepository.findByType(QuestionType.SINGLE_CHOICE)).thenReturn(mockSingleChoice);
        when(questionRepository.findByType(QuestionType.PROGRAMMING)).thenReturn(mockProgramming);

        // Act
        PaperDTO result = examPaperService.previewGenerate(request);

        // Assert
        assertNotNull(result);
        assertEquals("Auto Generated Test", result.getTitle());
        assertEquals(6, result.getQuestions().size()); // 5 SC + 1 Programming
        
        long scCount = result.getQuestions().stream()
                .filter(q -> q.getScore() == 2) // Single Choice default score is passed as 2 to pickQuestions
                .count();
        assertEquals(5, scCount);
    }
    
    @Test
    public void testPreviewGenerate_InsufficientQuestions() {
        // Arrange
        AutoGenerateRequest request = new AutoGenerateRequest();
        request.setSingleChoiceCount(20); // More than available

        when(questionRepository.findByType(QuestionType.SINGLE_CHOICE)).thenReturn(mockSingleChoice);

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> {
            examPaperService.previewGenerate(request);
        });
        
        assertTrue(exception.getMessage().contains("不足"));
    }

    @Test
    public void testPreviewGenerate_SpecificProgrammingChaptersAndCustomScores() {
        Chapter ch8 = Chapter.builder().id(8L).name("第8章 输入输出流").build();
        Chapter ch9 = Chapter.builder().id(9L).name("第9章 图形用户界面").build();
        Chapter ch10 = Chapter.builder().id(10L).name("第10章 多线程").build();

        Question q8 = Question.builder()
                .id(201L).type(QuestionType.PROGRAMMING).chapter(ch8)
                .difficulty(Difficulty.EASY).content("IO编程题").defaultScore(10).build();
        Question q9 = Question.builder()
                .id(202L).type(QuestionType.PROGRAMMING).chapter(ch9)
                .difficulty(Difficulty.MEDIUM).content("GUI编程题").defaultScore(20).build();
        Question q10 = Question.builder()
                .id(203L).type(QuestionType.PROGRAMMING).chapter(ch10)
                .difficulty(Difficulty.HARD).content("多线程编程题").defaultScore(20).build();

        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第8章 输入输出流"))
                .thenReturn(List.of(q8));
        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第9章 图形用户界面"))
                .thenReturn(List.of(q9));
        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第10章 多线程"))
                .thenReturn(List.of(q10));

        AutoGenerateRequest request = new AutoGenerateRequest();
        request.setTitle("自定义编程题分值测试");
        request.setSingleChoiceCount(0);
        request.setMultipleChoiceCount(0);
        request.setTrueFalseCount(0);
        request.setFillBlankCount(0);
        request.setShortAnswerCount(0);
        request.setCodeReadingCount(0);
        request.setProgrammingCount(3);
        request.setProgrammingScore(15); // 统一分值应被单题自定义分值覆盖
        request.setMustIncludeProject(false);
        request.setSpecificProgrammingChapters(true);
        request.setProgrammingQuestionChapters(List.of("第8章 输入输出流", "第9章 图形用户界面", "第10章 多线程"));
        request.setProgrammingQuestionScores(List.of(12, 18, 25));

        PaperDTO result = examPaperService.previewGenerate(request);

        assertEquals(3, result.getQuestions().size());
        assertEquals(12, result.getQuestions().get(0).getScore());
        assertEquals(18, result.getQuestions().get(1).getScore());
        assertEquals(25, result.getQuestions().get(2).getScore());
        assertEquals(55, result.getTotalScore());
    }

    @Test
    public void testPreviewGenerate_PartialCustomProgrammingScoresFallback() {
        Chapter ch8 = Chapter.builder().id(8L).name("第8章 输入输出流").build();
        Chapter ch9 = Chapter.builder().id(9L).name("第9章 图形用户界面").build();
        Chapter ch10 = Chapter.builder().id(10L).name("第10章 多线程").build();

        Question q8 = Question.builder()
                .id(301L).type(QuestionType.PROGRAMMING).chapter(ch8)
                .difficulty(Difficulty.EASY).content("IO编程题").defaultScore(10).build();
        Question q9 = Question.builder()
                .id(302L).type(QuestionType.PROGRAMMING).chapter(ch9)
                .difficulty(Difficulty.MEDIUM).content("GUI编程题").defaultScore(20).build();
        Question q10 = Question.builder()
                .id(303L).type(QuestionType.PROGRAMMING).chapter(ch10)
                .difficulty(Difficulty.HARD).content("多线程编程题").defaultScore(20).build();

        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第8章 输入输出流"))
                .thenReturn(List.of(q8));
        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第9章 图形用户界面"))
                .thenReturn(List.of(q9));
        when(questionRepository.findByTypeAndChapterName(QuestionType.PROGRAMMING, "第10章 多线程"))
                .thenReturn(List.of(q10));

        List<Integer> partialScores = new ArrayList<>();
        partialScores.add(15);
        partialScores.add(null);
        partialScores.add(25);

        AutoGenerateRequest request = new AutoGenerateRequest();
        request.setTitle("部分自定义分值回退测试");
        request.setSingleChoiceCount(0);
        request.setMultipleChoiceCount(0);
        request.setTrueFalseCount(0);
        request.setFillBlankCount(0);
        request.setShortAnswerCount(0);
        request.setCodeReadingCount(0);
        request.setProgrammingCount(3);
        request.setProgrammingScore(null);
        request.setMustIncludeProject(false);
        request.setSpecificProgrammingChapters(true);
        request.setProgrammingQuestionChapters(List.of("第8章 输入输出流", "第9章 图形用户界面", "第10章 多线程"));
        request.setProgrammingQuestionScores(partialScores);

        PaperDTO resultWithoutUniform = examPaperService.previewGenerate(request);
        assertEquals(15, resultWithoutUniform.getQuestions().get(0).getScore());
        assertEquals(20, resultWithoutUniform.getQuestions().get(1).getScore()); // 回退题库 defaultScore
        assertEquals(25, resultWithoutUniform.getQuestions().get(2).getScore());
        assertEquals(60, resultWithoutUniform.getTotalScore());

        request.setProgrammingScore(12);
        PaperDTO resultWithUniform = examPaperService.previewGenerate(request);
        assertEquals(15, resultWithUniform.getQuestions().get(0).getScore());
        assertEquals(12, resultWithUniform.getQuestions().get(1).getScore()); // 回退统一 programmingScore
        assertEquals(25, resultWithUniform.getQuestions().get(2).getScore());
        assertEquals(52, resultWithUniform.getTotalScore());
    }
}
