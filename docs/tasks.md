# OnTime 태스크

> 작성: Claude · 구현: Codex · 리뷰: Claude + 사람
> 상태 표시: `[ ]` 할 일 · `[x]` 완료(확인 명령어 통과) · `[?]` 질문 대기(`docs/questions.md` 참고)
> 담당: **A** = 백엔드·데이터 · **B** = 프론트·경로 · 구현 주체: `Codex` / `Claude`(뼈대·조사) / `사람`
> 커밋: `[태스크 N] 요약`

## 작성 형식
```markdown
- [ ] N. 태스크 이름 — 담당 / 구현 주체 / 예정일
  - 파일: 만들거나 고칠 파일 경로
  - 내용: 무엇을 구현하는지 (architecture.md의 어느 부분인지)
  - 완료 기준: 결과로 확인할 수 있는 조건
  - 확인: 실행할 명령어
```

---

## 0단계 · 준비 (1일차)

- [ ] 1. 외부 API 키 신청 — A·B / 사람 / 1일차
  - 내용: 공공데이터포털 TAGO(버스정류소정보, 버스도착정보, 버스위치정보, 버스노선정보), ODsay LAB, 카카오 개발자(JavaScript 키, REST API 키), AI API 키
  - 완료 기준: 각자 로컬 `.env`에 키 입력 완료 (저장소에는 올리지 않음)
  - 확인: 수동 확인. 승인이 늦어지는 API는 `docs/questions.md`에 기록

- [x] 2. 백엔드 뼈대 — A / Claude / 1일차
  - 파일: `backend/` (Maven Wrapper, `pom.xml`, `OnTimeApplication.java`, `application.yml`), `common/`
  - 내용: Spring Boot 4.0.10 + Java 21 (Spring Initializr 생성). 의존성: webmvc, validation, mybatis-spring-boot-starter 4.0.1, mysql-connector-j, lombok, cache + caffeine. `GET /api/health` → `{"status":"UP"}`. 공통 오류 응답(`ErrorResponse`)과 `GlobalExceptionHandler`
  - 완료 기준: health 엔드포인트 테스트 통과
  - 확인: `cd backend; .\mvnw test`

- [ ] 3. DB 구성 — A / Codex / 1일차
  - 사전 준비(사람): 로컬 MySQL 8에 `scripts/create-local-db.sql` 실행 → `ontime` DB·계정 생성
  - 파일: `.env.example`, `backend/src/main/resources/schema.sql`, `application.yml`
  - 내용: architecture.md 5장 테이블 중 `city, stop, route, route_stop, arrival_snapshot, vehicle_position, pass_event, mismatch_event, reliability_stat` 생성. `CREATE TABLE IF NOT EXISTS`로 작성하고 `spring.sql.init.mode: always`. DB 접속 정보는 환경변수(기본값은 `application.yml` 참고)
  - 완료 기준: 앱 실행 시 테이블이 생성되고, 테이블 존재 확인 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=SchemaTest`

- [ ] 4. 프론트 뼈대 — B / Claude / 1일차
  - 파일: `frontend/` (Vite + Vue 3, vue-router, pinia, axios, vitest)
  - 내용: 개발 서버 `/api` → `localhost:8080` 프록시. 빈 페이지 3개: `SearchView`(정류장 검색), `StopView`(도착 정보), `AlternativesView`(대안 경로). 모바일 기본 레이아웃
  - 완료 기준: 라우팅 테스트 통과, 빌드 성공
  - 확인: `cd frontend; npm run test; npm run build`

## 1단계 · 정류장 검색 + 실시간 도착 (2~3일차)

- [ ] 5. TAGO 응답 샘플 수집 · 데이터 문서화 — A / Claude + 사람 / 2일차
  - 파일: `backend/src/test/resources/fixtures/tago/*.json`, `docs/data-sources.md`
  - 내용: 정류소 검색(이름·좌표), 도착정보, 버스위치, 노선별 정류소 목록의 실제 응답 저장. 필드 의미, 도시코드(광주 포함), 호출 한도, "도착정보 없음"일 때 응답 형태 정리
  - 완료 기준: 4종 fixture와 문서 존재. architecture.md 3장 갱신
  - 확인: 사람 검토

- [ ] 6. TAGO 클라이언트 (정류장·도착) — A / Codex / 2일차
  - 파일: `source/BusDataSource.java`, `source/tago/TagoBusDataSource.java`, `source/tago/dto/*`, 테스트
  - 내용: 공통 인터페이스 정의 후 TAGO 구현: `searchStops(cityCode, keyword)`, `findNearbyStops(lat, lng)`, `getArrivals(cityCode, stopId)`. 응답 1건/여러 건/0건 형태 차이 처리
  - 완료 기준: fixture 기반 파싱 테스트 통과 (0건 = 빈 리스트)
  - 확인: `cd backend; .\mvnw test -Dtest=TagoBusDataSource*`

- [ ] 7. TAGO 클라이언트 (버스 위치·노선 정류소) — A / Codex / 2일차
  - 파일: `source/tago/TagoBusDataSource.java`, 테스트
  - 내용: `getVehiclePositions(cityCode, routeId)`, `getRouteStops(cityCode, routeId)`
  - 완료 기준: fixture 기반 파싱 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=TagoBusDataSource*`

- [ ] 8. 정류장 검색 API — A / Codex / 3일차
  - 파일: `stop/controller`, `stop/service`, `stop/dto`, 캐시 설정, 테스트
  - 내용: `GET /api/stops/search?cityCode=&q=`, `?lat=&lng=`. Caffeine 캐시(10분)
  - 완료 기준: 컨트롤러 테스트(정상·파라미터 누락 400) 통과
  - 확인: `cd backend; .\mvnw test -Dtest=StopController*`

- [ ] 9. 도착 정보 API (신뢰도 없이) — A / Codex / 3일차
  - 파일: `stop/controller`, `stop/service`, `stop/dto/ArrivalResponse.java`, 테스트
  - 내용: `GET /api/stops/{cityCode}/{stopId}/arrivals` → 노선별 남은 시간·남은 정류장 수. 캐시 20초. 응답에 `reliability` 필드 자리만 만들어 둠(null)
  - 완료 기준: 컨트롤러 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=StopController*`

- [ ] 10. 정류장 검색 화면 — B / Codex / 2~3일차
  - 파일: `frontend/src/views/SearchView.vue`, `src/api/stops.js`, `src/components/StopList.vue`, 테스트
  - 내용: 도시 선택 + 검색어 입력, "내 주변 정류장" 버튼(브라우저 위치), 결과 클릭 시 `StopView`로 이동
  - 완료 기준: 검색 결과 렌더링 컴포넌트 테스트 통과
  - 확인: `cd frontend; npm run test`

- [ ] 11. 도착 정보 화면 — B / Codex / 3일차
  - 파일: `frontend/src/views/StopView.vue`, `src/components/ArrivalItem.vue`, 테스트
  - 내용: 노선별 남은 시간·정류장 수, 30초 자동 새로고침, "도착 정보 없음" 표시
  - 완료 기준: 도착 목록·빈 상태 렌더링 테스트 통과
  - 확인: `cd frontend; npm run test`

## 2단계 · 운행 기록 수집 + 어긋남 탐지 (3~5일차)

- [ ] 12. 수집기 — A / Codex / 3일차
  - 파일: `collector/CollectorScheduler.java`, `collector/CollectorProperties.java`, `collector/mapper/*`, `mapper/*.xml`, 테스트
  - 내용: `application.yml`의 수집 대상(도시코드, 노선 목록, 정류장 목록, 시간대)을 읽어 1분마다 `vehicle_position`·`arrival_snapshot` 저장. 시간대 밖이면 건너뜀. 실패해도 다음 주기 계속
  - 완료 기준: 가짜 BusDataSource로 저장 호출 검증, 시간대 밖 skip 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=Collector*`

- [ ] 13. 수집 운영 시작 — A / 사람 / 3일차
  - 내용: 광주송정역 주변 정류장과 경유 노선을 수집 대상으로 지정, 수집 시간대 21:00~01:00. **밤새 켜져 있는 PC나 서버에서 실행** (노트북을 끄면 기록이 끊김)
  - 완료 기준: 다음 날 `vehicle_position`에 기록이 쌓여 있음
  - 확인: `SELECT COUNT(*) FROM vehicle_position;`

- [ ] 14. 통과 이벤트 생성 — A / Codex / 4일차
  - 파일: `collector/PassEventDetector.java`, 테스트
  - 내용: 같은 차량의 연속 위치 기록에서 "정류장 X를 지나감" 추출 → `pass_event` 저장
  - 완료 기준: 시나리오 테스트(정상 진행, 정류장 건너뜀, 기록 끊김) 통과
  - 확인: `cd backend; .\mvnw test -Dtest=PassEventDetector*`

- [ ] 15. 어긋남 탐지 — A / Codex / 4~5일차
  - 파일: `reliability/MismatchDetector.java`, 테스트
  - 내용: **INVISIBLE**(숨은 버스): `pass_event`가 있는데 직전 15분간 해당 정류장 `arrival_snapshot`에 그 노선 정보가 없었음. **PHANTOM**(유령버스): 2분 이내 도착 예측이 있었는데 이후 10분간 `pass_event` 없음 → `mismatch_event` 저장
  - 완료 기준: 두 유형과 정상 케이스 시나리오 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=MismatchDetector*`

- [ ] 16. 카카오맵 표시 — B / Codex / 4~5일차
  - 파일: `frontend/src/components/KakaoMap.vue`, `SearchView.vue`, `StopView.vue`
  - 내용: JS 키는 환경변수(`VITE_KAKAO_JS_KEY`). 검색 결과 마커, 정류장 위치 표시
  - 완료 기준: 빌드 성공 + 사람이 화면 확인
  - 확인: `cd frontend; npm run build`

## 3단계 · 신뢰도 판정 (6~7일차)

- [ ] 17. 신뢰도 통계 집계 — A / Codex / 6일차
  - 파일: `reliability/ReliabilityStatAggregator.java`, 매퍼, 테스트
  - 내용: `pass_event`·`mismatch_event`로 노선·정류장·요일유형(평일/주말)·시간대(1시간)별 통계 갱신. 매일 새벽 + 수동 실행
  - 완료 기준: 집계 결과 검증 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=ReliabilityStat*`

- [ ] 18. 신뢰도 판정 엔진 — A / Codex / 6~7일차
  - 파일: `reliability/ReliabilityJudge.java`, `reliability/Signal*.java`, 테스트
  - 내용: architecture.md 4장 "신뢰도 판정" 표의 신호를 받아 `CONFIRMED / LIKELY / UNCERTAIN / LIKELY_ENDED` + 근거 문장 목록 반환. 규칙 기반
  - 완료 기준: 신호 조합별 테스트 10개 이상 통과 (특히 "도착 정보 없음 + 과거 통과 기록 높음 → LIKELY")
  - 확인: `cd backend; .\mvnw test -Dtest=ReliabilityJudge*`

- [ ] 19. 도착 정보 API에 신뢰도 연결 — A / Codex / 7일차
  - 파일: `stop/service`, `reliability/ReliabilityService.java`, 테스트
  - 내용: 도착 정보가 없는 노선도 시간표·통계상 운행 가능성이 있으면 목록에 포함하고 신뢰도·근거를 채움. `GET /api/routes/{cityCode}/{routeId}/reliability` 추가
  - 완료 기준: 컨트롤러 테스트 통과
  - 확인: `cd backend; .\mvnw test`

- [ ] 20. 신뢰도 표시 UI — B / Codex / 6~7일차
  - 파일: `frontend/src/components/ReliabilityBadge.vue`, `ArrivalItem.vue`, 테스트
  - 내용: 등급별 배지(색 + 글자), 탭하면 근거 펼침. "도착 정보 없음"이어도 LIKELY면 "정보는 없지만 올 가능성 높음" 표시
  - 완료 기준: 등급별 렌더링 테스트 통과
  - 확인: `cd frontend; npm run test`

## 4단계 · 막차 대안 경로 + AI (8~9일차)

- [ ] 21. 경로 API 클라이언트 (ODsay · 카카오) — B / Codex / 8일차
  - 파일: `journey/JourneyProvider.java`, `journey/odsay/OdsayJourneyProvider.java`, `journey/taxi/KakaoTaxiEstimator.java`, `place/*`, fixtures, 테스트
  - 내용: `JourneyProvider` 인터페이스 정의 후 ODsay 구현(대중교통 경로). 카카오모빌리티 자동차 경로로 택시 예상 요금·시간. 카카오 로컬 장소 검색(`GET /api/places/search`)
  - 완료 기준: fixture 기반 파싱 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=Odsay*,KakaoTaxi*,Place*`

- [ ] 22. 대안 경로 API — B / Codex / 8일차
  - 파일: `journey/controller`, `journey/service`, `journey/dto`, `journey/simple/SimpleJourneyProvider.java`, 테스트
  - 내용: `POST /api/journeys/alternatives` (출발 좌표, 목적지 좌표, 출발 시각) → 대중교통 경로 + 택시를 소요시간·요금·환승 수로 정규화해 정렬. 대중교통 경로의 버스 구간에 신뢰도(19번) 표시. **ODsay 실패·키 없음 시 `SimpleJourneyProvider`(같은/근처 정류장의 다른 버스 + 도보)로 대체**하고 응답에 `fallback: true` 표시
  - 완료 기준: 컨트롤러 테스트(정상 / ODsay 실패 시 대체) 통과
  - 확인: `cd backend; .\mvnw test -Dtest=Journey*`

- [ ] 23. AI 요약 — B / Codex / 9일차
  - 파일: `ai/AiClient.java`(인터페이스), `ai/HttpAiClient.java`, `ai/AiProperties.java`, `journey/service`, 테스트
  - 내용: 대안 목록을 근거로 2~3문장 추천 요약. 공급자·모델·키는 환경변수. **AI 실패·시간 초과(5초) 시 요약 없이 목록만 반환**. 프롬프트에 "주어진 경로 외의 정보를 만들지 말 것" 명시
  - 완료 기준: 가짜 AiClient로 정상·실패 테스트 통과
  - 확인: `cd backend; .\mvnw test -Dtest=*Ai*,Journey*`

- [ ] 24. 대안 경로 화면 — B / Codex / 8~9일차
  - 파일: `frontend/src/views/AlternativesView.vue`, `src/components/RouteOption.vue`, `src/api/journeys.js`, 테스트
  - 내용: 목적지 검색(장소 검색 API) → 대안 목록(수단, 시간, 요금, 환승) + AI 요약. 도착 정보 화면에서 "불확실 / 종료 유력"일 때 "다른 방법 찾기" 버튼으로 진입
  - 완료 기준: 목록·요약 없음 상태 렌더링 테스트 통과
  - 확인: `cd frontend; npm run test`

## 5단계 · 마무리 (10일차)

- [ ] 25. 통합 점검 · 시연 시나리오 — A·B / 사람 + Claude / 10일차
  - 파일: `README.md`, `docs/demo.md`
  - 내용: 광주송정역 막차 시나리오로 처음부터 끝까지 시연. 수집된 실제 어긋남 사례 정리. 실행 방법 README 작성
  - 완료 기준: 전체 테스트 통과 + 시나리오대로 시연 성공
  - 확인: `cd backend; .\mvnw test` · `cd frontend; npm run test; npm run build`
