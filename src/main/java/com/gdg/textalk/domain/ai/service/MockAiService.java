package com.gdg.textalk.domain.ai.service;

import com.gdg.textalk.domain.ai.dto.FeedbackItem;
import com.gdg.textalk.domain.ai.dto.FeedbackResult;
import com.gdg.textalk.domain.ai.dto.ReverseQuestion;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

// Gemini 없이 개발·테스트용 더미 응답. application.yaml 에 spring.profiles.active=mock 일 때 동작.
@Service
@Profile("mock")
public class MockAiService implements AiService {

    @Override
    public ReverseQuestion generateReverseQuestion(String sentence, String userExplanation) {
        return new ReverseQuestion(
                "그렇게 생각한 이유를 구체적인 예로 설명해줄 수 있어?",
                "근거의 구체성 확인 (mock)"
        );
    }

    @Override
    public FeedbackResult generateFeedback(String sentence, String step1, String step3Answer,
                                           String step4Claim, String step4Reason, String step4Example,
                                           String step5Content) {
        List<FeedbackItem> items = List.of(
                new FeedbackItem(2, "GOOD", "질문을 잘 만들었어요. (mock)", 90),
                new FeedbackItem(3, "GOOD", "설명이 명확해요. (mock)", 85),
                new FeedbackItem(4, "NEEDS_WORK", "근거를 더 구체화해보세요. (mock)", 70),
                new FeedbackItem(5, "GOOD", "생각을 잘 정리했어요. (mock)", 88)
        );
        return new FeedbackResult(items, 83);
    }

    @Override
    public String transcribe(String base64Audio, String mimeType) {
        return "(mock) 음성 변환 결과 텍스트";
    }
}
