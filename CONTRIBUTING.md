# 작업 규칙

## 커밋 전 체크

| 영역 | 실행 위치 | 명령 |
| --- | --- | --- |
| 백엔드 | `backend/` | `./gradlew spotlessApply` → `./gradlew test` |
| 프론트엔드 | `frontend/` |  |

- `./gradlew`는 `backend/` 안에 있다. 루트에서 치면 `no such file or directory`가 나온다.
  루트에서 실행하려면 `./backend/gradlew -p backend spotlessApply`
- `spotlessApply`는 코드 모양을 네이버 규칙(`backend/config/naver-eclipse-formatter.xml`)대로 자동 정리한다

## 커밋 메시지

형식: `머리말: 한 줄 설명`

| 머리말 | 언제 | 예시 |
| --- | --- | --- |
| feat | 새 기능 | `feat: 내 냉장고 목록 조회 API` |
| fix | 버그 수정 | `fix: 유통기한 D-day 계산 오류 수정` |
| chore | 설정·도구·잡일 | `chore: Spotless 설정 추가` |
| refactor | 동작은 같고 구조만 개선 | `refactor: 에러 응답 생성 로직 분리` |
| docs | 문서 | `docs: README 실행 방법 추가` |
| test | 테스트만 추가·수정 | `test: 재료 추가 API 테스트` |
| style | 포맷만 변경 | `style: spotlessApply 적용` |

헷갈리면: 사용자가 앱에서 달라진 걸 느끼면 feat·fix, 못 느끼면 chore·refactor·docs.

## 브랜치

- 형식: `머리말/짧은-설명` (소문자, 하이픈)
- 예: `chore/backend-setup`, `feat/F-07-fridge-list`, `fix/error-response`
- main에 직접 푸시하지 않고 브랜치 따서 머지한다.

## 비밀값

- 키·비밀번호는 `.env.local`, GitHub Secrets, 서버 환경 변수에만 둔다
- 노션·카톡·커밋에 올리지 않는다. `.env.example`에는 변수 이름만 적는다
