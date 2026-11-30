# 작업 규칙

`fridge-raid`에서 같이 작업할 때 지키는 규칙이다.

코드 작성 규칙은 [백엔드 코딩 규칙](./docs/backend-conventions.md)을 본다.

## 작업 흐름

1. `main`에서 브랜치를 딴다 (예: `chore/backend-setup`)
2. 작업한다
3. 커밋 전에 `backend/`에서 `./gradlew spotlessApply`, `./gradlew test`를 실행한다
4. `머리말: 설명` 형식으로 커밋한다 (예: `feat: 내 냉장고 목록 조회 API`)
5. 푸시하고 머지한다. (리뷰는 추후 결정한다.)

## 커밋 전 체크

### 백엔드

`backend/` 폴더에서 실행한다.

```bash
cd backend
./gradlew spotlessApply
./gradlew test
```

| 명령 | 하는 일 | 실패하면 |
| --- | --- | --- |
| `./gradlew spotlessApply` | 들여쓰기, 줄바꿈, 안 쓰는 import를 네이버 규칙대로 자동으로 고친다. 로직은 바뀌지 않는다 | 고쳐진 파일이 `git status`에 나온다. 같이 커밋한다 |
| `./gradlew test` | 테스트를 전부 돌려서 코드가 깨지지 않았는지 확인한다. 앱이 뜨는지도 여기서 본다 | `FAILED` 아래 테스트 이름과 `Caused by` 줄을 보고 고친다. 자세한 결과는 `build/reports/tests/test/index.html` |

참고

- `./gradlew`는 `backend/` 안에 있다. 루트에서 치면 `no such file or directory`가 나온다. 루트에서 실행하려면 `./backend/gradlew -p backend spotlessApply`
- 정리 규칙 파일은 `backend/config/naver-eclipse-formatter.xml`이다
- 고치지 않고 검사만 하려면 `./gradlew spotlessCheck`

### 프론트엔드

프론트엔드 세팅 후 추가한다.

## 커밋 메시지

형식: `머리말: 한 줄 설명`

| 머리말 | 언제 | 예시 |
| --- | --- | --- |
| `feat` | 새 기능 | `feat: 내 냉장고 목록 조회 API` |
| `fix` | 버그 수정 | `fix: 유통기한 D-day 계산 오류 수정` |
| `chore` | 설정, 도구, 잡일 | `chore: Spotless 설정 추가` |
| `refactor` | 동작은 같고 구조만 개선 | `refactor: 에러 응답 생성 로직 분리` |
| `docs` | 문서 | `docs: README 실행 방법 추가` |
| `test` | 테스트만 추가, 수정 | `test: 재료 추가 API 테스트` |
| `style` | 포맷만 변경 | `style: spotlessApply 적용` |

헷갈리면 사용자가 앱에서 달라진 걸 느끼는지로 판단한다. 느끼면 `feat`, `fix`, 못 느끼면 `chore`, `refactor`, `docs`.

## 브랜치

- 형식: `머리말/짧은-설명` (소문자, 하이픈)
- 예: `chore/backend-setup`, `feat/F-07-fridge-list`, `fix/error-response`
- `main`에 직접 푸시하지 않는다. 브랜치를 따서 작업하고 PR로 머지한다

## 비밀값

- 키와 비밀번호는 `.env.local`, GitHub Secrets, 서버 환경 변수에만 둔다
- 노션, 카톡, 커밋에 올리지 않는다
- `.env.example`에는 변수 이름만 적고 값은 비워 둔다
