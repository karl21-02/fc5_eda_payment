# EDA Payment System

> Event-Driven Architecture 기반 결제 시스템 마이크로서비스

[![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-green?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Kafka](https://img.shields.io/badge/Kafka-7.5-black?style=flat-square&logo=apachekafka)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=flat-square&logo=docker)](https://www.docker.com/)

## Architecture

![Architecture](./docs/architecture.png)

## Services

| Service | Port | Description | Database |
|---------|------|-------------|----------|
| **Member** | 8081 | 회원 가입/수정/조회 | MySQL |
| **Payment** | 8082 | 결제 처리 및 결제 수단 관리 | MySQL |
| **Delivery** | 8083 | 배송 주소 관리 및 배송 처리 | MySQL |
| **Search** | 8084 | 상품 태그 기반 검색 | Redis |
| **Catalog** | 8085 | 상품 등록/조회/재고 관리 | MySQL + Cassandra |
| **Order** | 8086 | 주문 생성 및 처리 | MySQL |

## Tech Stack

### Backend
- **Java 17** + **Spring Boot 4.0**
- **Spring Cloud OpenFeign** - 서비스 간 통신
- **Spring Data JPA** - MySQL 연동
- **Spring Data Cassandra** - Cassandra 연동
- **Spring Data Redis** - Redis 연동
- **Spring Kafka** - 이벤트 메시징

### Infrastructure
- **Apache Kafka** (3 Brokers) - Event Streaming
- **Apache Cassandra** (3 Nodes) - 분산 NoSQL
- **MySQL** - 관계형 데이터
- **Redis** - 캐싱 & 검색
- **Docker Compose** - 컨테이너 오케스트레이션

### Messaging
- **Protocol Buffers** - 메시지 직렬화

## Quick Start

```bash
# 1. 전체 서비스 실행
docker-compose up -d

# 2. 서비스 상태 확인
docker-compose ps

# 3. 로그 확인
docker-compose logs -f [service-name]
```

## API Endpoints

### Member Service (:8081)
```
POST   /user/register     - 회원 가입
PUT    /user/modify        - 회원 정보 수정
GET    /user/{userId}      - 회원 조회
```

### Payment Service (:8082)
```
POST   /payment/method     - 결제 수단 등록
POST   /payment/process    - 결제 처리
```

### Order Service (:8086)
```
POST   /order/start-order  - 주문 시작
POST   /order/finish-order - 주문 완료
```

### Catalog Service (:8085)
```
POST   /catalog/register   - 상품 등록
GET    /catalog/{productId} - 상품 조회
```

## Event Flow

```
[Order Service]
       │
       ▼ (OrderCreated Event)
[Kafka] ─────────────────────────────┐
       │                             │
       ▼                             ▼
[Payment Service]            [Catalog Service]
       │                             │
       ▼ (PaymentCompleted)          ▼ (StockDecreased)
[Kafka] ◄────────────────────────────┘
       │
       ▼
[Delivery Service]
       │
       ▼ (DeliveryStarted)
[Order Service] ─── Order Completed!
```

## Project Structure

```
fc5_eda_payment/
├── member_service/       # 회원 서비스
├── payment_service/      # 결제 서비스
├── order_service/        # 주문 서비스
├── delivery_service/     # 배송 서비스
├── catalog_service/      # 카탈로그 서비스
├── search_service/       # 검색 서비스
├── docker-compose.yml    # 메인 Docker Compose
├── docker-compose-kafka.yml
└── docker-compose-cassandra.yml
```

## License

This project is for educational purposes.
