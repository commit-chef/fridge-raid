# 백엔드 코딩 규칙

백엔드 코드를 쓸 때 지키는 규칙이다. DB 접근은 JPA로 한다.

처음이라면 **꼭 지킬 5가지**만 먼저 읽는다. 이 다섯 가지는 지키지 않으면 버그가 나거나 둘의 코드가 충돌하는 것들이다.
나머지 규칙은 코드 리뷰를 하면서 맞춰 간다.

## 목차

- [꼭 지킬 5가지](#꼭-지킬-5가지)
  1. [Entity에 Setter를 쓰지 않는다](#1-entity에-setter를-쓰지-않는다)
  2. [DTO는 record로 만들고, Entity를 그대로 반환하지 않는다](#2-dto는-record로-만들고-entity를-그대로-반환하지-않는다)
  3. [다른 도메인의 데이터는 그 도메인의 Service로 가져온다](#3-다른-도메인의-데이터는-그-도메인의-service로-가져온다)
  4. [예외는 BusinessException과 도메인 에러 코드로 던진다](#4-예외는-businessexception과-도메인-에러-코드로-던진다)
  5. [Flyway 파일 번호가 겹치지 않게 한다](#5-flyway-파일-번호가-겹치지-않게-한다)
- [그 밖의 규칙](#그-밖의-규칙)
  - [패키지와 계층](#패키지와-계층)
  - [이름](#이름)
  - [Lombok과 의존성 주입](#lombok과-의존성-주입)
  - [Entity와 조회](#entity와-조회)
  - [트랜잭션](#트랜잭션)
  - [API](#api)
  - [값의 종류](#값의-종류)
  - [로그](#로그)
  - [테스트](#테스트)
  - [주석](#주석)

---

## 꼭 지킬 5가지

### 1. Entity에 Setter를 쓰지 않는다

**규칙**

Entity에 `@Setter`를 붙이지 않는다. 값을 바꿀 때는 무슨 일인지 이름으로 드러나는 메서드를 만든다.

**이유**

- **JPA에서는 Setter 한 줄이 곧 DB 수정이다.** JPA는 트랜잭션 안에서 조회한 Entity의 값이 바뀌면, `save()`를 부르지 않아도 트랜잭션이 끝날 때 자동으로 UPDATE를 실행한다(변경 감지). 화면에 보여 주려고 잠깐 값을 바꿨는데 DB까지 바뀌는 사고가 생긴다.
- **같이 바꿔야 하는 값을 빠뜨리지 않는다.** 예를 들어 유통기한을 직접 입력하면 `isExpiryEstimated`도 false로 바꿔야 한다. Setter면 쓰는 사람이 두 줄을 다 기억해야 하고, 메서드면 한 곳에서 처리된다.
- **어디서 바꿨는지 찾기 쉽다.** `setConsumedAt`은 생성, 테스트, 다른 도메인까지 다 섞여 나오지만 `consume()`은 "다 썼어요" 처리한 곳만 나온다.

```java
// 하지 않는다
ingredient.setConsumedAt(LocalDateTime.now());
ingredient.setExpiresAt(date);
ingredient.setIsExpiryEstimated(false);   // 이 줄을 빼먹으면 화면에 계속 "추정"이 뜬다

// 한다
ingredient.consume();
ingredient.changeExpiresAt(date);
```

```java
@Entity
@Table(name = "user_ingredients")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserIngredient extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private LocalDate expiresAt;

	private boolean isExpiryEstimated;

	private LocalDateTime consumedAt;

	// 다 쓴 재료로 처리한다
	public void consume() {
		this.consumedAt = LocalDateTime.now();
	}

	// 유통기한을 직접 입력하면 추정값이 아니게 된다
	public void changeExpiresAt(LocalDate expiresAt) {
		this.expiresAt = expiresAt;
		this.isExpiryEstimated = false;
	}
}
```

- 필드마다 메서드를 만들 필요는 없다. 여러 값을 한 번에 바꾸는 화면(재료 수정)은 `update(quantity, unit, storage, expiresAt)` 하나로 충분하다
- 값 검증(수량은 0보다 커야 함 등)도 이 메서드 안에서 한다

---

### 2. DTO는 record로 만들고, Entity를 그대로 반환하지 않는다

**규칙**

요청과 응답은 `record`로 만든 DTO를 쓴다. Controller에서 Entity를 그대로 반환하지 않는다.

**이유**

- Entity를 그대로 반환하면 DB 컬럼을 바꿀 때 API 응답도 같이 바뀌어서 프론트가 깨진다
- 연관관계가 있으면 JSON으로 바꾸다가 무한 반복이 생기거나, 필요 없는 조회가 실행된다
- 응답에 보여 주면 안 되는 값(내부 id, 다른 사용자 정보)이 실수로 나갈 수 있다
- `record`는 생성자, getter, equals를 자동으로 만들고 값을 바꿀 수 없어서 DTO에 맞다

```java
// 하지 않는다
@GetMapping("/api/fridge/ingredients")
public List<UserIngredient> getIngredients() { ... }

// 한다
@GetMapping("/api/fridge/ingredients")
public List<FridgeIngredientResponse> getIngredients() { ... }
```

```java
// 응답 DTO: Entity를 받아서 바꾸는 정적 메서드 from()을 둔다
public record FridgeIngredientResponse(
	Long id,
	String name,
	LocalDate expiresAt,
	boolean isExpiryEstimated
) {
	public static FridgeIngredientResponse from(UserIngredient ingredient) {
		return new FridgeIngredientResponse(
			ingredient.getId(),
			ingredient.getName(),
			ingredient.getExpiresAt(),
			ingredient.isExpiryEstimated()
		);
	}
}

// 요청 DTO: 검증 어노테이션을 필드에 붙이고, Controller에서 @Valid로 검사한다
public record AddIngredientRequest(
	@NotBlank @Size(max = 20) String name,
	@Positive BigDecimal quantity,
	LocalDate expiresAt
) {
}
```

```java
@PostMapping("/api/fridge/ingredients")
public ResponseEntity<FridgeIngredientResponse> add(@Valid @RequestBody AddIngredientRequest request) {
	...
}
```

- 이름은 요청 `~Request`, 응답 `~Response`로 끝낸다
- 검증에 실패하면 `GlobalExceptionHandler`가 `VALIDATION_ERROR`로 바꿔서 응답한다

---

### 3. 다른 도메인의 데이터는 그 도메인의 Service로 가져온다

**규칙**

다른 사람이 맡은 도메인의 데이터가 필요하면 그 도메인의 Service 메서드를 부른다. 다른 도메인의 Repository를 직접 쓰지 않는다.

**이유**

- 데이터를 꺼낼 때의 규칙(다 쓴 재료 제외, 지난 재료 구분, 내 데이터만)은 그 도메인의 Service가 안다. Repository를 직접 쓰면 그 규칙을 모른 채 잘못된 데이터를 가져간다
- 테이블 구조가 바뀌어도 그 도메인의 Service만 고치면 된다. 다른 사람 코드까지 찾아다니며 고치지 않아도 된다
- 누가 어떤 데이터를 쓰는지 Service 메서드로 드러나서, 담당자가 영향 범위를 알 수 있다

```java
// RecipeService(혜린)에서 내 냉장고 재료가 필요할 때

// 하지 않는다
@Service
@RequiredArgsConstructor
public class RecipeService {
	private final UserIngredientRepository userIngredientRepository;   // 다른 도메인의 Repository

	public RecommendResponse recommend(UUID userId) {
		List<UserIngredient> ingredients = userIngredientRepository.findAllByUserId(userId);
		// 다 쓴 재료까지 섞여 나온다
		...
	}
}

// 한다
@Service
@RequiredArgsConstructor
public class RecipeService {
	private final FridgeService fridgeService;   // 그 도메인의 Service

	public RecommendResponse recommend(UUID userId) {
		List<FridgeIngredientResponse> ingredients = fridgeService.getActiveIngredients(userId);
		...
	}
}
```

- 필요한 메서드가 없으면 담당자에게 요청하거나, 같이 이야기하고 그 Service에 추가한다
- 서로의 Service를 부르다가 순환 참조(A → B → A)가 생기면 같이 구조를 다시 정한다

---

### 4. 예외는 BusinessException과 도메인 에러 코드로 던진다

**규칙**

예상한 실패(데이터 없음, 권한 없음, 입력 오류 등)는 `BusinessException`에 에러 코드를 담아 던진다. 에러 코드는 도메인마다 enum으로 만든다.

**이유**

- 각자 `RuntimeException`, `IllegalArgumentException`을 던지면 응답 모양과 HTTP 상태 코드가 제각각이 된다
- 하나로 통일하면 `GlobalExceptionHandler`가 모두 같은 JSON 형식으로 바꿔 준다. 프론트는 에러를 한 가지 방식으로만 처리하면 된다
- 에러 코드가 enum에 모여 있어서 어떤 에러가 있는지 한눈에 보인다

```java
// 하지 않는다
throw new IllegalArgumentException("재료가 없습니다");
throw new RuntimeException("not found");

// 한다
throw new BusinessException(FridgeErrorCode.FRIDGE_INGREDIENT_NOT_FOUND);
```

```java
// 조회했는데 없을 때
public UserIngredient getIngredient(UUID userId, Long id) {
	return userIngredientRepository.findByIdAndUserId(id, userId)
		.orElseThrow(() -> new BusinessException(FridgeErrorCode.FRIDGE_INGREDIENT_NOT_FOUND));
}
```

```java
// domain/fridge/error/FridgeErrorCode.java
@Getter
@RequiredArgsConstructor
public enum FridgeErrorCode implements ErrorCode {

	FRIDGE_INGREDIENT_NOT_FOUND(HttpStatus.NOT_FOUND, "냉장고에 없는 재료예요."),
	PHOTO_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "사진은 최대 3장까지 올릴 수 있어요.");

	private final HttpStatus status;
	private final String message;

	@Override
	public String getCode() {
		return name();
	}
}
```

클라이언트가 받는 응답:

```json
{
  "error": {
    "code": "FRIDGE_INGREDIENT_NOT_FOUND",
    "message": "냉장고에 없는 재료예요.",
    "details": null,
    "traceId": "a1b2c3d4"
  }
}
```

- 에러 코드 이름은 `{도메인}_{상황}` (예: `SHOPPING_ITEM_NOT_FOUND`, `CHAT_ACTION_EXPIRED`)
- 메시지는 사용자에게 그대로 보여 줄 수 있는 문장으로 쓴다
- 여러 도메인이 같이 쓰는 코드(`VALIDATION_ERROR`, `UNAUTHORIZED`, `NOT_FOUND` 등)는 `CommonErrorCode`에 있다
- try-catch로 예외를 잡아서 아무것도 안 하고 넘기지 않는다. 처리할 수 없으면 그대로 던진다
- 예상하지 못한 예외(NullPointerException 등)는 `GlobalExceptionHandler`가 `INTERNAL_ERROR`(500)로 바꾸고 로그를 남긴다
- 자세한 형식은 노션 "API·에러 공통 규칙(M0)"을 본다

---

### 5. Flyway 파일 번호가 겹치지 않게 한다

**Flyway란**

DB 테이블 구조를 SQL 파일로 버전 관리하는 도구다. `src/main/resources/db/migration/`에 번호를 붙인 SQL 파일을 넣어 두면, 앱을 실행할 때 **아직 실행하지 않은 파일만** 번호 순서대로 DB에 실행한다. 어디까지 실행했는지는 DB의 `flyway_schema_history` 테이블에 기록된다.

덕분에 상대가 테이블을 추가해도 `git pull` 후 앱만 실행하면 내 DB가 자동으로 똑같아진다. 로컬, 운영 서버 DB도 항상 같은 구조로 맞춰진다.

```
db/migration/
├── V1__init.sql
├── V2__create_users.sql
├── V3__create_user_ingredients.sql
└── V4__add_custom_name_to_user_ingredients.sql
```

**규칙**

- 파일 이름은 `V{번호}__{설명}.sql`. 밑줄이 **두 개**다. 설명은 영어 소문자와 밑줄로 쓴다
- **PR을 올리기 전에 main의 마지막 번호를 확인하고 그다음 번호를 쓴다**
- 이미 main에 머지된 파일은 고치지 않는다. 바꿀 게 있으면 새 번호 파일을 만든다

**이유**

- 둘이 각자 브랜치에서 같은 번호를 쓰면 머지 후 앱 실행이 실패한다
- 이미 실행된 파일을 고치면 Flyway가 "실행했던 파일이 바뀌었다"며 앱 실행을 멈춘다

```
// 충돌 예시
V2__create_users.sql              ← 혜린 브랜치
V2__create_user_ingredients.sql   ← 승주 브랜치
→ 둘 다 머지되면 V2가 두 개라 실행 실패
```

```sql
-- 이미 머지된 V3을 고치지 않고, 새 파일을 만든다
-- V4__add_custom_name_to_user_ingredients.sql
ALTER TABLE user_ingredients ADD COLUMN custom_name VARCHAR(50);
```

- 번호가 겹쳤다면 늦게 머지하는 쪽이 자기 파일 번호를 올린다
- 로컬에서 테스트하다 꼬였으면 로컬 DB를 지우고 다시 실행하면 처음부터 다시 만든다 (H2는 실행할 때마다 새로 만든다)

---

## 그 밖의 규칙

### 패키지와 계층

기능(도메인)별로 패키지를 나누고, 그 안을 계층으로 나눈다.

```
com.fridgeraid.backend
├── global          공통: 에러 처리, 보안, 설정, traceId
├── infra           외부 연동: Gemini, Redis, FCM
├── batch           배치 작업
└── domain
    └── fridge
        ├── controller   요청 받기, 검증, 응답
        ├── service      비즈니스 로직, 트랜잭션
        ├── repository   DB 조회·저장
        ├── entity       테이블과 연결된 클래스
        ├── dto          ~Request, ~Response
        └── error        FridgeErrorCode
```

| 계층 | 하는 일 | 하지 않는 일 |
| --- | --- | --- |
| Controller | 요청 받기, `@Valid` 검증, Service 호출, 응답 반환 | 비즈니스 로직, Repository 직접 호출 |
| Service | 비즈니스 로직, 트랜잭션, Entity ↔ DTO 변환 | HTTP 관련 처리(`HttpServletRequest` 등) |
| Repository | DB 조회·저장 | 비즈니스 로직 |

### 이름

| 대상 | 규칙 | 예시 |
| --- | --- | --- |
| 클래스 | PascalCase + 역할 | `FridgeService`, `UserIngredientRepository` |
| 요청 DTO | `~Request` | `AddIngredientRequest` |
| 응답 DTO | `~Response` | `FridgeIngredientResponse` |
| 메서드 | camelCase, 동사로 시작 | `getIngredients`, `addIngredients` |
| 없으면 예외인 조회 | `get~` | `getIngredient(id)` |
| 없을 수 있는 조회 | `find~` (Optional 반환) | `findByName(name)` |
| 상수 | UPPER_SNAKE_CASE | `MAX_PHOTO_COUNT` |
| 테이블·컬럼 | snake_case, 테이블은 복수형 | `user_ingredients`, `expires_at` |
| boolean | `is~`, `has~` | `isExpiryEstimated` |

### Lombok과 의존성 주입

| 구분 | 어노테이션 |
| --- | --- |
| 쓴다 | `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = AccessLevel.PROTECTED)`, `@Builder`, `@Slf4j` |
| 쓰지 않는다 | `@Setter`, `@Data`, `@ToString`(연관관계가 있는 Entity) |

- `@Data`는 Setter와 equals/hashCode를 모두 만들어서 Entity에서 문제를 일으킨다
- 의존성은 생성자 주입(`@RequiredArgsConstructor` + `private final`)으로 한다. `@Autowired` 필드 주입은 쓰지 않는다. 생성자 주입이면 필요한 의존성이 빠졌을 때 앱이 뜰 때 바로 알 수 있고, 테스트에서 가짜 객체를 넣기 쉽다

```java
@Service
@RequiredArgsConstructor
public class FridgeService {

	private final UserIngredientRepository userIngredientRepository;
	private final IngredientRepository ingredientRepository;
}
```

### Entity와 조회

**Entity**

- 모든 Entity는 `BaseTimeEntity`를 상속한다. `created_at`, `updated_at`이 자동으로 들어간다
- 기본 생성자는 `@NoArgsConstructor(access = AccessLevel.PROTECTED)`. JPA가 쓰는 생성자라 밖에서 빈 객체를 만들지 못하게 막는다
- 생성은 `@Builder`나 정적 메서드(`UserIngredient.create(...)`)로 한다
- 연관관계는 `fetch = FetchType.LAZY`로 한다. 필요할 때만 조회해서 쓸데없는 쿼리를 줄인다

```java
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

	@CreatedDate
	@Column(updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	private LocalDateTime updatedAt;
}
```

**테이블은 Flyway로만 만든다**

- 테이블 생성과 변경은 Flyway SQL 파일로만 한다
- JPA 설정은 `ddl-auto: validate`다. JPA가 테이블을 만들지 않고, Entity와 테이블 구조가 맞는지 검사만 한다. 다르면 앱이 뜰 때 바로 에러가 나서 알 수 있다
- Entity에 필드를 추가했으면 같은 PR에 Flyway 파일(`ALTER TABLE ...`)도 같이 넣는다

**조회**

- 간단한 조회는 메서드 이름으로 만든다 (`findAllByUserIdAndConsumedAtIsNull`)
- 메서드 이름이 너무 길어지거나 조인, 정렬, 커서 페이지가 필요하면 `@Query`로 JPQL이나 native SQL을 직접 쓴다

```java
public interface UserIngredientRepository extends JpaRepository<UserIngredient, Long> {

	// 간단한 조회: 메서드 이름 쿼리
	Optional<UserIngredient> findByIdAndUserId(Long id, UUID userId);

	// 복잡한 조회: @Query
	@Query("""
		SELECT ui FROM UserIngredient ui
		WHERE ui.userId = :userId
		  AND ui.consumedAt IS NULL
		ORDER BY ui.expiresAt
		""")
	List<UserIngredient> findActiveByUserId(@Param("userId") UUID userId);
}
```

- 사용자 데이터를 조회·수정할 때는 반드시 `userId` 조건을 넣는다. 다른 사람의 데이터를 건드리지 않게 하기 위해서다

### 트랜잭션

- Service 클래스에 `@Transactional(readOnly = true)`를 붙이고, 데이터를 바꾸는 메서드에만 `@Transactional`을 다시 붙인다
- Controller와 Repository에는 붙이지 않는다

**이유**

- `readOnly = true`면 JPA가 변경 감지를 하지 않아서 조회가 가볍고, 실수로 값을 바꿔도 DB에 저장되지 않는다
- 여러 쿼리를 묶은 메서드는 한 번에 성공하거나 한 번에 실패한다. 예를 들어 "장보기에서 냉장고로 옮기기"는 냉장고 추가와 장보기 삭제가 같이 성공해야 한다

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FridgeService {

	public List<FridgeIngredientResponse> getActiveIngredients(UUID userId) {
		...   // 조회: 클래스의 readOnly가 적용된다
	}

	@Transactional
	public void consumeIngredients(UUID userId, List<Long> ids) {
		...   // 변경: 메서드의 @Transactional이 우선한다
	}
}
```

### API

| 항목 | 규칙 | 예시 |
| --- | --- | --- |
| 경로 | `/api` + 복수형 kebab-case | `/api/shopping-items`, `/api/fridge/ingredients` |
| JSON 필드 | camelCase | `expiresAt`, `isExpiryEstimated` |
| 날짜 | ISO 8601, Asia/Seoul | `2026-12-01T09:00:00+09:00`, 날짜만이면 `2026-12-01` |
| 목록 | 커서 페이지 | `?cursor=&size=20` → `{ items, nextCursor }` |
| 상태 코드 | 조회 200, 생성 201, 본문 없는 성공 204 | |

- Controller 메서드에 `@Operation(summary = "...")`를 붙여 Swagger에 설명을 남긴다. 프론트는 Swagger를 보고 API를 쓴다

```java
@Operation(summary = "내 냉장고 재료 목록")
@GetMapping("/api/fridge/ingredients")
public List<FridgeIngredientResponse> getIngredients(...) { ... }
```

### 값의 종류

| 값 | 어디에 | 이유 |
| --- | --- | --- |
| 로직이 갈리는 값 (보관 위치, 상태, 알림 종류) | Java enum | 코드에서 분기하는 값이라 오타를 컴파일 때 잡아야 한다 |
| 화면에 목록으로 보여 줄 값 (재료 카테고리, 단위, 레시피 필터) | 공통 코드 테이블 | 배포 없이 추가하거나 순서를 바꿀 수 있다 |

- enum을 DB에 저장할 때는 `@Enumerated(EnumType.STRING)`으로 이름을 저장한다. 순서 번호(ORDINAL)로 저장하면 enum 순서를 바꿀 때 데이터가 틀어진다

### 로그

- `@Slf4j` + `log.info / warn / error`를 쓴다. `System.out.println`은 쓰지 않는다
- 키, 토큰, 비밀번호, 개인정보(이메일, 전화번호)는 로그에 남기지 않는다
- 예외는 `log.error("메시지", e)`처럼 예외 객체를 같이 넘긴다. 그래야 어디서 났는지(스택 트레이스)가 남는다
- 로그에는 traceId가 자동으로 붙는다. 사용자가 에러를 알려 주면 응답의 traceId로 로그를 찾는다

| 레벨 | 언제 |
| --- | --- |
| `error` | 처리하지 못한 예외, 외부 API 실패 |
| `warn` | 처리는 했지만 확인이 필요한 상황 (AI 응답 지연, 재시도) |
| `info` | 배치 시작·종료, 중요한 상태 변화 |
| `debug` | 개발 중 확인용. 운영에서는 꺼진다 |

### 테스트

- 클래스 이름은 `{대상}Test` (예: `FridgeServiceTest`)
- 메서드 이름은 한글 허용, 무엇을 검증하는지 문장으로 쓴다
- `// given`(준비), `// when`(실행), `// then`(검증)으로 나눈다
- 커밋 전에 `backend/`에서 `./gradlew test`가 통과해야 한다

```java
@Test
void 유통기한을_입력하지_않으면_평균_보관일로_추정한다() {
	// given
	Ingredient milk = 우유(평균_보관일 = 7);

	// when
	UserIngredient result = fridgeService.add(userId, milk, null);

	// then
	assertThat(result.getExpiresAt()).isEqualTo(LocalDate.now().plusDays(7));
	assertThat(result.isExpiryEstimated()).isTrue();
}
```

### 주석

**클래스 헤더**

모든 클래스 위에 아래 헤더를 단다. 파일을 열자마자 무엇을 하는 클래스이고 누가 만들었는지 알 수 있게 하기 위해서다.

```java
/**
 * 파일명 : SecurityConfig.java
 * 설명   : 보안 설정. health, Swagger만 열고 나머지는 로그인 필요
 * 작성자 : 승주
 * 작성일 : 2026-12-01
 */
@Configuration
public class SecurityConfig {
```

- 설명은 "무엇을 하는 클래스인지"를 한 문장으로 쓴다. 필요하면 알아야 할 점을 덧붙인다
- **수정 이력은 적지 않는다.** 손으로 적으면 금방 빠뜨려서 틀린 정보가 되고, 같은 파일을 둘이 고치면 이 부분에서 충돌이 난다. 수정 이력은 git에 정확히 남는다 (IntelliJ: 줄 번호 우클릭 → Annotate with Git Blame)

**IntelliJ 자동 설정**

아래 틀을 넣어 두면 새 클래스를 만들 때 헤더가 자동으로 들어간다. 파일명과 날짜는 자동으로 채워지고, 설명만 쓰면 된다.

Settings → Editor → File and Code Templates → Includes 탭 → File Header

```
/**
 * 파일명 : ${NAME}.java
 * 설명   : 
 * 작성자 : 이름
 * 작성일 : ${YEAR}-${MONTH}-${DAY}
 */
```

- 새로 만들기 → Java 클래스로 만들 때만 자동으로 들어간다. 이미 있는 파일이나 복사해서 붙인 코드에는 직접 넣는다

**그 밖의 주석**

- 메서드 주석은 이름만으로 알기 어려운 public 메서드에만 단다
- 코드만 봐도 알 수 있는 내용은 쓰지 않는다. "왜 이렇게 했는지"가 필요한 곳에만 쓴다
- 나중에 할 일은 `// TODO: 내용 (이름)`

```java
// 하지 않는다: 코드를 그대로 다시 읽은 주석
// 재료를 저장한다
userIngredientRepository.save(ingredient);

// 한다: 왜 이렇게 했는지
// 같은 재료라도 유통기한이 다를 수 있어서 중복을 막지 않는다
userIngredientRepository.save(ingredient);
```
