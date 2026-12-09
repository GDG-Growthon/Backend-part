# TEXTALK Backend

TEXTALK 서비스의 백엔드 Repository입니다.

## 기술 스택

- Language: Java 21
- Framework: Spring Boot 3.3.5
- ORM: Spring Data JPA, Hibernate
- Database: MySQL
- Build Tool: Gradle
- HTTP Client: Spring WebClient
- LLM: Google Gemini API
- API Test: Postman
- Version Control: Git, GitHub

## 주요 구현 기능

### 1. 오늘의 문장 (Daily Sentence)

매일 하나의 문장을 무작위로 선정하여 모든 사용자에게 동일한 문장을 제공하는 기능입니다.

- 한국 시간 기준 매일 자정에 오늘의 문장 자동 선정
- 데이터베이스에 등록된 모든 문장을 한 번씩 선정한 후 새로운 사이클 시작
- 동일 사이클 내 문장 중복 선정 방지
- 서버 재시작 이후에도 기존 선정 기록 유지(`ddl-auto: update`)
- 동시 요청에 따른 중복 저장 및 데이터베이스 충돌 처리

### 2. LLM 기반 학습 실험

오늘의 문장과 Gemini API를 연동하여 사용자의 사고력 및 표현력 향상을 위한 6단계 학습 과정을 콘솔 환경에서 실험합니다.

| 단계 | 학습 내용 | AI 활용 |
|---|---|---|
| Step 1 | 주제 이해하기 | X |
| Step 2 | 스스로 질문하고 답하기 | X |
| Step 3 | 직접 설명해보기 | AI 역질문 생성 |
| Step 4 | 생각 구조화하기 | X |
| Step 5 | 내 생각 표현하기 | X |
| Step 6 | 채점 및 피드백 | AI 평가 |

#### 주요 구현 내용

- 기존 오늘의 문장 선정 기능과 LLM 실험 연동
- Gemini API 클라이언트 및 요청·응답 DTO 통합
- API 호출 실패에 대한 재시도 및 타임아웃 설정
- JSON Schema를 활용한 LLM 응답 구조 지정
- LearningDataDto를 통한 전체 학습 데이터 관리
- 프롬프트를 외부 리소스 파일로 분리하여 관리
- Spring Profile을 활용한 일반 서버 실행과 콘솔 실험 실행 분리

## 프로젝트 구조

### domain.sentence

| 패키지 | 역할 |
|---|---|
| domain | 엔티티 정의 |
| repository | 데이터 조회 및 쿼리 처리 |
| service | 문장 선정 규칙 및 동시성 처리 |
| controller | API 요청 및 응답 처리 |
| dto | API 응답 데이터 변환 |
| scheduler | 정해진 시간에 문장 자동 선정 |

### domain.ai

| 패키지 | 역할 |
|---|---|
| client | Gemini API 호출 및 재시도 처리 |
| config | Gemini API 환경 설정 관리 |
| dto | API 요청·응답 및 학습 데이터 관리 |
| prompt | 외부 프롬프트 파일 로딩 |
| runner | 6단계 콘솔 학습 실험 실행 |

### resources

| 파일 | 역할 |
|---|---|
| application.yaml | 애플리케이션 환경 설정 |
| data.sql | 초기 문장 데이터 등록 |
| prompts/step3-question.txt | Step 3 AI 역질문 프롬프트 |
| prompts/step6-feedback.txt | Step 6 AI 피드백 프롬프트 |

## 데이터베이스 구조

### Sentence

문장 목록을 관리하는 테이블입니다.

| 필드 | 타입 | 설명 |
|---|---|---|
| id | BIGINT | 문장 고유 ID (PK) |
| content | VARCHAR | 문장 내용 (UNIQUE) |

### DailySentence

날짜별로 선정된 문장의 기록을 관리하는 테이블입니다.

| 필드 | 타입 | 설명 |
|---|---|---|
| id | BIGINT | 선정 기록 고유 ID (PK) |
| date | DATE | 문장 선정 날짜 (UNIQUE) |
| sentence_id | BIGINT | 선정된 문장의 ID (FK) |
| cycle | BIGINT | 현재 문장 선정 사이클 |

`sentence_id`와 `cycle`에 복합 유일성 제약조건을 적용하여 동일 사이클 내 문장의 중복 선정을 방지합니다.

## 실행 방법

### 1. 실행 환경

- Java 21
- MySQL
- Gradle Wrapper
- Gemini API Key (LLM 실험 시 필요)

Gemini API Key는 [Google AI Studio](https://aistudio.google.com/apikey)에서 발급받을 수 있습니다.

### 2. 환경변수 설정

| 환경변수 | 설명 |
|---|---|
| DB_URL | MySQL 데이터베이스 연결 주소 |
| DB_USERNAME | MySQL 사용자 이름 |
| DB_PASSWORD | MySQL 비밀번호 |
| GEMINI_API_KEY | Gemini API 인증 키 |

IntelliJ의 Run → Edit Configurations → Environment variables에서 환경변수를 설정합니다.

API Key 및 데이터베이스 비밀번호는 소스 코드나 GitHub에 직접 업로드하지 않습니다.

### 3. 일반 서버 실행

TextalkApplication을 실행합니다.

experiment Profile을 활성화하지 않으면 콘솔 학습 실험은 실행되지 않습니다.

### 4. LLM 학습 실험 실행

IntelliJ 실행 설정에서 Active profiles를 `experiment`로 지정한 후 TextalkApplication을 실행합니다.

콘솔에서 오늘의 문장을 확인하고 각 학습 단계에 대한 답변을 입력합니다.

Step 3과 Step 6에서 Gemini API가 호출되며, LLM 응답은 JSON 형식으로 출력됩니다.

## LLM 응답 구조

현재 JSON Schema는 실험용이며, 협의를 통해 변경될 수 있습니다.

### Step 3 — AI 역질문

- question: 사용자에게 전달할 역질문
- intent: 역질문을 생성한 의도

### Step 6 — AI 피드백

- feedbacks: 학습 과정에 대한 피드백 목록
    - strength: 잘한 점
    - improvement: 개선할 점
    - score: 평가 점수
- totalScore: 전체 평가 점수

## 실험 검증 항목

- [x] 오늘의 문장 데이터베이스 연동
- [x] 6단계 콘솔 학습 과정 실행
- [x] Gemini API 요청 및 응답 확인
- [x] JSON 응답 파싱 확인
- [x] Step 3 역질문 생성 확인
- [x] Step 6 피드백 생성 확인
- [ ] 단계별 피드백 개수 및 평가 구조 일관성 검증
- [ ] 다양한 사용자 유형에 대한 응답 품질 검증
- [ ] 최종 프롬프트 및 채점 기준 검증
- [ ] LLM 호출 실패 시 학습 흐름 예외 처리 검증

## 향후 개선 사항

### 오늘의 문장

- 사이클 전환 시 이틀 연속 동일 문장이 선정되는 문제 검토
- 문장 목록 및 관리 방식 구체화
- 데이터베이스 설정 및 예외 처리 개선

### LLM 학습 기능

- 기획팀과 협의하여 최종 프롬프트 및 평가 기준 확정
- 프론트엔드와 협의하여 JSON Schema 및 API 응답 구조 확정
- 단계별 피드백 개수 및 점수 산정 방식 개선
- 무의미한 답변 및 비정상 입력에 대한 평가 기준 구체화
- LLM 호출 실패 시 학습 흐름 예외 처리 개선
- 콘솔 실험 검증 이후 실제 서비스 API 구현