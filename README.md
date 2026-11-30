# TEXTALK Backend

TEXTALK 서비스의 백엔드 Repository입니다.

## 기술 스택

- Language: Java 17
- Framework: Spring Boot
- ORM: Spring Data JPA, Hibernate
- Database: MySQL
- Build Tool: Gradle
- API Test: Postman
- Version Control: Git, GitHub

## 주요 구현 기능

### 오늘의 문장 (Daily Sentence)

매일 하나의 문장을 무작위로 선정하여 모든 사용자에게 동일한 문장을 제공하는 기능입니다.

- 한국 시간 기준 매일 자정에 오늘의 문장 자동 선정
- 데이터 베이스에 등록된 모든 문장을 한 번씩 선정한 후 새로운 사이클 시작
- 동일 사이클 내 문장 중복 선정 방지
- 서버 재시작 이후에도 기존 선정 기록 유지(`ddl-auto: update`)
- 동시 요청에 따른 중복 저장 및 데이터베이스 충돌 처리

## 프로젝트 구조

| 패키지 | 역할 |
|---|---|
| domain | 엔티티 정의 |
| repository | 데이터 조회 및 쿼리 처리 |
| service | 문장 선정 규칙 및 동시성 처리 |
| controller | API 요청 및 응답 처리 |
| dto | API 응답 데이터 변환 |
| scheduler | 정해진 시간에 문장 자동 선정 |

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

`sentence_id`와 `cycle`에 복합 유일성 제약조건을 적용해서 동일 사이클 내 문장의 중복 선정을 방지합니다.

## 향후 개선 사항

- 사이클 전환 시 이틀 연속 동일 문장이 선정되는 문제 검토

- 문장 목록 및 관리 방식 구체화

- 데이터베이스 설정 및 예외 처리 개선
