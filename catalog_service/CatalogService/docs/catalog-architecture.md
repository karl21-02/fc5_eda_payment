# 카탈로그 서비스 아키텍처

## 개요

카탈로그 서비스는 **폴리글랏 퍼시스턴스(Polyglot Persistence)** 패턴을 사용하여 MySQL과 Cassandra 두 개의 데이터베이스를 함께 활용합니다.

## 데이터베이스 역할

| DB | 엔티티 | 역할 |
|----|--------|------|
| MySQL | `SellerProduct` | ID 생성 + 판매자-상품 매핑 |
| Cassandra | `Product` | 상품 상세 정보 저장 |

## 왜 MySQL을 ID 생성기로 사용하는가?

Cassandra는 **auto-increment ID를 지원하지 않습니다.**

```java
// Cassandra - Product
@PrimaryKey
public Long id;  // 자동 생성 안됨, 직접 넣어줘야 함
```

```java
// MySQL - SellerProduct
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
public Long id;  // 자동 생성됨 (1, 2, 3, 4...)
```

MySQL의 auto-increment를 활용하여 유일한 ID를 생성하고, 이 ID를 Cassandra의 Product에도 동일하게 사용합니다.

## 상품 등록 플로우

```
┌──────────────────────────────────────────────────────────┐
│                    상품 등록 플로우                        │
└──────────────────────────────────────────────────────────┘

[1] 먼저 MySQL에 저장
    ┌─────────────────────────┐
    │  INSERT SellerProduct   │
    │  sellerId = 100         │
    │  ───────────────────    │
    │  id = 1 (자동생성!)      │ ◀── MySQL이 ID 생성
    └─────────────────────────┘
                │
                │ id = 1 꺼내옴
                ▼
[2] 그 ID를 Cassandra에 저장
    ┌─────────────────────────┐
    │  INSERT Product         │
    │  id = 1  ◀── 여기에 사용 │
    │  sellerId = 100         │
    │  name = "신발"           │
    │  price = 50000          │
    └─────────────────────────┘
```

## 판매자별 상품 조회 플로우

```
[판매자 100번의 상품 목록 조회]

[1] MySQL에서 productId 목록 조회 (관계 조회에 유리)
    SELECT id FROM SellerProduct WHERE sellerId = 100
    → 결과: [1, 5, 12, 33]

[2] Cassandra에서 상품 상세 조회 (대용량 읽기에 유리)
    SELECT * FROM Product WHERE id IN (1, 5, 12, 33)
    → 결과: 상품 상세 정보들
```

## 데이터 모델

### SellerProduct (MySQL)

```java
@Entity
public class SellerProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;       // productId로 사용

    public Long sellerId; // 판매자 ID
}
```

### Product (Cassandra)

```java
@Table
public class Product {
    @PrimaryKey
    public Long id;           // SellerProduct.id와 동일

    public Long sellerId;
    public String name;
    public String description;
    public Long price;
    public Long stockCount;
    public List<String> tags;
}
```

## 이 구조의 장점

1. **ID 유일성 보장**: MySQL의 auto-increment는 트랜잭션 안전하게 유일 ID 생성
2. **두 DB 간 동기화**: 같은 ID로 양쪽 데이터를 연결
3. **각 DB의 강점 활용**:
   - MySQL: 관계형 쿼리 (판매자별 상품 목록)
   - Cassandra: 대용량 읽기 (상품 상세 정보)