package com.gdg.textalk.lab.runner;

import com.gdg.textalk.lab.client.GeminiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExperimentRunner implements CommandLineRunner {

    private final GeminiClient gemini;

    private final BufferedReader reader =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

    private static final List<String> SAMPLE_SENTENCES = List.of(
            "실패는 성공의 어머니다.",
            "자유에는 책임이 따른다.",
            "과정은 결과만큼 중요하다."
    );

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n================ TEXTALK LLM 실험 (대화형) ================");

        int round = 0;
        boolean again = true;
        while (again) {
            String todaySentence = SAMPLE_SENTENCES.get(round % SAMPLE_SENTENCES.size());
            round++;

            System.out.println("\n──────────────────────────────────────────");
            System.out.println("📜 오늘의 문장: " + todaySentence);

            String userExplanation = ask(
                    "\n[STEP 1] 이 문장을 초등학생도 이해할 수 있게, 자신의 언어로 쉽게 풀어 설명해보세요.\n> ");

            System.out.println("\n----- [STEP 3] AI 역질문 생성 -----");
            String aiQuestion = runStep3(todaySentence, userExplanation);

            String userAnswer = "";
            if (aiQuestion != null) {
                userAnswer = ask("\n[STEP 3] 위 AI 질문에 답해보세요.\n> ");
            }

            System.out.println("\n----- [STEP 6] 단계별 AI 피드백 -----");
            runStep6(todaySentence, userExplanation, aiQuestion, userAnswer);

            String more = ask("\n다른 문장으로 또 해볼까요? (y / n)\n> ");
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

    private String runStep3(String todaySentence, String userExplanation) {
        String systemPrompt = """
                [임시 프롬프트 — PM 이 준 step3 프롬프트로 교체하세요]
                너는 학생이 스스로 설명하도록 돕는 학습 코치다.
                학생의 설명을 듣고, 정답을 알려주지 말고
                학생이 더 깊이 설명하게 만드는 '역질문' 한 개를 생성하라.
                반드시 지정된 JSON 형식으로만 답하라.
                """;

        String userInput = """
                오늘의 문장: %s
                학생의 설명: %s
                """.formatted(todaySentence, userExplanation);

        Map<String, Object> schema = objectSchema(Map.of(
                "question", stringProp("학생에게 던질 역질문 한 문장"),
                "intent", stringProp("이 질문으로 확인하려는 것(예: 근거의 구체성)")
        ), List.of("question"));

        String raw = callAndPrint(systemPrompt, userInput, schema);
        return extractField(raw, "question");
    }

    private void runStep6(String todaySentence, String userExplanation,
                          String aiQuestion, String userAnswer) {
        String systemPrompt = """
                [임시 프롬프트 — PM 이 준 step6 프롬프트로 교체하세요]
                너는 글쓰기/사고력 피드백 코치다.
                학생의 답변을 평가하되, 대신 결과물을 완성하지 말고
                잘한 점과 개선할 점, 그리고 0~100 점수를 제공하라.
                반드시 지정된 JSON 형식으로만 답하라.
                """;

        String userInput = """
                오늘의 문장: %s
                학생의 설명(STEP1): %s
                AI 역질문(STEP3): %s
                역질문에 대한 학생의 답변(STEP3): %s
                """.formatted(todaySentence, userExplanation,
                aiQuestion == null ? "(없음)" : aiQuestion, userAnswer);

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
