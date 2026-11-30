# 백엔드 코딩 규칙

백엔드 코드를 쓸 때 지키는 규칙이다. 처음이라면 **꼭 지킬 5가지**만 먼저 읽는다.
나머지는 코드 리뷰를 하면서 맞춰 간다.

- [꼭 지킬 5가지](#꼭-지킬-5가지)
  1. [Entity에 Setter를 쓰지 않는다](#1-entity에-setter를-쓰지-않는다)
  2. [DTO는 record로 만들고, Entity를 그대로 반환하지 않는다](#2-dto는-record로-만들고-entity를-그대로-반환하지-않는다)
  3. [다른 도메인의 데이터는 그 도메인의 Service로 가져온다](#3-다른-도메인의-데이터는-그-도메인의-service로-가져온다)
  4. [예외는 BusinessException과 도메인 에러 코드로 던진다](#4-예외는-businessexception과-도메인-에러-코드로-던진다)
  5. [Flyway 파일 번호가 겹치지 않게 한다](#5-flyway-파일-번호가-겹치지-않게-한다)
- [그 밖의 규칙](#그-밖의-규칙)

---

## 꼭 지킬 5가지

### 1. Entity에 Setter를 쓰지 않는다

**규칙**: Entity에 `@Setter`를 붙이지 않는다. 값을 바꿀 때는 무슨 일인지 이름으로 드러나는 메서드를 만든다.

**이유**: Setter가 있으면 어디서든 값을 바꿀 수 있어서, 값이 이상할 때 바뀐 곳을 찾기 어렵다. 메서드로 만들면 그 메서드만 찾으면 되고, 값을 바꿀 때 지켜야 할 규칙도 한 곳에 모인다.

```java
// 하지 않는다
ingredient.setConsumedAt(LocalDateTime.now());
ingredient.setQuantity(null);

// 한다
ingredient.consume();
```

```java
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserIngredient extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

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

---

### 2. DTO는 record로 만들고, Entity를 그대로 반환하지 않는다

**규칙**: 요청과 응답은 `record`로 만든 DTO를 쓴다. Controller에서 Entity를 그대로 반환하지 않는다.

**이유**:
- Entity를 그대로 반환하면 DB 컬럼이 바뀔 때 API 응답도 같이 바뀌어서 프론트가 깨진다.
- 연관관계 때문에 무한 반복이나 불필요한 조회가 생길 수 있다.
- `record`는 생성자와 getter를 자동으로 만들고 값을 바꿀 수 없어서 DTO에 맞다.

```java
// 하지 않는다
@GetMapping("/api/fridge/ingredients")
public List<UserIngredient> getIngredients() { ... }

// 한다
@GetMapping("/api/fridge/ingredients")
public List<FridgeIngredientResponse> getIngredients() { ... }
```

```java
// 응답 DTO: Entity를 받아서 바꾸는 정적 메서드를 둔다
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

// 요청 DTO: 검증 어노테이션을 필드에 붙인다
public record AddIngredientRequest(
	@NotBlank @Size(max = 20) String name,
	@Positive BigDecimal quantity,
	LocalDate expiresAt
) {
}
```

이름은 요청 `~Request`, 응답 `~Response`로 끝낸다.

---

### 3. 다른 도메인의 데이터는 그 도메인의 Service로 가져온다

**규칙**: 다른 사람이 맡은 도메인의 데이터가 필요하면 그 도메인의 Service 메서드를 부른다. 다른 도메인의 Repository를 직접 쓰지 않는다.

**이유**: 데이터를 꺼낼 때의 규칙(다 쓴 재료 제외, 지난 재료 구분 등)은 그 도메인의 Service가 안다. Repository를 직접 쓰면 그 규칙을 모른 채 잘못된 데이터를 가져간다. 테이블 구조가 바뀌어도 Service만 고치면 된다.

```java
// RecipeService(혜린)에서 내 냉장고 재료가 필요할 때

// 하지 않는다
@RequiredArgsConstructor
public class RecipeService {
	private final UserIngredientRepository userIngredientRepository;   // 다른 도메인의 Repository

	public RecommendResponse recommend(UUID userId) {
		List<UserIngredient> ingredients = userIngredientRepository.findAllByUserId(userId);
		...
	}
}

// 한다
@RequiredArgsConstructor
public class RecipeService {
	private final FridgeService fridgeService;   // 그 도메인의 Service

	public RecommendResponse recommend(UUID userId) {
		List<FridgeIngredientResponse> ingredients = fridgeService.getActiveIngredients(userId);
		...
	}
}
```

필요한 메서드가 없으면 담당자에게 요청하거나, 같이 이야기하고 그 Service에 추가한다.

---

### 4. 예외는 BusinessException과 도메인 에러 코드로 던진다

**규칙**: 예상한 실패(데이터 없음, 권한 없음, 입력 오류 등)는 `BusinessException`에 에러 코드를 담아 던진다. 에러 코드는 도메인마다 enum으로 만든다.

**이유**: 각자 `RuntimeException`, `IllegalArgumentException`을 던지면 응답 모양이 제각각이 된다. 하나로 통일하면 `GlobalExceptionHandler`가 모두 같은 형식으로 바꿔 주고, 프론트는 에러를 한 가지 방식으로만 처리하면 된다.

```java
// 하지 않는다
throw new IllegalArgumentException("재료가 없습니다");
throw new RuntimeException("not found");

// 한다
throw new BusinessException(FridgeErrorCode.FRIDGE_INGREDIENT_NOT_FOUND);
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

- 에러 코드 이름은 `{도메인}_{상황}` (예: `SHOPPING_ITEM_NOT_FOUND`)
- 공통 코드(`VALIDATION_ERROR`, `UNAUTHORIZED` 등)는 `CommonErrorCode`에 있다
- try-catch로 예외를 삼키지 않는다. 처리할 수 없으면 그대로 던진다
- 자세한 형식은 노션 "API·에러 공통 규칙(M0)"을 본다

---

### 5. Flyway 파일 번호가 겹치지 않게 한다

**Flyway란**: DB 테이블 구조를 SQL 파일로 버전 관리하는 도구다. `src/main/resources/db/migration/`에 번호를 붙인 SQL 파일을 넣어 두면, 앱을 실행할 때 아직 실행하지 않은 파일만 번호 순서대로 DB에 실행한다. 어디까지 실행했는지는 DB의 `flyway_schema_history` 테이블에 기록된다.

덕분에 상대가 테이블을 추가해도 `git pull` 후 앱만 실행하면 내 DB가 자동으로 똑같아진다.

```
db/migration/
├── V1__init.sql
├── V2__create_users.sql
├── V3__create_user_ingredients.sql
└── V4__add_custom_name_to_user_ingredients.sql
```

**규칙**:
- 파일 이름은 `V{번호}__{설명}.sql`. 밑줄이 **두 개**다
- **PR을 올리기 전에 main의 마지막 번호를 확인하고 그다음 번호를 쓴다**
- 이미 main에 머지된 파일은 고치지 않는다. 바꿀 게 있으면 새 번호 파일을 만든다

**이유**: 둘이 각자 브랜치에서 같은 번호를 쓰면 머지 후 실행이 실패한다. 머지된 파일을 고치면 Flyway가 "실행했던 파일이 바뀌었다"며 앱 실행을 멈춘다.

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

번호가 겹쳤다면 늦게 머지하는 쪽이 자기 파일 번호를 올린다.

---

## 그 밖의 규칙

### 패키지와 계층

```
domain/fridge
├── controller   요청 받기, 검증, 응답
├── service      비즈니스 로직, 트랜잭션
├── repository   DB 조회·저장
├── entity
├── dto          ~Request, ~Response
└── error        FridgeErrorCode
```

- Controller는 Service만 부른다. Repository를 직접 부르지 않는다
- Controller에 비즈니스 로직을 넣지 않는다

### 이름

| 대상 | 규칙 | 예시 |
| --- | --- | --- |
| 클래스 | PascalCase + 역할 | `FridgeService`, `UserIngredientRepository` |
| 메서드 | camelCase, 동사로 시작 | `getIngredients`, `addIngredients` |
| 없으면 예외인 조회 | `get~` | `getIngredient(id)` |
| 없을 수 있는 조회 | `find~` (Optional 반환) | `findByName(name)` |
| 상수 | UPPER_SNAKE_CASE | `MAX_PHOTO_COUNT` |
| 테이블·컬럼 | snake_case, 테이블은 복수형 | `user_ingredients`, `expires_at` |
| boolean | `is~`, `has~` | `isExpiryEstimated` |

### Lombok과 의존성 주입

- 쓴다: `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PROTECTED)`, `@Builder`, `@Slf4j`
- 쓰지 않는다: `@Setter`, `@Data`
- 의존성은 생성자 주입(`@RequiredArgsConstructor` + `private final`). `@Autowired` 필드 주입은 쓰지 않는다

### Entity

- 모든 Entity는 `BaseTimeEntity`를 상속한다 (`created_at`, `updated_at` 자동 입력)
- 연관관계는 `fetch = FetchType.LAZY`

### 트랜잭션

- Service 클래스에 `@Transactional(readOnly = true)`, 데이터를 바꾸는 메서드에만 `@Transactional`
- Controller에는 붙이지 않는다

### API

- 경로: `/api` + 복수형 kebab-case (`/api/shopping-items`)
- JSON 필드: camelCase
- 날짜: ISO 8601, Asia/Seoul
- 목록: `?cursor=&size=20` → `{ items, nextCursor }`
- 상태 코드: 조회 200, 생성 201, 본문 없는 성공 204
- Controller 메서드에 `@Operation(summary = "...")`를 붙여 Swagger에 설명을 남긴다

### 값의 종류

- 로직이 갈리는 값(보관 위치, 상태)은 Java enum
- 화면에 목록으로 보여 줄 값(재료 카테고리, 단위, 레시피 필터)은 공통 코드 테이블

### 로그

- `@Slf4j` + `log.info / warn / error`. `System.out.println`은 쓰지 않는다
- 키, 토큰, 비밀번호, 개인정보는 로그에 남기지 않는다
- 예외는 `log.error("메시지", e)`처럼 예외 객체를 같이 넘긴다

### 테스트

- 클래스 이름: `{대상}Test` (예: `FridgeServiceTest`)
- 메서드 이름은 한글 허용, 무엇을 검증하는지 쓴다

```java
@Test
void 유통기한을_입력하지_않으면_평균_보관일로_추정한다() {
	// given
	// when
	// then
}
```

### 주석

- 코드만 봐도 알 수 있는 내용은 쓰지 않는다
- "왜 이렇게 했는지"가 필요한 곳에만 쓴다
- 나중에 할 일은 `// TODO: 내용 (이름)`
