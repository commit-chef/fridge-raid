# AI 작업 규칙

fridge-raid는 냉장고 재료로 레시피를 추천하는 앱이다. 프론트(Next.js)와 백엔드(Spring Boot)를 한 저장소에서 관리한다.

## 반드시 지킬 것
- 코딩 규칙은 docs/backend-conventions.md를 따른다
- Entity에 @Setter를 쓰지 않는다. 값 변경은 의미 있는 메서드로 만든다
- DTO는 record. Controller에서 Entity를 반환하지 않는다
- 예외는 BusinessException + 도메인 에러 코드 enum으로 던진다
- 테이블은 Flyway SQL 파일로만 만든다. 파일 번호는 main의 마지막 번호 다음
- 모든 클래스 위에 헤더 주석(파일명, 설명, 작성자, 작성일)을 단다
- 비밀값(API 키 등)을 코드나 설정 파일에 쓰지 않는다. 환경 변수로 읽는다

## 하지 말 것
- 요청하지 않은 파일을 고치거나 지우지 않는다
- 새 라이브러리를 마음대로 추가하지 않는다. 필요하면 먼저 묻는다
- 이미 main에 머지된 Flyway 파일을 고치지 않는다

## 명령 (backend/ 폴더에서)
- 실행: ./gradlew bootRun --args='--spring.profiles.active=h2'
- 포맷: ./gradlew spotlessApply
- 테스트: ./gradlew test
- 작업을 마치면 spotlessApply와 test를 실행해서 통과하는지 확인한다

## 참고 문서
- 작업 규칙: CONTRIBUTING.md
- API·에러 형식: 노션 "API·에러 공통 규칙(M0)"
