# 프론트엔드 화면 개발 규칙

작성자: 김승주 · 작성일: 2026-12-21

화면을 만들 때 이 문서를 먼저 본다. 공통 컴포넌트를 쓰고, 없는 것만 새로 만든다.
AI 도구에게 화면을 맡길 때도 이 문서를 같이 읽게 한다.

---

## 1. 먼저 볼 것 (순서대로)

| 순서 | 무엇 | 어디 | 왜 |
| --- | --- | --- | --- |
| 1 | 화면 시안 | 화면 설계 캔버스 > 디자인 시스템·시안 페이지 > "세이지 그린 시안 · 승주(B) 13개" | 화면 모양과 배치의 기준 |
| 2 | 컴포넌트 모양 | 같은 페이지 > "디자인 시스템 · 컴포넌트 · 세이지 그린" | 버튼, 칩, 시트 모양의 기준 |
| 3 | 상태 화면 | 캔버스 > 상태 화면 페이지 (ST-로 시작) | 빈 목록, 에러, 검색 결과 없음 |
| 4 | API 명세 | 노션 "ERD·API 명세" 페이지, Swagger(`http://localhost:8080/swagger-ui.html`) | 주소, 요청·응답 모양 |
| 5 | API 타입 | `src/types/api.d.ts` (`pnpm gen:api`로 생성) | 응답 타입을 직접 쓰지 않는다 |
| 6 | 이 문서의 공통 컴포넌트 목록 | 아래 4번 | 이미 있는 것을 다시 만들지 않는다 |

시안과 이 문서가 다르면 시안을 따르고, 이 문서를 고친다.

---

## 2. 폴더 구조

```
src/
├── app/                      화면 (주소 = 폴더 이름)
│   ├── layout.tsx            최상위 틀 (Providers, AppShell)
│   ├── providers.tsx         TanStack Query, 토스트
│   ├── error.tsx             예상 못한 오류 화면
│   ├── not-found.tsx         없는 주소 화면
│   └── fridge/page.tsx       화면 하나 = page.tsx 하나
├── components/
│   ├── layout/               AppShell, Header, BottomTab
│   └── ui/                   공통 부품 (두 화면 이상에서 쓰는 것)
├── features/                 기능별 코드
│   └── fridge/
│       ├── api.ts            이 기능의 API 호출 함수
│       ├── hooks.ts          useQuery, useMutation 묶음
│       └── components/       이 기능에서만 쓰는 부품
├── lib/
│   ├── api/                  client.ts, api-error.ts
│   ├── hooks/                useToast
│   ├── utils/                cn.ts, date.ts
│   ├── env.ts                환경 변수
│   ├── messages.ts           에러·토스트 문구
│   ├── query-keys.ts         캐시 키
│   ├── routes.ts             화면 주소
│   └── constants.ts          숫자 제한
└── types/api.d.ts            API 타입 (자동 생성, 직접 고치지 않는다)
```

- `page.tsx`에는 화면 조립만 둔다. API 호출과 로직은 `features/{기능}/`에 둔다.
- 한 화면에서만 쓰는 부품은 `features/{기능}/components/`, 두 화면 이상이면 `components/ui/`.

---

## 3. 디자인 토큰 (색 코드를 직접 쓰지 않는다)

| 용도 | 클래스 | 값 |
| --- | --- | --- |
| 주색 (버튼, 선택) | `bg-primary`, `text-primary`, `border-primary` | #3A6B4C |
| 주색 옅은 배경 (선택된 칩) | `bg-primary-50` | #EAF4EE |
| 보조색 | `bg-accent` | #6FA382 |
| 글자 진함 / 보통 / 흐림 | `text-ink-900` / `text-ink-600` / `text-ink-400` | #191F28 / #4E5968 / #8B95A1 |
| 화면 배경 | `bg-bg` | #F7F8FA |
| 카드·시트 배경 | `bg-surface` | #FFFFFF |
| 구분선 | `border-line` | #EEF0F3 |
| 위험 (삭제, 지남) | `bg-danger`, `bg-danger-soft`, `text-danger-text` | |
| 주의 (곧 지남) | `bg-warning-soft`, `text-warning-text` | |
| 중립 배지 | `bg-neutral-soft` | |

| 글자 | 클래스 | 크기 |
| --- | --- | --- |
| 화면 큰 제목 | `text-title-1` | 24 / 굵게 |
| 섹션 제목 | `text-title-2` | 20 |
| 카드·시트 제목, 헤더 | `text-title-3` | 17 |
| 본문 | `text-body` | 15 |
| 보조 설명 | `text-caption` | 13 |
| 배지, 탭 글자 | `text-label` | 12 |

| 모서리 | 클래스 | 값 |
| --- | --- | --- |
| 버튼, 입력칸 | `rounded-control` | 12px |
| 카드 | `rounded-card` | 16px |
| 하단 시트 | `rounded-t-sheet` | 24px |

금지: `bg-[#3a6b4c]`처럼 색 코드 직접 쓰기, `text-[15px]`처럼 글자 크기 직접 쓰기, `style={{ color: ... }}`.

---

## 4. 공통 컴포넌트 목록

### 레이아웃 (`components/layout/`)

| 이름 | 언제 | 사용 예 |
| --- | --- | --- |
| `AppShell` | 모든 화면 (layout.tsx에서 자동 적용) | 직접 쓰지 않는다 |
| `Header` | 화면 맨 위 제목줄 | `<Header title="내 냉장고" />`, `<Header title="재료 편집" showBack right={<button>저장</button>} />` |
| `BottomTab` | 탭 화면 하단 (자동) | 탭 화면은 `routes.ts`의 `TAB_ROUTES`에 넣는다 |

### 부품 (`components/ui/`)

| 이름 | 언제 | 사용 예 |
| --- | --- | --- |
| `Button` | 모든 버튼 | `<Button>추가</Button>`, `variant="secondary"·"ghost"·"danger"`, `size="sm"`, `fullWidth={false}`, `loading` |
| `Input`, `TextArea` | 글자 입력 | `<Input label="재료 이름" error={errors.name?.message} />` |
| `Chip` | 고르는 칩, 필터 | `<Chip selected={on} onClick={toggle}>계란</Chip>`, `onRemove`로 x 버튼 |
| `ListRow` | 목록 한 줄 | `<ListRow title="계란" description="10개 · 냉장" right={<DdayBadge days={3} />} onClick={...} />` |
| `Checkbox` | 체크 | `<Checkbox checked={v} onCheckedChange={setV} label="우유" />` |
| `BottomSheet` | 아래에서 올라오는 시트 | `<BottomSheet open={open} onOpenChange={setOpen} title="재료 추가" footer={<Button>추가</Button>}>...</BottomSheet>` |
| `ConfirmDialog` | 삭제 같은 확인 창 | `<ConfirmDialog open={open} onOpenChange={setOpen} title="삭제할까요?" confirmLabel="삭제" danger onConfirm={...} />` |
| `DdayBadge` | 유통기한 표시 | `<DdayBadge days={daysUntil(item.expiresAt)} />`, 추정 기한은 `estimated` ("약 D-4") |
| `IngredientTag` | 고른 재료 칩 (D-day, 새 재료) | `<IngredientTag name="계란" days={2} onRemove={...} />`, `isNew` |
| `SegmentedTabs` | 2~3칸 탭 (보관 중 / 지난 재료) | `<SegmentedTabs value={tab} onChange={setTab} options={[{ value: 'active', label: '보관 중', count: 12 }]} />` |
| `Skeleton` | 불러오는 중 자리 표시 | `<Skeleton className="h-4 w-1/2" />`, `useDelayedFlag(isPending)`과 같이 써서 300ms 뒤에만 보이게 |
| `EmptyState` | 빈 목록 안내 | `<EmptyState title="냉장고가 비어 있어요" description="..." action={<Button>...</Button>} />` |
| `ErrorState` | 목록 불러오기 실패 + 다시 시도 | `<ErrorState error={error} onRetry={refetch} retrying={isFetching} />`, 훅에 `meta: { silent: true }` |

### 아직 없는 것 (필요한 화면을 만들 때 추가)

Stepper(수량 ±), Toggle, FAB(지금은 S-30 page.tsx 안에만 있음), 고른 재료 트레이, Spinner, ChatView, ImagePicker.
만들기 전에 승주에게 먼저 말한다. 둘이 같은 것을 따로 만들지 않기 위해서다.

---

## 5. 유틸·훅

| 이름 | 위치 | 쓰는 법 |
| --- | --- | --- |
| `cn` | `lib/utils/cn` | 클래스 합치기 `cn('p-4', active && 'text-primary')` |
| `daysUntil`, `formatDday`, `todaySeoul` | `lib/utils/date` | D-day는 항상 이것으로 계산 (서울 시간) |
| `useToast` | `lib/hooks/useToast` | `toast.success(TOAST_MESSAGES.added)` |
| `useDelayedFlag` | `lib/hooks/useDelayedFlag` | `const showSkeleton = useDelayedFlag(isPending)` (300ms 넘게 로딩일 때만 true) |
| `ROUTES` | `lib/routes` | `router.push(ROUTES.fridge)`, 주소 문자열 직접 쓰지 않기 |
| `queryKeys` | `lib/query-keys` | 캐시 키. 새 기능은 여기에 키를 추가 |
| `LIMITS` | `lib/constants` | 사진 3장, 이름 20자, 페이지 20, 검색 대기 300ms, 스켈레톤 대기 300ms |
| `ERROR_MESSAGES`, `TOAST_MESSAGES`, `getErrorMessage` | `lib/messages` | 문구는 여기에 모은다 |

---

## 6. API 호출 규칙

1. `fetch`를 직접 쓰지 않는다. 항상 `api.get/post/put/patch/delete`를 쓴다. (주소, 토큰, 에러 변환이 자동)
2. 응답 타입은 `src/types/api.d.ts`에서 가져온다. 백엔드가 바뀌면 `pnpm gen:api`를 다시 실행한다.
3. 호출 함수는 `features/{기능}/api.ts`, `useQuery`·`useMutation`은 `features/{기능}/hooks.ts`에 둔다.
4. 캐시 키는 `queryKeys`에서 만든다. 저장·삭제가 성공하면 `invalidateQueries`로 목록을 새로 고친다.
5. 에러는 전역에서 자동으로 토스트가 뜬다. 화면에서 직접 처리할 때만 `meta: { silent: true }`를 넣는다.
6. 입력칸 검증 에러(`VALIDATION_ERROR`)는 `error.details`의 `field`로 해당 입력칸 아래에 보여 준다.

```ts
// features/fridge/api.ts
export const fridgeApi = {
  list: () => api.get<FridgeItem[]>('/api/fridge/ingredients'),
  add: (body: AddIngredientRequest) => api.post<FridgeItem>('/api/fridge/ingredients', body),
};

// features/fridge/hooks.ts
export function useFridgeItems() {
  return useQuery({ queryKey: queryKeys.fridge.list(), queryFn: fridgeApi.list });
}
export function useAddIngredient() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: fridgeApi.add,
    onSuccess: () => qc.invalidateQueries({ queryKey: queryKeys.fridge.all }),
  });
}
```

---

## 7. 화면 만들 때 체크리스트

- [ ] 시안(1번 표)을 보고, 4번 목록에서 쓸 컴포넌트를 먼저 고른다
- [ ] 색·글자·모서리는 토큰 클래스만 쓴다
- [ ] 불러오는 중, 빈 목록, 에러 세 가지 상태를 다 만든다 (캔버스 ST- 화면 참고)
- [ ] 버튼에서 저장 중에는 `loading`을 켠다 (두 번 누르기 방지)
- [ ] 문구는 시안 그대로, 공통 문구는 `messages.ts`
- [ ] 휴대폰 크기(개발자 도구 기기 툴바, iPhone)로 확인한다
- [ ] `pnpm lint && pnpm build`가 통과한다

---

## 8. 공통 규칙

- 패키지 설치는 `frontend/` 안에서 `pnpm`으로만 한다. `npm` 금지, 루트에서 설치 금지.
- 파일 맨 위에 헤더 주석을 단다.
  ```
  /**
   * 파일명 : X
   * 설명   : ...
   * 작성자 : 이름
   * 작성일 : YYYY-MM-DD
   */
  ```
- 컴포넌트 파일은 `PascalCase.tsx`, 그 외는 `kebab-case.ts` 또는 `camelCase.ts`.
- 버튼·이벤트가 있는 파일만 맨 위에 `'use client'`를 쓴다.
- 키와 비밀 값은 `.env.local`에만. 커밋 전에 `git diff --cached`로 확인한다.
- 공통 컴포넌트를 추가·변경하면 이 문서의 4번 표를 같이 고친다.
