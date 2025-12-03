![header](https://capsule-render.vercel.app/api?type=wave&color=auto&height=300&section=header&text=RabbitMQ%20sample&fontSize=90)

# RabbitMQ Sample (Spring Boot)

## 1. 프로젝트 개요

이 프로젝트는 Spring Boot 기반의 간단한 RabbitMQ 프로듀서/컨슈머 샘플입니다. REST API를 통해 메시지를 전송하고, 내부의 Producer가 RabbitMQ로 JSON 메시지를 직렬화해 전송합니다. Consumer는 등록된 큐로부터 메시지를 수신하여 로깅합니다. 샘플 용도로 구성되어 있으며, 로컬 개발 환경에서 Docker로 RabbitMQ를 띄워 테스트할 수 있도록 구성되어 있습니다.

주요 목표:
- Spring Boot + Spring AMQP를 사용한 메시지 전송/수신 패턴 예제
- JSON 직렬화(Java Time 포함) 처리
- 단위/통합 테스트 예시 포함

---

## 2. 기술 스택

- Java 21
- Spring Boot 4.0.0
  - spring-boot-starter-amqp
  - spring-boot-starter-webmvc
- RabbitMQ (Docker image)
- Gradle (build tool)
- Jackson (ObjectMapper, JavaTimeModule)
- JUnit 5, Mockito (테스트)

---

## 3. 프로젝트 구조 (요약)

주요 패키지 및 역할:
- `zindol.insane.rabbitmq` : 애플리케이션 루트
- `config` : Jackson 설정 등 공통 Config (예: `JacksonConfig`)
- `controller` : REST 컨트롤러 (`RabbitMQController`)
- `producer` : 메시지 생성 및 RabbitTemplate을 통한 전송 (`ExchangeProducer`)
- `consumer` : RabbitListener 기반 메시지 수신 (`Queue1Consumer`, `Queue2Consumer`)
- `dto` : 전송용 메시지 DTO (`SampleMessage`)
- `service` : 비즈니스 로직(Producer 호출) (`RabbitMQService`)

프로젝트 최상위 파일:
- `build.gradle` : Gradle 빌드 설정
- `src/main/resources/application.yml` : 애플리케이션 설정
- `rabbitmq-docker/docker-compose.yml` : RabbitMQ 도커 설정
- `rabbitmq-docker/rabbitmq.conf` : RabbitMQ 설정

---

## 4. 환경 설정 방법 (Docker, RabbitMQ 포함)

1) Docker Compose로 RabbitMQ 실행 (프로젝트 루트에서):

```bash
cd rabbitmq-docker
docker compose up -d
```

- 서비스 이름: `rabbitmq`
- 이미지: `rabbitmq:4.1.6-management-alpine` (프로젝트에 명시된 이미지)
- 포트 매핑:
  - AMQP: `5672:5672`
  - Management UI: `15672:15672`
- 기본 계정(환경변수):
  - 사용자: `admin`
  - 비밀번호: `admin123`

관리 UI 확인: http://localhost:15672 (admin / admin123)

볼륨(데이터) 삭제 시 주의: `docker compose down -v` 는 RabbitMQ의 모든 데이터(큐, 메시지, 사용자 등)를 삭제합니다.

RabbitMQ 설정 파일은 `rabbitmq-docker/rabbitmq.conf`에 있으며, 기본적인 로그/메모리/디스크 설정이 포함되어 있습니다.

문제가 발생했을 때 빠른 점검:
```bash
# 컨테이너 로그 확인
docker logs rabbitmq --tail 200

# 컨테이너 셸 접속
docker exec -it rabbitmq /bin/sh
```

---

## 5. 빌드 및 실행 방법

프로젝트 루트에서 Gradle을 사용합니다.

빌드:
```bash
./gradlew clean build
```

실행 (로컬):
```bash
./gradlew bootRun
```

실행 후 API는 기본적으로 `http://localhost:8080` 에서 동작합니다.

---

## 6. API 엔드포인트 설명

컨트롤러: `zindol.insane.rabbitmq.controller.RabbitMQController`

1. POST /api/rabbitmq/send
- 설명: 단일 텍스트 메시지를 받아 프로듀서로 전송합니다.
- 요청 바디: raw text (예: `"Hello RabbitMQ"`)
- 응답: 200 OK, 본문: `메시지 전송 완료: {요청 text}`

예: curl
```bash
curl -X POST -H "Content-Type: text/plain" --data "hello" http://localhost:8080/api/rabbitmq/send
```

2. POST /api/rabbitmq/send/batch?count={n}
- 설명: `count`만큼 반복해 메시지를 전송합니다.
- 쿼리 파라미터: `count` (정수)
- 응답: 200 OK, 본문: `{count}개의 메시지 전송 완료`

예: curl
```bash
curl -X POST "http://localhost:8080/api/rabbitmq/send/batch?count=5"
```

3. GET /api/rabbitmq/health
- 설명: 간단한 헬스체크
- 응답: 200 OK, 본문: `RabbitMQ Producer/Consumer 서비스 실행 중`

```bash
curl http://localhost:8080/api/rabbitmq/health
```

---

## 7. RabbitMQ 설정 및 테스트 방법

애플리케이션 설정: `src/main/resources/application.yml`

주요 설정 값 예시(해당 파일 참조):
- `rabbitmq.exchange.name` : `test.exchange`
- `rabbitmq.queue.names` : `test.queue1`, `test.queue2`
- `rabbitmq.routing.key` : `test.routing.key`

Producer 동작:
- `ExchangeProducer`는 `ObjectMapper`로 `SampleMessage`를 JSON 직렬화하여 `RabbitTemplate.send(exchange, "", message)`로 전송합니다. (fanout 교환으로 routingKey는 빈 문자열을 사용)
- `SampleMessage`는 `id`, `message`, `timestamp`(LocalDateTime), `priority` 필드를 가집니다.

Consumer 동작:
- `Queue1Consumer`, `Queue2Consumer`는 `@RabbitListener(queues = "${rabbitmq.queue.names[0]}")` 등으로 큐를 수신합니다.

로컬에서 메시지 전송 확인 방법:
1) 애플리케이션 실행
2) REST API를 통해 메시지 전송 (`/api/rabbitmq/send`)
3) RabbitMQ 관리 UI 또는 `rabbitmqctl`로 큐에 메시지가 들어왔는지 확인

예: 관리 UI에서 Exchanges / Queues 확인

권한/인증 문제 해결(참고):
- 기존 데이터 볼륨이 남아있으면 `RABBITMQ_DEFAULT_USER`/`RABBITMQ_DEFAULT_PASS` 변경이 적용되지 않을 수 있습니다. 이 경우 볼륨 삭제 후 재시작 필요.

---

## 8. 테스트 방법

단위/통합 테스트는 Gradle로 실행합니다.

```bash
./gradlew test
```

프로젝트에 포함된 주요 테스트 파일(예):
- `src/test/java/zindol/insane/rabbitmq/service/RabbitMQServiceTest.java` (Service 단위 테스트)
- `src/test/java/zindol/insane/rabbitmq/controller/RabbitMQControllerTest.java` (Controller 단위 테스트, standalone MockMvc 사용)
- `src/test/java/zindol/insane/rabbitmq/producer/ExchangeProducerTest.java` (Producer 단위 테스트)
- `src/test/java/zindol/insane/rabbitmq/integration/RabbitMQControllerIntegrationTest.java` (통합 테스트 - RabbitTemplate/ConnectionFactory는 테스트에서 모킹)

테스트 안내:
- 통합 테스트는 실제 RabbitMQ에 연결을 시도하지 않도록 `RabbitTemplate` 및 `ConnectionFactory`를 모킹했으며, 리스너의 자동 시작은 테스트 환경에서 비활성화돼 있습니다.

---

## 9. 주요 기능 설명

- REST -> RabbitMQ 메시지 브리지
  - API로 수신한 텍스트를 `SampleMessage`로 변환 후 JSON으로 직렬화하여 RabbitMQ에 전송
- JSON 직렬화(타입 지원)
  - `JacksonConfig`에서 `JavaTimeModule` 등록 및 `WRITE_DATES_AS_TIMESTAMPS` 비활성화로 `LocalDateTime` 직렬화 지원
- 소비자(Consumer)
  - `@RabbitListener`를 사용해 큐 메시지를 수신하고 로깅
- 테스트 지원
  - 단위 테스트와 통합 테스트 예시 포함. 통합 테스트는 RabbitMQ 의존성을 모킹해 로컬 Rabbit 미설정 환경에서도 실행 가능

---

## 10. 디렉토리 구조 (상위 항목)

```
├── build.gradle
├── rabbitmq-docker/
│   ├── docker-compose.yml
│   └── rabbitmq.conf
├── src/
│   ├── main/
│   │   ├── java/zindol/insane/rabbitmq/
│   │   │   ├── RabbitmqSampleApplication.java
│   │   │   ├── config/JacksonConfig.java
│   │   │   ├── controller/RabbitMQController.java
│   │   │   ├── producer/ExchangeProducer.java
│   │   │   ├── consumer/Queue1Consumer.java
│   │   │   ├── consumer/Queue2Consumer.java
│   │   │   ├── service/RabbitMQService.java
│   │   │   └── dto/SampleMessage.java
│   │   └── resources/application.yml
│   └── test/
│       └── java/zindol/insane/rabbitmq/ (단위 및 통합 테스트)
└── README.md
```
