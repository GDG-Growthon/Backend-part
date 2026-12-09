package com.gdg.textalk.domain.ai.service;

import com.gdg.textalk.domain.ai.dto.FeedbackResult;
import com.gdg.textalk.domain.ai.dto.ReverseQuestion;

// AI 기능 추상화. 실제(Gemini) / Mock 두 구현을 @Profile 로 전환.
public interface AiService {

    // STEP3: 학생 설명 → AI 역질문 생성
    ReverseQuestion generateReverseQuestion(String sentence, String userExplanation);

    // STEP6: 학생의 단계별 답변 → 종합 피드백 (status/comment/score)
    FeedbackResult generateFeedback(String sentence, String step1, String step3Answer,
                                    String step4Claim, String step4Reason, String step4Example,
                                    String step5Content);

    // STT: 음성 → 텍스트
    String transcribe(String base64Audio, String mimeType);
}
