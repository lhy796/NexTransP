# AGENTS.md — OnTime 공통 규칙

이 파일은 이 저장소에서 일하는 모든 에이전트(Claude, Codex)가 따르는 단일 규칙 파일이다.
규칙을 바꿀 때는 이 파일만 고친다. (`CLAUDE.md`는 이 파일을 불러온다.)

## 역할 분담
- **Claude (설계 · 리뷰)**: `docs/architecture.md`, `docs/tasks.md`를 작성·갱신하고, 뼈대 코드(폴더 구조, 설정, 타입/인터페이스, 테스트 틀)를 만든다. 구현 결과를 리뷰한다.
- **Codex (구현)**: `docs/tasks.md`의 태스크를 위에서부터 하나씩 구현한다.
- **사람**: 설계와 태스크 목록을 승인하고, 커밋과 병합을 결정한다.

## 작업 전 반드시 읽을 것
1. `docs/architecture.md` — 기술 스택, 폴더 구조, 데이터 모델, API 명세
2. `docs/tasks.md` — 할 일 목록과 각 태스크의 완료 기준
3. `docs/questions.md` — 아직 답이 없는 질문 (관련 태스크는 건너뛴다)

## 구현 규칙 (Codex)
- 한 번에 하나의 태스크만 구현한다. 지시받은 범위를 넘어서지 않는다.
- 태스크에 적힌 **확인 명령어**를 실행해 통과한 뒤에만 `[ ]` → `[x]`로 바꾼다.
- 명세와 다르거나 애매한 점이 있으면 **임의로 결정하지 말고** `docs/questions.md`에 적은 뒤, 해당 태스크를 `[?]`로 표시하고 다음 태스크로 넘어간다.
- `docs/architecture.md`는 수정하지 않는다. 설계 변경이 필요하면 `docs/questions.md`에 제안으로 적는다.
- 명세에 없는 패키지를 새로 추가하지 않는다. 필요하면 질문으로 남긴다.
- 커밋은 태스크 단위로 한다. (사람이 요청한 경우에만 커밋)

## 커밋 메시지 규칙 (모든 에이전트 공통)
- 모든 커밋 메시지는 **한글**로 작성한다. (코드 식별자·파일명·라이브러리명은 원문 그대로)
- 제목 형식: `[태스크 N] 요약` — 태스크와 무관한 작업은 `[설정]`, `[문서]`, `[수정]`, `[리팩터링]` 중 하나를 쓴다.
- 제목은 50자 이내, 마침표 없이. 필요하면 한 줄 띄우고 본문에 무엇을·왜 바꿨는지 적는다.
- 예: `[태스크 3] 로그인 API 라우터 구현`

## 설계 · 리뷰 규칙 (Claude)
- 태스크는 Codex가 혼자서 끝낼 수 있는 크기로 쪼갠다. 모든 태스크에 **파일 / 완료 기준 / 확인 명령어**를 적는다.
- 리뷰는 `docs/architecture.md`와 각 태스크의 완료 기준을 기준으로 한다.
- 리뷰 후 `docs/questions.md`의 질문에 답하고, 필요하면 설계와 태스크를 갱신한다.
- 설계를 바꾸면 `docs/architecture.md`의 "결정 기록"에 이유를 남긴다.

## 코드 규칙

### 공통
- 백엔드는 `backend/`, 프론트는 `frontend/`. 서로의 폴더를 한 태스크에서 함께 고치지 않는다. (통합 태스크 제외)
- API 키·비밀번호는 코드에 쓰지 않는다. 환경변수로 읽고, 새 키가 필요하면 `.env.example`에 이름만 추가한다.
- 외부 API(TAGO·ODsay·카카오 REST·AI)는 **백엔드에서만** 호출한다. 프론트에서 직접 호출하는 것은 카카오맵 JS SDK(도메인 제한된 JS 키)뿐이다.

### 백엔드 (Java 21 · Spring Boot 4.0.x · Maven · MyBatis · MySQL 8)
- 패키지 루트: `com.ontime`. 기능별 패키지(`stop`, `collector`, `reliability` …) 안에 `controller / service / mapper / dto`를 둔다.
- DB 접근은 **MyBatis만** 사용한다. JPA 금지. 매퍼 XML은 `src/main/resources/mapper/`에 두고, `map-underscore-to-camel-case: true`.
- 스키마는 `backend/src/main/resources/schema.sql` 한 파일로 관리한다. 테이블·컬럼은 `snake_case`.
- 클래스 `PascalCase`, 메서드·변수 `camelCase`. 요청/응답 DTO는 `XxxRequest` / `XxxResponse`, 매퍼는 `XxxMapper`.
- Lombok 허용 (`@Getter`, `@Builder`, `@RequiredArgsConstructor` 위주. `@Data` 지양).
- 외부 API 클라이언트는 Spring `RestClient`를 사용한다.
- 성공 응답은 DTO를 그대로 반환한다. 오류는 `BusinessException`을 던지고, `GlobalExceptionHandler`가 `ErrorResponse(code, message)`로 바꾼다. 컨트롤러에서 직접 try-catch로 오류 응답을 만들지 않는다.
- Spring Boot 4는 Jackson 3(`tools.jackson.*`)을 쓴다. `com.fasterxml.jackson.databind` 예제 코드를 그대로 쓰지 않는다. (어노테이션 `com.fasterxml.jackson.annotation.*`은 그대로 사용 가능)
- 시간은 `Asia/Seoul` 기준, Java에서는 `LocalDateTime`/`ZonedDateTime` 사용.
- 테스트는 **실제 외부 API를 호출하지 않는다.** 실제 응답을 저장한 `src/test/resources/fixtures/**.json`과 `MockRestServiceServer`(또는 Mockito)로 테스트한다.

### 프론트엔드 (Vue 3 · Vite · JavaScript)
- `<script setup>` Composition API, 상태는 Pinia, HTTP는 axios(`src/api/`에 모음), 라우팅은 vue-router.
- 컴포넌트 파일명 `PascalCase.vue`, 페이지는 `src/views/XxxView.vue`.
- 모바일 우선 반응형. 별도 UI 라이브러리 없이 CSS로 시작한다. (도입 시 질문으로 남길 것)
- JSP 사용 금지.

## 명령어 (Windows PowerShell 기준)
| 목적 | 명령어 |
|---|---|
| DB 준비 (최초 1회) | `mysql -u root -p -e "source scripts/create-local-db.sql"` (프로젝트 루트에서) (로컬 MySQL 8, 서비스 실행 중이어야 함) |
| 백엔드 실행 | `cd backend; .\mvnw spring-boot:run` |
| 백엔드 테스트 (전체) | `cd backend; .\mvnw test` |
| 백엔드 테스트 (일부) | `cd backend; .\mvnw test -Dtest=클래스명*` |
| 프론트 설치 | `cd frontend; npm install` |
| 프론트 개발 서버 | `cd frontend; npm run dev` (`/api` → `localhost:8080` 프록시) |
| 프론트 테스트 | `cd frontend; npm run test` |
| 프론트 빌드 | `cd frontend; npm run build` |
