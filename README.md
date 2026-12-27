# TEXTALK Backend

<div align="center">

### 스스로 생각하고, 자신의 언어로 표현하는 힘을 기르는 AI 학습 서비스

<br>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Gemini](https://img.shields.io/badge/Gemini_API-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Railway](https://img.shields.io/badge/Railway-0B0D0E?style=for-the-badge&logo=railway&logoColor=white)

<br>

[서비스 바로가기](https://textalk.vercel.app) ·
[Swagger API 문서](https://backend-part-production-aad244a2.up.railway.app/swagger-ui/index.html)

</div>

---

## 목차

- [프로젝트 소개](#프로젝트-소개)
- [주요 기능](#주요-기능)
- [기술 스택](#기술-스택)
- [시스템 아키텍처](#시스템-아키텍처)
- [데이터베이스 설계](#데이터베이스-설계)
- [핵심 구현](#핵심-구현)
- [프로젝트 구조](#프로젝트-구조)
- [API 명세](#api-명세)
- [로컬 실행 방법](#로컬-실행-방법)
- [트러블슈팅](#트러블슈팅)
- [기능 검증](#기능-검증)
- [향후 개선 사항](#향후-개선-사항)

---

## 프로젝트 소개

TEXTALK는 생성형 AI를 활용하여 사용자의 사고력과 표현력을 기르는 학습 서비스입니다.

사용자는 매일 제공되는 하나의 문장을 바탕으로 주제를 이해하고, 질문을 만들고 답변하며 자신의 생각을 구체화합니다. 이후 주장과 근거를 구조화하고 글이나 말로 표현하는 과정을 거칩니다.

AI는 사용자의 답변을 기반으로 개인화된 역질문을 생성하고, 학습 완료 후 단계별 평가와 피드백을 제공합니다.

백엔드는 사용자별 학습 문장 선별, 학습 과정 관리, AI 연동, 학습 기록 저장 및 통계 분석을 담당합니다.

### 개발 정보

| 구분 | 내용 |
|---|---|
| 프로젝트 | TEXTALK |
| 개발 형태 | GDG 팀 프로젝트 |
| 개발 기간 | 2026.11 ~ |
| 백엔드 | Spring Boot REST API |
| 데이터베이스 | MySQL |
| 생성형 AI | Google Gemini API |
| 배포 환경 | Railway |

---

## 주요 기능

### 01. 오늘의 문장 학습

사용자의 기존 학습 문장 배정 이력을 기반으로 매일 하나의 문장을 랜덤하게 선정합니다.

- 사용자별 독립적인 문장 배정
- 동일 날짜 재조회 시 기존 문장 유지
- 사이클 기반 문장 중복 방지
- 동시 요청에 따른 중복 저장 방지
- 학습 진행 단계 및 답변 저장
- 연속 학습일 관리

### 02. 단계별 사고력 및 표현력 학습

| 단계 | 학습 내용 | 주요 기능 |
|---|---|---|
| STEP 1 | 주제 이해 | 주어진 문장을 자신의 언어로 설명 |
| STEP 2 | 질문과 답변 | 직접 작성하거나 선택한 질문에 답변 |
| STEP 3 | AI 역질문 | 기존 답변을 바탕으로 생성된 질문에 답변 |
| STEP 4 | 생각 구조화 | 주장, 이유, 사례 정리 |
| STEP 5 | 최종 표현 | 작문 또는 음성 입력으로 최종 답변 제출 |
| STEP 6 | AI 피드백 | 단계별 평가 및 개선점 제공 |

### 03. AI 기반 학습 지원

- 사용자 답변 기반 맞춤형 역질문 생성
- 음성 파일의 텍스트 변환(STT)
- 평가 기준에 따른 단계별 피드백 생성
- JSON Schema를 활용한 AI 응답 구조 지정
- AI 응답 파싱 및 유효성 검증
- 외부 API 호출 실패에 대한 재시도 및 예외 처리

### 04. 주간 테스트

해당 주에 학습한 문장 중 보완이 필요한 문장을 다시 학습할 수 있도록 제공합니다.

- 기존 일간 학습 기록 및 AI 평가 결과 조회
- `NEEDS_WORK` 판정이 가장 많은 문장 선정
- 동률 발생 시 먼저 학습한 문장 우선 선정
- 기존 학습 세션과 주간 테스트 세션 연결
- 최초 학습 결과와 주간 테스트 결과 비교

### 05. 월간 테스트

일간 학습과 구분되는 사회적·철학적 딜레마 문장을 제공합니다.

- 월간 테스트 전용 문장 관리
- 매월 27일 한국 시간 기준 공통 문장 선정
- 다음 갱신일까지 동일 문장 유지
- 사이클 기반 월간 문장 중복 방지
- 월간 테스트 전용 학습 세션
- STEP 4 자유 서술형 답변 지원

### 06. 학습 기록 및 월간 레포트

- 월별 학습 캘린더 조회
- 일간·주간·월간 학습 기록 상세 조회
- 단계별 질문, 답변 및 AI 피드백 조회
- 주간 테스트 이전 평가 결과 조회
- 월별 일간 학습 완료 횟수 집계
- 월별 최장 연속 학습일 계산
- 단계별 평가 결과 및 성취 비율 집계
- 자주 사용한 단어 상위 4개 및 사용 횟수 제공

### 07. 사용자 및 알림 관리

- Google OAuth 2.0 소셜 로그인
- JWT 기반 사용자 인증
- 사용자 정보 조회 및 닉네임 변경
- 필수 약관 동의 관리
- 사용자별 학습 세션 접근 권한 검증
- 홈 화면 학습 현황 제공
- 알림 목록 조회 및 읽음 처리

---

## 기술 스택

| 분류 | 기술 | 사용 목적 |
|---|---|---|
| Language | Java 21 | 백엔드 애플리케이션 개발 |
| Framework | Spring Boot 4.2.0 | REST API 및 비즈니스 로직 구현 |
| Build | Gradle | 의존성 및 빌드 관리 |
| Persistence | Spring Data JPA, Hibernate | 객체와 관계형 데이터베이스 매핑 |
| Database | MySQL | 사용자 및 학습 데이터 저장 |
| Security | Spring Security | 인증 및 접근 권한 관리 |
| Authentication | Google OAuth 2.0, JWT | 소셜 로그인 및 토큰 기반 인증 |
| AI | Gemini 3.5 Flash Lite | 역질문, 음성 변환 및 피드백 생성 |
| HTTP Client | Spring WebClient | 외부 AI API 통신 |
| Scheduling | Spring Scheduler | 월간 학습 문장 자동 선정 |
| API Documentation | Swagger, Springdoc OpenAPI 3.2.1 | API 문서화 및 테스트 |
| Serialization | Jackson | JSON 데이터 변환 및 파싱 |
| Deployment | Docker, Railway | 실행 환경 구성 및 서버 배포 |
| Collaboration | Git, GitHub | 형상 관리 및 협업 |

---

## 시스템 아키텍처

```mermaid
flowchart LR
    User(["사용자"])

    subgraph FE["Frontend · Vercel"]
        UI["React · TypeScript · Vite"]
        State["Zustand · MediaRecorder"]
        UI <--> State
    end

    subgraph Railway["Railway"]
        subgraph Backend["Spring Boot · Java 21"]
            Security["Spring Security<br/>OAuth2 · JWT"]
            Controller["REST API Controller"]
            Service["Domain Service"]
            Scheduler["Monthly Scheduler"]
            AI["AI Service"]
            Repository["Spring Data JPA"]
        end

        DB[("MySQL")]
    end

    Google["Google OAuth 2.0"]
    Gemini["Google Gemini API"]
    Github["GitHub"]

    User --> UI
    UI <-->|HTTPS / REST API| Security
    Security <--> Google
    Security --> Controller
    Controller --> Service
    Scheduler --> Service
    Service --> Repository
    Repository <-->|Hibernate| DB
    Service --> AI
    AI <-->|WebClient| Gemini
    Github -->|Auto Deploy| Backend
```

### 설계 구조

도메인별 패키지 구조를 기반으로 각 계층의 책임을 분리했습니다.

| 계층 | 역할 |
|---|---|
| Controller | HTTP 요청 수신 및 응답 반환 |
| Service | 학습 처리, 문장 선정, 통계 계산 등 비즈니스 로직 수행 |
| Repository | 데이터베이스 조회 및 저장 |
| Entity | 데이터 구조 및 도메인 상태 관리 |
| DTO | API 요청 및 응답 데이터 전달 |
| Global | 인증, 예외 처리, 공통 설정 및 유틸리티 관리 |

---

## 데이터베이스 설계

### 핵심 학습 데이터 ERD

```mermaid
erDiagram
    USERS ||--o{ DAILY_SENTENCE : receives
    SENTENCE ||--o{ DAILY_SENTENCE : assigned
    SENTENCE ||--o{ MONTHLY_SENTENCE : selected
    USERS ||--o{ LEARNING_SESSION : owns
    DAILY_SENTENCE o|--o{ LEARNING_SESSION : used
    MONTHLY_SENTENCE o|--o{ LEARNING_SESSION : used
    LEARNING_SESSION ||--o{ STEP_FEEDBACK : contains
    USERS ||--o{ NOTIFICATION : receives

    USERS {
        bigint id PK
        varchar email UK
        varchar nickname
        varchar picture
        int streak_days
        date last_learned_date
    }

    SENTENCE {
        bigint id PK
        varchar content UK
        varchar sentence_type
    }

    DAILY_SENTENCE {
        bigint id PK
        bigint user_id FK
        bigint sentence_id FK
        date date
        bigint cycle
    }

    MONTHLY_SENTENCE {
        bigint id PK
        bigint sentence_id FK
        varchar test_month UK
        bigint cycle
    }

    LEARNING_SESSION {
        bigint id PK
        bigint user_id FK
        bigint daily_sentence_id FK
        bigint monthly_sentence_id FK
        bigint original_session_id
        varchar learning_type
        varchar status
        int current_step
        text step3_ai_question
        text step3_user_answer
        text step4_content
        varchar step5_mode
        int total_score
        varchar feedback_status
        datetime created_at
        datetime updated_at
    }

    STEP_FEEDBACK {
        bigint id PK
        bigint session_id FK
        int step_no
        varchar status
        text comment
        int score
    }

    NOTIFICATION {
        bigint id PK
        bigint user_id FK
    }
```

> 주요 테이블과 학습 흐름을 중심으로 표현한 논리 ERD입니다. 전체 컬럼은 Entity 클래스에서 확인할 수 있습니다.

### 테이블별 역할

| 테이블 | 역할 |
|---|---|
| `users` | 사용자 정보, 로그인 정보 및 연속 학습일 관리 |
| `sentence` | 일간 및 월간 학습에 사용되는 원본 문장 관리 |
| `daily_sentence` | 사용자별 일간 문장 배정 이력 관리 |
| `monthly_sentence` | 월별 공통 딜레마 문장 관리 |
| `learning_session` | 학습 유형, 진행 상태, 단계별 답변 및 평가 결과 관리 |
| `step_feedback` | 단계별 AI 평가 상태, 코멘트 및 점수 관리 |
| `notification` | 사용자별 알림 관리 |

### 주요 상태값

| 구분 | 값 | 의미 |
|---|---|---|
| SentenceType | `DAILY` | 일간 학습 문장 |
| SentenceType | `MONTHLY_TEST` | 월간 테스트 문장 |
| LearningType | `DAILY` | 일간 학습 |
| LearningType | `WEEKLY` | 주간 테스트 |
| LearningType | `MONTHLY` | 월간 테스트 |
| SessionStatus | `IN_PROGRESS` | 학습 진행 중 |
| SessionStatus | `COMPLETED` | 학습 완료 |
| Step5Mode | `WRITING` | 작문 |
| Step5Mode | `SPEAKING` | 말하기 |
| FeedbackStatus | `DONE` | 피드백 생성 완료 |
| FeedbackStatus | `SKIPPED` | 피드백 생성 생략 |
| FeedbackBadge | `GOOD` | 잘했어요 |
| FeedbackBadge | `NEEDS_WORK` | 보완 필요 |

---

## 핵심 구현

### 1. 사용자별 랜덤 문장 선별

초기 구현에서는 매일 하나의 문장을 선정하여 전체 사용자에게 동일하게 제공했습니다.

사용자별 학습 이력을 반영할 수 있도록 개인별 문장 배정 방식으로 변경했습니다. 사용자가 해당 날짜에 처음 요청하는 시점에 문장을 선정하며, 이후 요청에서는 기존 배정 결과를 반환합니다.

```mermaid
flowchart TD
    A["오늘의 문장 요청"] --> B{"당일 배정 기록 존재?"}

    B -->|YES| C["기존 배정 문장 반환"]
    B -->|NO| D["사용자별 현재 사이클 조회"]

    D --> E["현재 사이클의 미사용 문장 조회"]
    E --> F{"후보 문장 존재?"}

    F -->|YES| G["랜덤 문장 선정"]
    F -->|NO| H["사이클 증가"]

    H --> I["새 사이클 후보 조회"]
    I --> J{"후보 문장 존재?"}
    J -->|YES| G
    J -->|NO| K["문장 없음 예외 처리"]

    G --> L["DB 저장"]
    L --> M["선정 문장 반환"]
```

#### Cycle 기반 중복 방지

Cycle은 사용자가 전체 학습 문장을 한 번씩 배정받는 주기를 의미합니다.

예를 들어 학습 문장이 5개인 경우 다음과 같이 동작합니다.

| 학습 순서 | 사용자 A | 사용자 B | Cycle |
|---|---|---|---|
| 1 | 문장 3 | 문장 1 | 1 |
| 2 | 문장 1 | 문장 4 | 1 |
| 3 | 문장 5 | 문장 2 | 1 |
| 4 | 문장 2 | 문장 5 | 1 |
| 5 | 문장 4 | 문장 3 | 1 |
| 6 | 문장 2 | 문장 1 | 2 |

사용자마다 독립적으로 사이클을 관리하며, 현재 사이클의 모든 문장을 소진하면 새로운 사이클을 시작합니다.

서로 다른 사용자는 동일한 문장을 배정받을 수 있으며, 사이클 전환 시 직전 문장이 다시 선정될 수 있습니다.

### 2. 동시성 제어 및 데이터 정합성

동일 사용자가 여러 요청을 동시에 전송할 경우, 각각의 요청이 기존 데이터가 없는 상태를 조회하고 서로 다른 문장을 저장하려는 경쟁 상태가 발생할 수 있습니다.

이를 방지하기 위해 DB 복합 UNIQUE 제약조건과 저장 충돌 처리 로직을 적용했습니다.

#### 일간 문장 제약조건

```sql
UNIQUE (user_id, date)
UNIQUE (user_id, sentence_id, cycle)
```

- 사용자별 하루 하나의 문장 배정
- 동일 사이클 내 동일 문장 중복 배정 방지

#### 월간 문장 제약조건

```sql
UNIQUE (test_month)
UNIQUE (sentence_id, cycle)
```

- 월별 하나의 공통 문장 배정
- 동일 사이클 내 월간 문장 중복 선정 방지

#### 동시 요청 처리 흐름

```mermaid
sequenceDiagram
    participant A as 요청 A
    participant B as 요청 B
    participant DB as MySQL

    A->>DB: 당일 문장 조회
    B->>DB: 당일 문장 조회

    DB-->>A: 배정 기록 없음
    DB-->>B: 배정 기록 없음

    A->>DB: 신규 문장 저장
    DB-->>A: 저장 및 커밋 성공

    B->>DB: 신규 문장 저장 시도
    DB-->>B: UNIQUE 제약조건 충돌

    B->>DB: 기존 배정 문장 재조회
    DB-->>B: 최초 저장된 문장 반환
```

#### 동시 요청 테스트

PowerShell의 `Start-Job`을 활용해 로컬 서버에 동일한 조건의 요청 20건을 병렬로 전송했습니다.

| 검증 항목 | 결과 |
|---|---|
| 요청 수 | 20건 |
| 반환된 응답 수 | 20건 |
| 서로 다른 문장 배정 ID 수 | 1개 |
| 해당 사용자·날짜의 DB 배정 기록 | 1건 |

동일 조건의 병렬 요청에서 하나의 배정 결과가 유지되는 것을 확인했습니다.

### 3. 주간 취약 문장 선별

주간 테스트는 사용자의 기존 일간 학습 결과를 활용합니다.

```mermaid
flowchart TD
    A["주간 테스트 요청"] --> B["해당 주 일간 학습 기록 조회"]
    B --> C["완료된 학습 및 피드백 조회"]
    C --> D["세션별 NEEDS_WORK 횟수 집계"]
    D --> E["보완 필요 횟수 내림차순 정렬"]
    E --> F["동률 시 먼저 학습한 기록 우선"]
    F --> G["주간 학습 세션 생성"]
    G --> H["최초 학습 결과와 비교"]
```

주간 테스트 세션에는 `originalSessionId`를 저장하여 기존 학습 결과와 연결합니다.

이후 학습 기록 상세 조회와 피드백 응답에서 최초 학습의 단계별 평가 결과를 함께 제공합니다.

```json
{
  "previousStepResults": {
    "step2": "GOOD",
    "step3": "NEEDS_WORK",
    "step4": "GOOD",
    "step5": "NEEDS_WORK"
  }
}
```

### 4. 월간 문장 자동 선정

Spring Scheduler를 활용하여 매월 27일 한국 시간 자정에 새로운 월간 문장을 선정합니다.

```java
@Scheduled(cron = "0 0 0 27 * *", zone = "Asia/Seoul")
public void selectMonthlySentence() {
    monthlySentenceConcurrency.getMonthlySentence();
}
```

월간 문장은 다음 갱신일까지 유지됩니다.

| 조회 날짜 | 제공되는 월간 문장 |
|---|---|
| 2026-12-26 | 2026-11 |
| 2026-12-27 | 2026-12 |
| 2027-01-01 | 2026-12 |
| 2027-01-26 | 2026-12 |
| 2027-01-27 | 2027-01 |

스케줄러 실행 시점에 서버가 중단되더라도 이후 조회 요청에서 해당 월의 배정 기록을 확인하고 누락된 문장을 생성할 수 있도록 구성했습니다.

### 5. 학습 세션 관리

학습 세션은 사용자와 학습 문장, 단계별 답변, 진행 상태를 연결하는 단위입니다.

```mermaid
flowchart LR
    A["세션 생성"] --> B["STEP 1<br/>주제 이해"]
    B --> C["STEP 2<br/>질문과 답변"]
    C --> D["STEP 3<br/>AI 역질문"]
    D --> E["STEP 4<br/>생각 구조화"]
    E --> F["STEP 5<br/>최종 제출"]
    F --> G["학습 완료"]
    G --> H["STEP 6<br/>AI 피드백"]
```

- 단계별 답변을 개별 API로 저장
- 학습 유형에 따른 문장 참조 구분
- 월간 테스트 전용 자유 서술형 답변 지원
- STEP 5 완료 시 연속 학습일 갱신
- 학습 완료와 AI 피드백 생성을 별도 요청으로 분리

AI 피드백 생성에 실패하더라도 이미 완료된 학습 기록을 유지할 수 있습니다.

### 6. Gemini API 연동

Gemini API를 활용하여 학습 과정에서 필요한 세 가지 기능을 제공합니다.

| 기능 | 설명 |
|---|---|
| AI 역질문 | 학습자의 설명과 답변을 기반으로 추가 질문 생성 |
| STT | 음성 파일을 텍스트로 변환 |
| AI 피드백 | 단계별 평가 기준에 따라 학습 결과 분석 |

#### AI 피드백 처리 과정

```mermaid
sequenceDiagram
    participant FE as Frontend
    participant API as Spring Boot
    participant DB as MySQL
    participant AI as Gemini API

    FE->>API: AI 피드백 생성 요청
    API->>API: JWT 인증 및 세션 소유권 검증
    API->>DB: 학습 세션 조회
    DB-->>API: 사용자 학습 데이터

    API->>API: 평가 프롬프트 및 입력 구성
    API->>AI: 평가 요청 및 JSON Schema 전달

    alt 정상 응답
        AI-->>API: JSON 평가 결과
        API->>API: 응답 파싱 및 검증
        API->>DB: 단계별 피드백 저장
        API-->>FE: DONE 응답
    else 처리 가능한 AI 호출 및 응답 오류
        API->>DB: 피드백 생략 상태 저장
        API-->>FE: SKIPPED 응답
    end
```

#### 단계별 평가 기준

| 단계 | 적용 방법론 | 평가 항목 |
|---|---|---|
| STEP 2 | Paul & Elder의 비판적 사고 기준 | 명확성, 논리성, 깊이, 넓이 |
| STEP 3 | 파인만 기법 | 쉬운 설명, 논리적 공백 및 반론 대응 |
| STEP 4 | PREP 프레임워크 | 주장, 이유, 구체적인 사례 |
| STEP 5 | PREP 및 커뮤니케이션 7C 원칙 | 명확성, 간결성, 구체성, 일관성 |

#### AI 응답 관리

- 프롬프트를 별도 리소스 파일로 관리
- JSON Schema를 통해 AI 응답 구조 지정
- Jackson을 활용한 JSON 파싱
- 필수 데이터 및 평가 상태 유효성 검증
- 일시적인 외부 API 오류에 대한 재시도
- 피드백 생성 실패 시 예외 처리

### 7. 인증 및 접근 권한 관리

Google OAuth 2.0을 통한 소셜 로그인과 JWT 기반 API 인증을 구현했습니다.

```mermaid
sequenceDiagram
    participant U as 사용자
    participant FE as Frontend
    participant BE as Spring Boot
    participant G as Google OAuth
    participant DB as MySQL

    U->>FE: Google 로그인 선택
    FE->>BE: OAuth 로그인 시작
    BE-->>U: Google 인증 페이지로 이동
    U->>G: 로그인 및 권한 동의
    G-->>U: 인증 코드와 함께 콜백으로 이동
    U->>BE: 인증 코드 전달
    BE->>G: 인증 코드 교환 및 사용자 정보 요청
    G-->>BE: Google 사용자 정보
    BE->>DB: 회원 조회 또는 등록
    BE->>BE: 서비스 JWT 발급
    BE-->>FE: 로그인 성공 리디렉션
    FE->>BE: JWT를 포함한 API 요청
    BE-->>FE: 사용자별 데이터 반환
```

인증이 필요한 API는 다음 형식의 요청 헤더를 사용합니다.

```http
Authorization: Bearer {JWT}
```

학습 세션 조회 및 수정 시에는 인증된 사용자와 해당 세션의 소유자가 일치하는지 추가로 검증합니다.

```java
sessionRepository.findByIdAndUserId(sessionId, userId)
```

### 8. 연속 학습일 관리

STEP 5 최종 제출 시 한국 시간을 기준으로 학습일을 갱신합니다.

| 조건 | 처리 방식 |
|---|---|
| 최초 학습 완료 | 1일로 설정 |
| 같은 날 추가 학습 완료 | 기존 연속 학습일 유지 |
| 전날에 이어 학습 완료 | 연속 학습일 1 증가 |
| 하루 이상 학습 공백 발생 | 1일로 초기화 |

### 9. 월간 학습 통계 및 어휘 분석

월간 레포트에서는 사용자별 완료 학습 기록을 조회하여 통계를 계산합니다.

#### 학습 통계

- 해당 월의 일간 학습 완료 횟수 집계
- 중복 날짜 제거 후 최장 연속 학습일 계산
- 단계별 `GOOD`, `NEEDS_WORK` 횟수 집계
- 단계별 `GOOD` 비율 계산

#### 최다 사용 단어 분석

사용자가 작성한 학습 데이터를 기반으로 단어 사용 빈도를 계산합니다.

```mermaid
flowchart TD
    A["월별 완료 학습 기록 조회"] --> B["사용자 작성 텍스트 추출"]
    B --> C["정규표현식 기반 한글 단어 추출"]
    C --> D["조사 및 불용어 제거"]
    D --> E["HashMap 기반 빈도수 집계"]
    E --> F["빈도수 내림차순 정렬"]
    F --> G["동률 시 가나다순 정렬"]
    G --> H["상위 4개 단어 반환"]
```

학습 횟수와 단계별 통계는 일간 학습을 기준으로 집계하며, 어휘 분석에는 완료된 일간·주간·월간 학습 답변을 활용합니다.

현재 어휘 분석은 정규표현식과 조사 제거 규칙을 기반으로 하므로 형태소 분석에 비해 일부 단어 구분에 한계가 있습니다.

#### 월간 레포트 응답 예시

```json
{
  "year": 2026,
  "month": 12,
  "completedCount": 2,
  "longestStreak": 1,
  "topWord": "과정",
  "topWords": [
    { "word": "과정", "count": 17 },
    { "word": "결과", "count": 13 },
    { "word": "시험", "count": 12 },
    { "word": "경험", "count": 8 }
  ],
  "steps": [
    {
      "step": 2,
      "good": 1,
      "needsWork": 0,
      "goodRate": 100
    },
    {
      "step": 3,
      "good": 1,
      "needsWork": 0,
      "goodRate": 100
    },
    {
      "step": 4,
      "good": 1,
      "needsWork": 0,
      "goodRate": 100
    },
    {
      "step": 5,
      "good": 1,
      "needsWork": 0,
      "goodRate": 100
    }
  ]
}
```

### 10. 공통 예외 처리

API 전반에서 일관된 오류 응답을 제공하기 위해 공통 예외 처리 구조를 적용했습니다.

| 클래스 | 역할 |
|---|---|
| `ErrorCode` | 오류 코드, HTTP 상태 및 메시지 관리 |
| `BusinessException` | 비즈니스 로직 예외 전달 |
| `ErrorResponse` | 공통 오류 응답 형식 |
| `GlobalExceptionHandler` | 컨트롤러 및 서비스 예외 처리 |
| `SecurityExceptionHandler` | 인증 및 접근 권한 관련 오류 처리 |

#### 오류 응답 예시

```json
{
  "status": 404,
  "code": "SESSION_NOT_FOUND",
  "message": "학습 세션을 찾을 수 없습니다."
}
```

| HTTP Status | 주요 발생 상황 |
|---|---|
| 400 Bad Request | 잘못된 입력값 |
| 401 Unauthorized | 로그인 또는 인증 필요 |
| 403 Forbidden | 접근 권한 부족 |
| 404 Not Found | 사용자, 문장, 학습 세션 등 조회 실패 |

---

## 프로젝트 구조

```text
src/main
├── java/com/gdg/textalk
│   ├── TextalkApplication.java
│   │
│   ├── domain
│   │   ├── ai
│   │   │   ├── client
│   │   │   ├── config
│   │   │   ├── dto
│   │   │   └── prompt
│   │   │
│   │   ├── home
│   │   ├── learning
│   │   ├── notification
│   │   ├── record
│   │   ├── report
│   │   ├── sentence
│   │   └── user
│   │
│   └── global
│       ├── auth
│       ├── config
│       ├── exception
│       └── util
│
└── resources
    ├── application.yaml
    ├── data.sql
    └── prompts
        ├── step3-question.txt
        └── step6-feedback.txt
```

### 도메인별 역할

| 패키지 | 역할 |
|---|---|
| `ai` | Gemini API 클라이언트 및 프롬프트 관리 |
| `home` | 홈 화면 학습 현황 조회 |
| `learning` | 학습 세션, 단계별 답변, AI 평가 및 어휘 분석 |
| `notification` | 알림 목록 및 읽음 처리 |
| `record` | 학습 캘린더 및 상세 기록 조회 |
| `report` | 월간 통계 및 레포트 생성 |
| `sentence` | 일간·월간 문장 선별 및 스케줄링 |
| `user` | 사용자 정보 및 약관 동의 관리 |
| `global` | 인증, 설정, 공통 예외 및 유틸리티 |

---

## API 명세

전체 요청 및 응답 DTO는 Swagger UI에서 확인할 수 있습니다.

- [Production Swagger UI](https://backend-part-production-aad244a2.up.railway.app/swagger-ui/index.html)
- [Local Swagger UI](http://localhost:8080/swagger-ui/index.html)

### 사용자 및 인증

| Method | Endpoint | 설명 |
|---|---|---|
| GET | `/oauth2/authorization/google` | Google 로그인 |
| GET | `/api/users/me` | 내 정보 조회 |
| PATCH | `/api/users/me/nickname` | 닉네임 변경 |
| PATCH | `/api/users/me/terms` | 필수 약관 동의 |

### 홈 및 문장

| Method | Endpoint | 설명 |
|---|---|---|
| GET | `/api/home` | 홈 화면 학습 현황 조회 |
| GET | `/api/sentences/today` | 사용자별 오늘의 문장 조회 |
| GET | `/api/sentences/monthly` | 이달의 공통 문장 조회 |

### 학습 세션

| Method | Endpoint | 설명 |
|---|---|---|
| POST | `/api/learning/sessions` | 학습 세션 생성 |
| GET | `/api/learning/sessions/{sessionId}` | 학습 세션 조회 |
| PUT | `/api/learning/sessions/{sessionId}/step1` | 주제 이해 답변 저장 |
| PUT | `/api/learning/sessions/{sessionId}/step2` | 질문과 답변 저장 |
| POST | `/api/learning/sessions/{sessionId}/step3/question` | AI 역질문 생성 |
| PUT | `/api/learning/sessions/{sessionId}/step3` | 역질문 답변 저장 |
| PUT | `/api/learning/sessions/{sessionId}/step4` | 생각 구조화 답변 저장 |
| GET | `/api/learning/sessions/{sessionId}/presentation-situation` | 발표 상황 조회 |
| POST | `/api/learning/sessions/{sessionId}/step5` | 최종 답변 제출 |
| POST | `/api/learning/sessions/{sessionId}/feedback` | AI 최종 피드백 생성 |
| POST | `/api/learning/transcribe` | 음성 파일 텍스트 변환 |

### 학습 기록 및 레포트

| Method | Endpoint | 설명 |
|---|---|---|
| GET | `/api/records?year={year}&month={month}` | 월별 학습 기록 조회 |
| GET | `/api/records/{sessionId}` | 학습 기록 상세 조회 |
| GET | `/api/reports/monthly?year={year}&month={month}` | 월간 레포트 조회 |

### 알림

| Method | Endpoint | 설명 |
|---|---|---|
| GET | `/api/notifications` | 알림 목록 조회 |
| PATCH | `/api/notifications/{notificationId}/read` | 알림 읽음 처리 |

### 학습 세션 생성 예시

```http
POST /api/learning/sessions
Authorization: Bearer {JWT}
Content-Type: application/json
```

```json
{
  "learningType": "DAILY"
}
```

`learningType`에 따라 학습 세션을 구분하며, 생략할 경우 기본값은 `DAILY`입니다.

| learningType | 학습 유형 |
|---|---|
| `DAILY` | 오늘의 문장 학습 |
| `WEEKLY` | 주간 테스트 |
| `MONTHLY` | 월간 테스트 |

#### 응답 예시

```json
{
  "sessionId": 8,
  "dailySentenceId": 45,
  "monthlySentenceId": null,
  "learningType": "DAILY",
  "sentence": "과정은 결과만큼 중요하다.",
  "status": "IN_PROGRESS",
  "currentStep": 1
}
```

### 음성 입력 API

```http
POST /api/learning/transcribe
Authorization: Bearer {JWT}
Content-Type: multipart/form-data
```

| Parameter | Type | 설명 |
|---|---|---|
| file | File | 음성 파일 |

- 최대 파일 크기 10MB
- 최대 요청 크기 12MB
- `audio/*` MIME Type을 사용하는 음성 파일 지원

#### 응답 예시

```json
{
  "text": "저는 과정이 결과만큼 중요하다고 생각합니다."
}
```

### 학습 기록 상세 응답

기존 학습 답변과 단계별 평가 결과에 더해 화면 구성에 필요한 세부 정보를 제공합니다.

| 단계 | 추가 반환 필드 |
|---|---|
| STEP 2 | `question1`, `answer1`, `question2`, `answer2` |
| STEP 3 | `aiQuestion` |
| STEP 4 | `claim`, `reason`, `example` |
| STEP 4 월간 테스트 | `content` |
| STEP 5 | `mode` |
| 주간 테스트 | `previousStepResults` |

AI 역질문 저장 기능 도입 이전에 생성된 기록은 `aiQuestion`이 `null`일 수 있습니다.

---

## 로컬 실행 방법

### 1. 실행 환경

- JDK 21
- MySQL
- Google OAuth 2.0 클라이언트
- Gemini API Key
- Gradle Wrapper

### 2. 저장소 복제

```bash
git clone https://github.com/GDG-Growthon/Backend-part.git
cd Backend-part
```

### 3. 데이터베이스 생성

```sql
CREATE DATABASE IF NOT EXISTS textalk
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

### 4. 환경변수 설정

IntelliJ IDEA의 Run Configuration 또는 운영체제 환경변수에 다음 값을 설정합니다.

| 환경변수 | 필수 여부 | 설명 |
|---|---|---|
| `DB_URL` | 필수 | MySQL JDBC 연결 주소 |
| `DB_USERNAME` | 필수 | MySQL 사용자 이름 |
| `DB_PASSWORD` | 필수 | MySQL 비밀번호 |
| `GOOGLE_CLIENT_ID` | 필수 | Google OAuth Client ID |
| `GOOGLE_CLIENT_SECRET` | 필수 | Google OAuth Client Secret |
| `GEMINI_API_KEY` | 필수 | Gemini API 인증 키 |
| `JWT_SECRET` | 필수 | JWT 서명용 비밀 키 |
| `OAUTH2_REDIRECT_URI` | 선택 | 인증 성공 후 프론트엔드 이동 주소 |
| `PORT` | 선택 | 서버 포트, 기본값 8080 |

```properties
DB_URL=jdbc:mysql://localhost:3306/textalk
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
GEMINI_API_KEY=your_gemini_api_key
JWT_SECRET=your_secure_jwt_secret
OAUTH2_REDIRECT_URI=http://localhost:5173/oauth/callback
PORT=8080
```

위 값은 환경변수 형식 예시입니다. 실제 인증 정보는 로컬 실행 환경 또는 배포 플랫폼의 환경변수 관리 기능을 사용하여 설정합니다.

> API Key, Client Secret, JWT Secret 및 DB 비밀번호를 Git 저장소에 커밋하지 않습니다.

### 5. Google OAuth 설정

Google Cloud Console의 OAuth 클라이언트에 로컬 백엔드 콜백 주소를 등록합니다.

```text
http://localhost:8080/login/oauth2/code/google
```

로컬 프론트엔드로 로그인 결과를 전달할 경우 다음 주소를 사용합니다.

```text
http://localhost:8080/oauth2/authorization/google?client=local
```

### 6. 서버 실행

#### Windows

```powershell
.\gradlew.bat bootRun
```

#### macOS / Linux

```bash
./gradlew bootRun
```

### 7. 프로젝트 빌드

```bash
./gradlew clean build
```

Windows에서는 다음 명령어를 사용합니다.

```powershell
.\gradlew.bat clean build
```

### 8. Swagger 접속

서버 실행 후 아래 주소로 접속합니다.

```text
http://localhost:8080/swagger-ui/index.html
```

인증이 필요한 API는 Google 로그인 후 발급받은 JWT를 Swagger의 Authorize 기능에 입력하여 테스트합니다.

### 데이터베이스 초기화

현재 프로젝트는 개발 환경에서 다음 설정을 사용합니다.

```yaml
spring:
  sql:
    init:
      mode: always
      encoding: UTF-8

  jpa:
    defer-datasource-initialization: true
    hibernate:
      ddl-auto: update
```

Hibernate의 엔티티 매핑을 기반으로 테이블 구조를 갱신하고 `data.sql`을 통해 초기 데이터를 등록합니다.

기존 DB의 UNIQUE 제약조건 변경이나 데이터 마이그레이션은 별도의 검토가 필요합니다.

---

## 트러블슈팅

### 1. 동시 요청에 의한 문장 중복 배정

#### 문제

동일 사용자의 요청이 동시에 발생할 경우 각각의 요청이 기존 배정 기록이 없는 상태를 조회하면서 중복 저장을 시도할 수 있었습니다.

#### 해결

사용자와 날짜, 문장 및 사이클을 기준으로 복합 UNIQUE 제약조건을 적용하고 저장 충돌 발생 시 기존 배정 결과를 조회하도록 구현했습니다.

#### 결과

동일 조건의 요청 20건을 병렬로 전송하여 모두 동일한 문장 배정 ID를 반환하고 DB에 하나의 배정 기록만 존재하는 것을 확인했습니다.

---

### 2. Swagger Mixed Content 오류

#### 문제

Railway에 배포한 Swagger UI에서 API 요청을 실행하면 `Failed to fetch` 오류가 발생했습니다.

#### 원인

HTTPS로 접속한 Swagger UI에서 HTTP 주소로 API를 요청하면서 브라우저의 Mixed Content 정책에 의해 요청이 차단될 수 있는 상황이었습니다.

#### 해결

Swagger의 서버 URL 설정을 수정하여 배포 환경에 맞는 프로토콜로 API를 호출하도록 구성했습니다.

---

### 3. Google OAuth 리디렉션 오류

#### 문제

로컬 환경에서는 정상적으로 동작하던 Google 로그인이 배포 환경에서 `redirect_uri_mismatch` 오류를 반환했습니다.

#### 원인

Railway의 프록시를 거치면서 Spring Boot가 외부 HTTPS 요청의 주소를 HTTP로 생성하는 문제가 발생했습니다.

#### 해결

```yaml
server:
  port: ${PORT:8080}
  forward-headers-strategy: framework
```

프록시가 전달하는 원래 요청 정보를 Spring Boot가 반영하도록 설정했습니다.

#### 결과

배포 환경에서 Google 로그인, 사용자 등록 및 JWT 인증 API의 정상 동작을 확인했습니다.

---

### 4. 연속 학습일 갱신 누락

#### 문제

학습을 완료해도 사용자의 연속 학습일과 마지막 학습 날짜가 갱신되지 않았습니다.

#### 원인

사용자 엔티티에 정의된 연속 학습일 갱신 메서드가 학습 완료 시 호출되지 않았습니다.

#### 해결

STEP 5 최종 제출 시 한국 시간 기준으로 연속 학습일을 갱신하도록 수정했습니다.

```java
session.complete();

User user = session.getUser();

LocalDate today = LocalDate.now(
        ZoneId.of("Asia/Seoul")
);

user.updateStreak(today);
```

---

### 5. 월간 테스트 학습 기록 조회 오류

#### 문제

일간 학습을 기준으로 작성된 상세 조회 로직이 월간 테스트 세션에서도 일간 문장 객체에 접근하는 문제가 있었습니다.

#### 원인

월간 테스트 세션은 `monthlySentence`를 참조하므로 `dailySentence`가 존재하지 않을 수 있습니다.

#### 해결

학습 유형에 따라 올바른 문장을 반환하는 공통 메서드를 활용했습니다.

```java
public Sentence getSentence() {

    if (learningType == LearningType.MONTHLY) {
        return monthlySentence.getSentence();
    }

    return dailySentence.getSentence();
}
```

월간 STEP 4 자유 서술형 답변과 주간 테스트의 실제 학습 날짜도 유형별로 구분하여 반환하도록 개선했습니다.

---

### 6. 월간 레포트 통계 집계 오류

#### 문제

전체 기간의 학습 횟수가 월간 학습 횟수로 반환되고, 현재 연속 학습일이 월별 최장 연속 학습일로 사용되는 문제가 있었습니다.

#### 해결

한국 시간 기준 월별 조회 범위를 설정하고 완료된 일간 학습 기록을 대상으로 통계를 계산하도록 변경했습니다.

최장 연속 학습일은 학습 날짜의 중복을 제거한 후 날짜순으로 정렬하여 연속된 날짜의 최댓값을 계산하도록 구현했습니다.

---

## 기능 검증

Swagger UI, MySQL 및 PowerShell을 활용하여 주요 기능을 검증했습니다.

| 검증 항목 | 검증 환경 | 결과 |
|---|---|---|
| Google OAuth 로그인 | Local / Railway | 정상 |
| JWT 인증 및 사용자 정보 조회 | Local / Railway | 정상 |
| 사용자별 일간 문장 배정 | Local / Railway | 정상 |
| 일간 문장 사이클 전환 | Local | 정상 |
| 일간 문장 병렬 요청 20건 | Local | 정상 |
| 월간 문장 병렬 요청 20건 | Local | 정상 |
| 월간 문장 조회 | Local / Railway | 정상 |
| 일간·주간·월간 상세 기록 조회 | Local | 정상 |
| AI 역질문 생성 | Local / Railway | 정상 |
| AI 역질문 저장 및 재조회 | Local | 정상 |
| 음성 텍스트 변환 | Local | 정상 |
| AI 최종 피드백 생성 및 저장 | Local / Railway | 정상 |
| 연속 학습일 최초 갱신 | Railway | 정상 |
| 월간 레포트 통계 조회 | Local / Railway | 정상 |
| 최다 사용 단어 및 횟수 조회 | Local / Railway | 정상 |
| 빈 월간 레포트 조회 | Local | 정상 |
| 잘못된 월 입력 예외 처리 | Local | 정상 |

---

## 향후 개선 사항

### 학습 및 평가

- 월간 테스트 재응시 정책 및 최종 결과 관리
- 단계별 AI 채점 기준 및 점수 범위 표준화
- 동일 세션에 대한 중복 피드백 요청 방지
- AI 평가 결과의 일관성 검증

### 통계 및 레포트

- 주간 테스트 전후 개선율 분석
- 월간 테스트 결과 및 코멘트 통합
- 형태소 분석을 활용한 한국어 어휘 분석 정확도 개선
- 장기 학습 추세 시각화를 위한 통계 API 확장

### 안정성 및 성능

- 단위 테스트 및 통합 테스트 자동화
- AI 요청 처리 방식 및 응답 대기 시간 개선
- 대규모 문장 데이터에 대한 조회 최적화
- DB 마이그레이션 도구 도입
- 알림 자동 생성 기능 확장
