# 📈 stock-signal

> KRX 일별 시세를 수집해 **사용자 정의 패턴에 해당하는 종목을 찾아 텔레그램으로 알려주는** 주식 패턴 시그널 서비스

자동매매가 아니라 "조건에 맞는 종목을 찾아주는" 데 집중한 개인 프로젝트입니다.
매일 장 마감 후 전 종목 데이터를 배치로 적재하고, 등록된 패턴(예: 가격·거래량 5일 연속 하락)을 탐지해 알림을 보냅니다.
패턴은 계속 추가할 수 있는 구조로 설계했습니다.

<br>

## ✨ 주요 기능

| 기능 | 설명 | 상태 |
|---|---|---|
| 일별 시세 수집 | KRX Open API로 전 종목 일별매매정보를 매일 적재 | ✅ |
| 연속 하락 패턴 | 전일 대비 가격·거래량이 모두 감소하면 종목별 카운트 +1, 5일 도달 시 신호 발생 | ✅ |
| 텔레그램 알림 | 탐지된 신호를 Kafka를 거쳐 텔레그램으로 발송 | ✅ |
| 이동평균선 패턴 | 이동평균선 기반 신호 탐지 | 🚧 |
| 신호 이후 추이 추적 | 신호 발생 종목을 매수했다고 가정하고 이후 수익률 추적 | 🚧 |
| 배치 모니터링 | 배치 실행 이력·실패 현황 조회 | 🚧 |

<br>

## 🏗 아키텍처

```mermaid
flowchart LR
    KRX[KRX Open API] -->|일별 시세| BATCH[stock-signal-batch<br/>Spring Batch]
    BATCH -->|적재 / 패턴 카운트 갱신| DB[(PostgreSQL)]
    BATCH -->|신호 이벤트| KAFKA[[Kafka]]
    KAFKA --> CONSUMER[stock-signal-consumer]
    CONSUMER -->|알림| TG[Telegram]
    API[stock-signal-api<br/>Kotlin] --> DB
    API --> REDIS[(Redis)]
    FRONT[stock-signal-front] --> API
```

<br>

## 📦 모듈 구성

Gradle 멀티 모듈 구조입니다.

```
stock-signal
├── stock-signal-domain     # 엔티티, 리포지토리, Flyway 마이그레이션
├── stock-signal-batch      # KRX 수집 및 패턴 탐지 배치 (Spring Batch)
├── stock-signal-consumer   # Kafka 컨슈머, 텔레그램 발송
├── stock-signal-api        # 조회 API (Spring Boot + Kotlin)
└── stock-signal-front      # 웹 화면
```

<br>

## 🛠 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java 21, Kotlin |
| Framework | Spring Boot, Spring Batch, Spring Data JPA |
| Database | PostgreSQL, Flyway |
| Messaging / Cache | Kafka, Redis |
| Infra | Docker, Mac mini (홈 서버) |
| External | KRX Open API, Telegram Bot API |

<br>

## 🔍 패턴 탐지 방식

**가격·거래량 5일 연속 하락**

1. 배치가 당일 시세를 적재한 뒤 전일 데이터와 비교합니다.
2. 종가와 거래량이 **둘 다** 감소한 종목은 `패턴 카운터` 테이블의 카운트를 +1, 아니면 0으로 초기화합니다.
3. 카운트가 5에 도달한 종목은 `신호 이력` 테이블에 기록하고 Kafka로 이벤트를 발행합니다.
4. 컨슈머가 이벤트를 받아 텔레그램으로 알림을 보냅니다.

패턴별로 카운터와 이력을 분리해 두어, 새 패턴을 추가할 때 기존 로직을 건드리지 않도록 했습니다.

<br>

## 🚀 실행 방법

```bash
# 1. 인프라 실행 (PostgreSQL, Kafka, Redis)
docker compose up -d

# 2. 환경 변수 설정
export KRX_API_KEY=발급받은_키
export TELEGRAM_BOT_TOKEN=봇_토큰
export TELEGRAM_CHAT_ID=채팅_ID

# 3. 빌드 및 실행
./gradlew build
./gradlew :stock-signal-batch:bootRun
./gradlew :stock-signal-consumer:bootRun
./gradlew :stock-signal-api:bootRun
```

<br>

## 📝 회고 / 개발 기록

- 개발 과정에서 고민한 점과 트러블슈팅은 [Wiki](../../wiki) 또는 블로그에 정리 예정
