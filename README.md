# 🧊 fridge-raid — 냉장고 털이 레시피봇

> 남은 재료로 오늘 뭐 먹지? 냉장고 사진이나 재료를 입력하면 AI가 만들 수 있는 레시피를 추천해 줍니다.

## ✨ 주요 기능

| 기능 | 설명 |
|---|---|
| 📝 재료 입력 | 자동완성으로 재료 입력, 수량·유통기한 함께 기록 |
| 📸 사진으로 재료 인식 | 냉장고·식재료 사진에서 재료 자동 추출 |
| 🍳 레시피 추천 | 가진 재료 기준으로 부족한 재료가 적은 메뉴 우선 추천 (시간·난이도·종류 필터) |
| 📖 레시피 상세 | 보유·부족 재료 구분, 조리 순서 |
| 💬 레시피봇 채팅 | 재료 대체, 인분 조절, 맛 조절 질문 |
| ❤️ 즐겨찾기 | 저장한 레시피, 지금 만들 수 있는지 표시 |
| 🥬 내 냉장고 | 보관 중인 재료와 유통기한 관리 |
| ⏰ 유통기한 알림 | 기한이 임박한 재료를 푸시로 알림 |
| 🛒 장보기 목록 | 부족한 재료를 모아 두고 산 재료는 냉장고로 옮기기 |
| 📷 요리 기록 | 만든 요리 사진·별점·메모 |
| 🤖 냉장고 챗봇 | "계란 10개 샀어"처럼 말로 냉장고 정리 |

## 🛠 기술 스택

| 영역 | 기술 |
|---|---|
| Frontend | Next.js (App Router, 정적 빌드), TypeScript, Tailwind CSS, TanStack Query, Zustand |
| Backend | Spring Boot 4.1, Java 21, Spring Data JPA, Spring Security, Spring Batch |
| DB | PostgreSQL 16 (Flyway로 테이블 관리), Redis 7 |
| AI | Google Gemini API (키는 백엔드에서만 관리) |
| 로그인 | Supabase Auth (카카오, 구글, 애플) |
| 푸시 | Firebase Cloud Messaging |
| 앱 | Capacitor (Android, iOS) |
| 배포 | Vercel (프론트), AWS EC2 + Docker (백엔드) |

## 🚀 시작하기

### 백엔드

필요한 것: JDK 21, Docker Desktop, Supabase 프로젝트 URL

```bash
# 1. DB·Redis 띄우기 (저장소 루트에서)
docker compose up -d

# 2. 로그인 토큰 검증용 환경 변수 넣기 (backend 폴더에서)
cd backend
export SUPABASE_URL="<Supabase Project URL>"

# 3. 실행
./gradlew bootRun
```

Windows PowerShell에서는 2·3번을 이렇게 실행한다.

```powershell
cd backend
$env:SUPABASE_URL="<Supabase Project URL>"
.\gradlew.bat bootRun
```

`$env:`로 넣은 값은 그 터미널 창에서만 유지된다. 새 창을 열면 다시 넣는다.

Docker가 없으면 H2(메모리 DB)로 실행할 수 있다. 이때도 로그인을 쓰려면 `SUPABASE_URL`을 먼저 넣는다.

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=h2'
```

#### 백엔드 환경 변수

| 이름 | 설명 | 어디서 찾나 |
|---|---|---|
| `SUPABASE_URL` | 로그인 토큰(JWT) 검증에 쓰는 Supabase 주소 (예: `https://abcd.supabase.co`) | Supabase 대시보드 > Project Settings > Data API > Project URL |

`SUPABASE_URL`이 없어도 서버는 뜨지만, 로그인한 사용자의 요청은 토큰 검증에 실패한다(401). 배포 서버에도 같은 값이 필요하다.

IntelliJ에서 실행할 때는 Run > Edit Configurations에서 `FridgeRaidBackendApplication`을 고르고, Environment variables에 `SUPABASE_URL=<Supabase Project URL>`을 넣는다.

실행되면 확인한다.

- 서버 상태: http://localhost:8080/actuator/health
- API 문서(Swagger): http://localhost:8080/swagger-ui.html

### 프론트엔드

필요한 것: Node.js 24, pnpm 10

```bash
# 1. 환경 변수 파일 만들기 (처음 한 번, frontend 폴더에서)
cd frontend
cp .env.example .env.local

# 2. 패키지 설치 (처음 한 번, package.json이 바뀌었을 때)
pnpm install

# 3. 실행
pnpm dev
```

Windows PowerShell에서는 1번을 `Copy-Item .env.example .env.local`로 실행한다.

`.env.local`에 값을 채운다. 실제 값은 팀원에게 받거나 Supabase 대시보드에서 찾는다.

| 이름 | 설명 | 어디서 찾나 |
|---|---|---|
| `NEXT_PUBLIC_API_URL` | 백엔드 주소 | 로컬은 `http://localhost:8080` |
| `NEXT_PUBLIC_SUPABASE_URL` | Supabase 주소 (백엔드 `SUPABASE_URL`과 같은 값) | Supabase 대시보드 > Project Settings > Data API > Project URL |
| `NEXT_PUBLIC_SUPABASE_ANON_KEY` | Supabase 공개 키 (publishable key) | Supabase 대시보드 > Project Settings > API Keys |

실행되면 확인한다.

- 화면: http://localhost:3000
- API 주소는 `.env.local`의 `NEXT_PUBLIC_API_URL`(기본 `http://localhost:8080`)이다. 백엔드를 먼저 띄워야 데이터가 보인다

배포용 정적 파일을 만들려면 빌드한다. 결과는 `frontend/out/`에 생긴다.

```bash
pnpm build
```

## 📁 프로젝트 구조

```
fridge-raid/
├── .github/
│   └── pull_request_template.md   # PR 템플릿
├── docs/
│   ├── adr/                       # 설계 결정 기록 (Architecture Decision Records)
│   ├── prompts/                   # AI 프롬프트 버전 관리
│   └── backend-conventions.md     # 백엔드 코딩 규칙
├── frontend/                      # Next.js 앱
├── backend/                       # Spring Boot 서버
├── .editorconfig
├── .gitignore
├── CONTRIBUTING.md                # 작업 규칙 (커밋, 브랜치, 커밋 전 체크)
└── README.md
```

## 👥 팀

| 이름 | 담당 |
|---|---|
| 승주 | 냉장고 쪽 기능 (재료 입력·사진 인식, 내 냉장고, 유통기한 알림, 장보기, 냉장고 챗봇), AI 공통, 공통 UI, 프론트·백엔드 공통 처리 |
| 혜린 | 레시피 쪽 기능 (추천, 상세, 레시피봇, 즐겨찾기, 요리 기록), 회원·인증, 로컬 인프라 |

## 🌿 작업 규칙

- `main`에 직접 push하지 않고 브랜치에서 작업한 뒤 PR로 머지한다
- 브랜치: `feat/기능명`, `fix/버그명`, `chore/작업명`, `docs/문서명`
- 커밋: `feat: 재료 입력 UI 추가`처럼 `머리말: 설명`
- 커밋 전 체크, 머리말 종류는 [CONTRIBUTING.md](./CONTRIBUTING.md)를 본다
- 백엔드 코드 규칙은 [docs/backend-conventions.md](./docs/backend-conventions.md)를 본다

## 🔐 주의

API 키 등 비밀값은 절대 커밋하지 않는다. `.env.example`만 커밋하고 실제 값은 각자 로컬 `.env.local`에 둔다.
