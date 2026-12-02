# TEXTALK LLM 실험 (연습 프로젝트)

UI 없이 콘솔에서 "오늘의 문장 학습"의 **step3(역질문)·step6(피드백)** 을
실제 Gemini API 로 돌려보고, 응답이 **우리가 의도한 JSON 형식**으로 나오는지
확인하기 위한 연습용 프로젝트입니다. (12.01 회의 BE 과제, ~12/5)

> 메인 백엔드 레포와 분리된 실험용입니다. 구조가 검증되면 메인으로 옮깁니다.

---

## 1. Gemini API 키 발급 (무료, 1분)

1. https://aistudio.google.com/apikey 접속 (구글 로그인)
2. **Create API key** 클릭 → 키 문자열 복사
3. 카드 등록 없이 무료 티어로 바로 사용 가능

> ⚠️ 이 키는 비밀번호와 같습니다. **코드/깃허브/노션에 올리지 마세요.**

## 2. 키를 환경변수로 등록

**macOS / Linux (터미널):**
```bash
export GEMINI_API_KEY="여기에_복사한_키"
```

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY="여기에_복사한_키"
```

> IntelliJ 로 실행한다면: Run > Edit Configurations > Environment variables 에
> `GEMINI_API_KEY=...` 를 추가해도 됩니다.

## 3. 실행

```bash
./gradlew bootRun      # macOS / Linux
gradlew.bat bootRun    # Windows
```

성공하면 콘솔에 step3·step6 의 LLM 응답이 **정렬된 JSON** 으로 찍힙니다.

---

## 4. 무엇을 확인하면 되나 (실험 체크리스트)

- [ ] 요청이 성공하는가 (키/모델/네트워크 OK)
- [ ] 응답이 **JSON 으로 파싱되는가** (`⚠ JSON 파싱 실패` 안 뜨면 OK)
- [ ] step3 응답에 `question`(역질문)이 의도대로 들어있는가
- [ ] step6 응답에 `feedbacks`(블록별 잘한점/개선점/점수)+`totalScore` 가 들어있는가
- [ ] 역질문이 "정답을 알려주지 않고 더 설명하게 만드는" 형태인가 (품질)
- [ ] 피드백이 "대신 완성해주지 않고 개선 방향만 주는" 형태인가 (품질)

## 5. PM 프롬프트가 오면 할 일

`ExperimentRunner.java` 안에서 `▼▼▼ PM 프롬프트로 교체할 자리 ▼▼▼` 표시된
`systemPrompt` 두 곳을 PM 이 준 실제 프롬프트로 바꿉니다.

## 6. JSON Schema 논의 (개발자 3명)

`ExperimentRunner.java` 의 `schema` 가 **우리가 원하는 응답 구조 예시**입니다.
이걸 기준으로 프론트 연동성까지 고려해 구조를 맞추고, 최종 확정은 PM 이 합니다.
현재 예시:
- **step3**: `{ question, intent }`
- **step6**: `{ feedbacks: [{ strength, improvement, score }], totalScore }`

---

## 구조

```
src/main/java/com/gdg/textalk/lab/
├─ LlmLabApplication.java      # 앱 진입점
├─ config/GeminiProperties.java# gemini.* 설정
├─ client/GeminiClient.java    # 실제 API 호출 + JSON 검증
├─ dto/GeminiDtos.java         # Gemini 요청/응답 JSON 구조
└─ runner/ExperimentRunner.java# step3/step6 실험 본체 ★여기를 주로 수정
```
