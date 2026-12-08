# OnTime 아키텍처

> 작성: Claude · 승인: (사람, 대기) · 상태: **초안 v0.2**
> 프로젝트 조건: SSAFY 최종 관통 프로젝트 · 2명 · 2주 · 요구명세서 없음(팀 자체 결정)

## 1. 개요
- **한 줄 설명**: 버스 정보와 실제 운행이 어긋나는 현상을 여러 데이터로 교차 검증해 "실제로 올 확률"을 보여주고, 막차를 놓쳤을 때 목적지까지 갈 대안 경로를 안내하는 전국 서비스.
- **해결할 문제**
  - **유령버스**: 정보에는 있는데 실제로 안 오는 버스 → 기다리다 시간을 잃음
  - **숨은 버스**: 정보에는 없는데(도착정보 없음 / 배차 계획 없음) 실제로 오는 버스 → 불필요하게 다른 수단을 찾음
- **핵심 사용자**: 늦은 시간 역·터미널에 도착해 막차 버스를 타야 하는 사람

### 핵심 기능 (MVP, 2주 범위)
1. **정류장 검색 + 실시간 도착 조회 (전국)** — TAGO 하나로 전국 조회
2. **운행 기록 수집 + 어긋남 탐지** — 광주송정역 주변 정류장, 막차 시간대부터. 버스 위치를 주기적으로 저장해 "정보와 실제가 어긋난 사례"를 찾아낸다 (이 서비스만의 데이터). **3일차부터 가동해 기록을 쌓는다**
3. **교차 검증 신뢰도 표시** — 실시간 도착 예측, 버스 위치, 시간표, 과거 운행 기록을 규칙 기반으로 합쳐 `확실 / 유력 / 불확실 / 운행 종료 유력` + 근거 표시
4. **막차 대안 경로** — 다른 노선·도시철도·택시(예상 요금)·도보 비교. 경로 계산은 ODsay(`JourneyProvider` 뒤에 둠, 장애 시 단순 대안으로 대체), 대안 경로의 버스 구간에도 신뢰도 표시. AI는 결과 요약·추천만

### MVP 이후 (2주 범위 밖)
- 사용자 제보("버스 왔어요 / 안 왔어요")
- 서울·경기·광주 BIS 전용 어댑터 (배차 계획 등 세부 데이터)
- Redis, Flyway, 열차 지연 연계, 수집 지역 확대

### 범위 전략 (전국)
전국의 모든 버스 위치를 상시 수집하는 것은 API 호출 한도상 불가능하다. 그래서:
- **조회는 전국, 요청 시점에 실시간 호출** (+ 짧은 캐시)
- **수집은 선택적으로** — 막차 시간대(예: 21시~다음 날 1시), 주요 역·터미널 주변 정류장, 사용자가 조회·제보한 노선을 우선
- **지역별 데이터 소스 어댑터** — 공통 인터페이스 뒤에 지역별 API를 붙여 지역을 하나씩 늘린다

## 2. 기술 스택
| 영역 | 선택 | 비고 |
|---|---|---|
| 백엔드 | Java 21, Spring Boot 4.0.x | REST API + 수집 스케줄러. MyBatis 스타터가 4.0.x까지만 지원 |
| DB 접근 | MyBatis | XML 매퍼 |
| DB | MySQL 8 | |
| 프론트엔드 | Vue 3 (Vite), HTML/CSS/JS | SPA, 모바일 우선 반응형. **JSP 사용 안 함** |
| 지도 | 카카오맵 JS SDK + 카카오 로컬 API | 지도 표시, 장소·주소 검색 |
| AI | LLM API (API 키) | `AiClient` 인터페이스 뒤에 두고 공급자·키는 환경변수로 설정 |
| 빌드 | Maven (Maven Wrapper `mvnw`) | 백엔드. 프론트는 npm |

### 추가로 필요하다고 제안하는 것
| 항목 | 이유 | 우선순위 |
|---|---|---|
| **Spring `@Scheduled` 수집기** | 운행 기록 수집의 핵심. 별도 인프라 없이 시작 가능 | 필수 |
| **캐시 (Caffeine)** | 같은 정류장 요청이 몰릴 때 외부 API 호출 한도 보호 | 필수 |
| **환경변수 / `.env`로 API 키 관리** | 공공데이터·길찾기·지도·AI 키가 여러 개. 저장소에 절대 올리지 않음 | 필수 |
| **JUnit 5 + Mockito, Vitest** | 태스크별 "확인 명령어"의 기반 | 필수 |
| **`schema.sql` 한 파일로 스키마 관리** | Flyway 대신 단순하게. 스키마 변경은 이 파일만 고친다 | 필수 |
| **로컬 MySQL 8 + `scripts/create-local-db.sql`** | Docker 없이 각자 PC의 MySQL 사용. DB·계정 생성 스크립트 공유 | 필수 |

## 3. 외부 데이터 소스 (조사 필요)
> 아래는 후보 목록이다. 실제 제공 항목, 지역 범위, 호출 한도는 **태스크 0(데이터 소스 조사)**에서 확인 후 이 표를 갱신한다.

| 데이터 | 후보 소스 | 용도 |
|---|---|---|
| 전국 버스 도착·위치·노선 | 국토교통부 TAGO 버스 API (공공데이터포털) | 기본 실시간 소스 |
| 서울 버스 | 서울시 버스 API | TAGO 미포함 또는 세부 데이터 보완 |
| 경기 버스 | 경기도 버스정보 API | 〃 |
| 광주 버스 (배차 계획 포함) | 광주광역시 BIS API | 첫 수집 대상 지역 (개발자 경험 사례) |
| 정류장 위치 | 전국 버스정류장 위치정보 (파일 데이터) | 정류장 검색·지도 |
| 대중교통 길찾기 | ODsay LAB API (대체재: TMAP 대중교통 API) | 대안 경로 계산. 시간표 기반이라 실시간 운행 여부는 모름 |
| 택시·자동차 경로/요금 | 카카오모빌리티 또는 TMAP API | 택시 예상 시간·요금 |
| 열차 도착 | 코레일/SRT 관련 공공 API | (후순위) 열차 지연 시 막차 연계 판단 |

## 4. 백엔드 구조
```
OnTime/
├── backend/         Spring Boot (Maven)
├── frontend/        Vue 3 (Vite)
├── docs/
├── scripts/         로컬 DB 생성 스크립트
└── .env.example
```
```
backend/src/main/java/com/ontime/
├── common/          공통 응답, 예외, 설정
├── source/          외부 API 어댑터 (지역별 구현체)
│   ├── BusDataSource.java        공통 인터페이스: 정류장 / 도착 / 위치 / 노선
│   └── tago/                     MVP는 TAGO만 (서울·경기·광주 BIS는 이후)
├── place/           카카오 로컬 장소 검색 프록시
├── collector/       스케줄러: 위치·도착 스냅샷 저장, 통과 이벤트 생성
├── reliability/     판정 엔진: 여러 신호를 합쳐 신뢰도 산출, 어긋남 탐지, 통계 집계
├── stop/            정류장·노선 조회
├── report/          사용자 제보
├── journey/         대안 경로
│   ├── JourneyProvider.java      공통 인터페이스: 출발·목적지·시각 → 경로 목록
│   ├── odsay/                    기본 구현 (환승·지하철 포함)
│   ├── simple/                   대체 구현: 같은/근처 정류장의 다른 버스(TAGO) + 도보
│   └── taxi/                     카카오모빌리티 자동차 경로로 택시 시간·요금
└── ai/              LLM 호출: 대안 요약·추천 문구, 신뢰도 근거 설명
```
```
frontend/src/
├── views/           정류장 검색, 정류장 도착 정보, 대안 경로
├── components/
├── api/             백엔드 호출
└── stores/          (Pinia)
```

### 신뢰도 판정 (초안)
| 신호 | 예 |
|---|---|
| 실시간 도착 예측 있음 | 강한 "온다" |
| 실시간 위치: 상류 정류장에서 접근 중 | 강한 "온다" (도착 예측이 없어도) |
| 시간표/배차 계획상 남은 운행 | 중간 |
| 과거 같은 요일·시간대에 실제 통과 기록 비율 | 중간~강함 (숨은 버스 판정의 핵심) |
| 최근 사용자 제보 | 보조 |
| 막차 시각 경과 + 위치 없음 + 과거 기록 없음 | 강한 "운행 종료" |

→ 결과: `CONFIRMED`(확실) / `LIKELY`(유력) / `UNCERTAIN`(불확실) / `LIKELY_ENDED`(운행 종료 유력) + 근거 목록

## 5. 데이터 모델 (초안)
| 테이블 | 주요 컬럼 | 설명 |
|---|---|---|
| `city` | city_code, name, source_type | 지역과 사용할 어댑터 |
| `stop` | stop_id, city_code, name, ars_no, lat, lng | 정류장 |
| `route` | route_id, city_code, route_no, route_type, first_time, last_time | 노선 |
| `route_stop` | route_id, seq, stop_id | 노선별 정류장 순서 |
| `dispatch_plan` | route_id, service_date, planned_departure | 배차 계획 (제공 지역만) |
| `arrival_snapshot` | city_code, stop_id, route_id, observed_at, predicted_sec, remaining_stops, vehicle_no, source | "정보가 뭐라고 했나" |
| `vehicle_position` | city_code, route_id, vehicle_no, stop_seq, observed_at, source | "실제로 어디 있었나" |
| `pass_event` | route_id, stop_id, vehicle_no, passed_at, evidence | 위치 기록에서 만든 실제 통과 |
| `mismatch_event` | type(PHANTOM/INVISIBLE), route_id, stop_id, occurred_at, detail | 어긋남 사례 |
| `reliability_stat` | route_id, stop_id, day_type, hour_slot, samples, invisible_rate, phantom_rate | 시간대별 신뢰도 통계 |
| `user_report` | route_id, stop_id, reported_at, kind(ARRIVED/NOT_ARRIVED), client_hash | 사용자 제보 (개인정보 저장 안 함) |

## 6. API 명세 (초안)
| 메서드 | 경로 | 설명 |
|---|---|---|
| GET | `/api/health` | 서버 상태 |
| GET | `/api/stops/search?cityCode=&q=` / `?lat=&lng=` | 정류장 검색 (이름 / 주변) |
| GET | `/api/stops/{cityCode}/{stopId}/arrivals` | 노선별 도착 정보 + 신뢰도 + 근거 |
| GET | `/api/routes/{cityCode}/{routeId}/reliability?stopId=` | 시간대별 신뢰도 통계 |
| GET | `/api/places/search?q=` | 목적지 장소 검색 (카카오 로컬 프록시, REST 키 숨김) |
| POST | `/api/journeys/alternatives` | 출발지·목적지·시각 → 대안 경로 목록 + AI 요약 |
| POST | `/api/reports` | (MVP 이후) 버스 왔어요 / 안 왔어요 제보 |

## 7. 2주 일정 (A: 백엔드·데이터, B: 프론트·경로)
| 날 | A | B |
|---|---|---|
| 1일 | **API 키 신청(공공데이터·ODsay·카카오)**, 백엔드·DB 뼈대 | Vue 뼈대, 화면 설계 |
| 2~3일 | TAGO 정류장·도착 연동, **수집기 가동** | 정류장 검색·도착 정보 화면 |
| 4~5일 | 어긋남 탐지 | 카카오맵 표시 |
| 6~7일 | 신뢰도 판정 + 테스트 | 신뢰도 표시 UI |
| 8~9일 | 대안 경로 API + AI 요약 | 대안 경로 화면 |
| 10일 | 통합, 버그 수정, 발표 준비 | 〃 |

### 태스크 · 테스트 기준
- 태스크 하나 = 확인 명령어 한 번으로 성공 여부를 판단할 수 있는 결과 하나. Codex 30분~2시간, 사람 리뷰 15분 이내. 파일 5개 초과 시 쪼갠다.
- 층(DB 전부 → API 전부)이 아니라 기능을 DB~API~화면까지 얇게 관통하도록 자른다.
- 테스트 필수: 신뢰도 판정 로직, 외부 API 응답 파싱(저장한 실제 응답 JSON으로). 엔드포인트는 정상 응답만 확인. 단순 getter/화면 세부는 생략.

## 8. 결정 기록
| 날짜 | 결정 | 이유 |
|---|---|---|
| 2026-12-08 | 서비스 범위는 전국, 수집은 선택적 | 전국 상시 수집은 API 한도상 불가 |
| 2026-12-08 | 경로 계산은 길찾기 API, AI는 요약·추천만 | AI가 경로를 지어낼 위험 방지 |
| 2026-12-08 | 화면은 Vue만 사용, JSP 사용 안 함 | 화면 방식 이원화 방지, 2주 일정 |
| 2026-12-08 | 지도는 카카오맵 | 로컬(장소) 검색 API 연계, 키 발급 간편, 자료 많음. 대중교통 경로는 어느 지도든 ODsay 사용 |
| 2026-12-08 | AI 공급자는 추상화(`AiClient`), 키는 별도 발급 | 공급자 교체 가능 |
| 2026-12-08 | MVP를 4개 기능으로 축소 (2명·2주) | 제보·지역 어댑터·Redis·Flyway는 이후 |
| 2026-12-08 | 빌드 도구는 Maven | 팀 익숙도 우선 |
| 2026-12-08 | Spring Boot 4.0.10 사용 (3.x 아님) | Initializr가 3.x를 더 이상 제공하지 않고, MyBatis 스타터(4.0.1)는 4.0.x만 지원 |
| 2026-12-08 | 경로는 `JourneyProvider` 뒤에 ODsay, 실패·키 없음 시 단순 대안(다른 버스·도보)+택시 | ODsay 한도·승인 지연·정책 변경 대비. TMAP으로 교체 가능 |
| 2026-12-08 | MVP는 TAGO만, 지자체 BIS(광주 배차 계획 등)는 이후 어댑터로 | 지자체 API는 광역·도·일부 시 단위. 1차 추가 후보는 광주 BIS |
| 2026-12-08 | BIS 미운영 지역은 "실시간 정보 미제공"으로 표시 | 근거 없는 판정 방지 |
| 2026-12-08 | 정류장·노선 식별은 `cityCode + id` 조합 | TAGO는 도시코드 없이 정류장을 특정할 수 없음 |
