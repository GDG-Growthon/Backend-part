package com.gdg.textalk.domain.ai.runner;

import com.gdg.textalk.domain.ai.client.GeminiClient;
import com.gdg.textalk.domain.ai.dto.LearningDataDto;
import com.gdg.textalk.domain.ai.prompt.PromptLoader;
import com.gdg.textalk.domain.sentence.service.DailySentenceConcurrency;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Profile("experiment") // experiment 프로필 활성화 시 클래스 실행. 이전엔 프로그램 시작 시 LLM 구동
public class ExperimentRunner implements CommandLineRunner {

    private final GeminiClient gemini;
    private final DailySentenceConcurrency dailySentenceConcurrency;
    private final PromptLoader promptLoader;

    private final BufferedReader reader =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));



    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n================ TEXTALK LLM 실험 (대화형) ================");

        boolean again = true;

        while (again) {
            Long userId = Long.parseLong(
                    ask("사용자 ID를 입력하세요.")
            );

            String todaySentence =
                    dailySentenceConcurrency.getTodaySentence(userId).content();

            System.out.println("\n──────────────────────────────────────────");
            System.out.println("📜 오늘의 문장: " + todaySentence);

            String userExplanation = ask(
                    "\n[STEP 1] 이 문장을 초등학생도 이해할 수 있게, 자신의 언어로 쉽게 풀어 설명해보세요.\n> ");

            String selfQuestion = ask(
                    "\n[STEP 2] 오늘의 문장에 대해 스스로 질문을 만들어보세요.\n> ");

            String selfAnswer = ask(
                    "\n[STEP 2] 자신이 만든 질문에 답해보세요.\n> ");

            System.out.println("\n----- [STEP 3] AI 역질문 생성 -----");
            String aiQuestion = runStep3(todaySentence, userExplanation, selfQuestion, selfAnswer);

            String userAnswer = "";
            if (aiQuestion != null) {
                userAnswer = ask("\n[STEP 3] 위 AI 질문에 답해보세요.\n> ");
            }

            System.out.println("\n----- [STEP 4] 생각 구조화하기 -----");

            String claim = ask(
                    "\n자신의 주장을 작성해주세요.\n> ");

            String reason = ask(
                    "\n주장을 뒷받침하는 이유를 작성해주세요.\n> ");

            String example = ask(
                    "\n주장을 뒷받침하는 사례를 작성해주세요.\n> ");

            System.out.println("\n----- [STEP 5] 내 생각 표현하기 -----");

            String finalExpression = ask(
                    "\n앞서 정리한 내용을 바탕으로 자신의 생각을 표현해주세요.\n> ");

            System.out.println("\n----- [STEP 6] 단계별 AI 피드백 -----");
            LearningDataDto learningData = new LearningDataDto(
                    todaySentence, userExplanation,
                    selfQuestion, selfAnswer,
                    aiQuestion, userAnswer,
                    claim, reason, example, finalExpression
            );

            runStep6(learningData);

            String more = ask("\n다시 학습해볼까요? (y / n)\n> ");
            again = more.trim().equalsIgnoreCase("y");
        }

        System.out.println("\n================ 실험 종료 ================\n");
    }

    private String ask(String prompt) throws Exception {
        while (true) {
            System.out.print(prompt);
            String line = reader.readLine();
            if (line == null) {
                return "";
            }
            if (!line.trim().isEmpty()) {
                return line.trim();
            }
            System.out.println("(내용을 입력해주세요)");
        }
    }

    private String runStep3(String todaySentence, String userExplanation, String selfQuestion, String selfAnswer) {
        String systemPrompt = promptLoader.load("step3-question.txt");

        String userInput = """
                오늘의 문장: %s
                학생의 설명: %s
                자기 질문(Step 2): %s
                자기 질문에 대한 답(Step 2): %s
                """.formatted(todaySentence, userExplanation, selfQuestion, selfAnswer);

        Map<String, Object> schema = objectSchema(Map.of(
                "question", stringProp("학생에게 던질 역질문 한 문장"),
                "intent", stringProp("이 질문으로 확인하려는 것(예: 근거의 구체성)")
        ), List.of("question"));

        String raw = callAndPrint(systemPrompt, userInput, schema);
        return extractField(raw, "question");
    }

    private void runStep6(LearningDataDto learningData) {
        String systemPrompt = promptLoader.load("step6-feedback.txt");

        String userInput = """
        오늘의 문장: %s
        학생의 설명(Step1): %s
        학생의 자기 질문(Step2): %s
        자기 질문에 대한 답변(Step2): %s
        AI 역질문(Step3): %s
        역질문에 대한 학생의 답변(Step3): %s
        자신의 주장(Step4): %s
        주장을 뒷받침하는 근거(Step4): %s
        주장을 뒷받침하는 사례(Step4): %s
        최종 내 생각 표현(Step5): %s
        """.formatted(learningData.todaySentence(), learningData.userExplanation(),
                learningData.selfQuestion(), learningData.selfAnswer(),
                learningData.aiQuestion() == null ? "(없음)" : learningData.aiQuestion(),
                learningData.userAnswer(), learningData.claim(), learningData.reason(),
                learningData.example(), learningData.finalExpression());

        // 피드백 및 점수 산정 과정 수정 필요(점수가 낮을 시 평균이 아닌 합연산으로 계산하는 문제 식별.)
        Map<String, Object> feedbackItem = objectSchema(Map.of(
                "strength", stringProp("잘한 점"),
                "improvement", stringProp("개선할 점"),
                "score", integerProp("이 블록 점수(0~100)")
        ), List.of("strength", "improvement", "score"));

        Map<String, Object> schema = objectSchema(Map.of(
                "feedbacks", arrayOf(feedbackItem),
                "totalScore", integerProp("블록 점수들로 산출한 전체 점수(0~100)")
        ), List.of("feedbacks", "totalScore"));

        callAndPrint(systemPrompt, userInput, schema);
    }

    private String callAndPrint(String systemPrompt, String userInput, Map<String, Object> schema) {
        try {
            String raw = gemini.generateJson(systemPrompt, userInput, schema);
            System.out.println("[LLM 응답]");
            System.out.println(gemini.prettyIfValidJson(raw));
            return raw;
        } catch (Exception e) {
            System.out.println("[❌ 실패] " + e.getMessage());
            return null;
        }
    }

    private String extractField(String rawJson, String field) {
        if (rawJson == null) return null;
        try {
            Map<?, ?> map = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(rawJson, Map.class);
            Object v = map.get(field);
            return v == null ? null : v.toString();
        } catch (Exception e) {
            return null;
        }
    }


    private Map<String, Object> objectSchema(Map<String, Object> properties, List<String> required) {
        return Map.of("type", "object", "properties", properties, "required", required);
    }

    private Map<String, Object> arrayOf(Map<String, Object> itemSchema) {
        return Map.of("type", "array", "items", itemSchema);
    }

    private Map<String, Object> stringProp(String description) {
        return Map.of("type", "string", "description", description);
    }

    private Map<String, Object> integerProp(String description) {
        return Map.of("type", "integer", "description", description);
    }
}
