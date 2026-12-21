'use client';

/**
 * 파일명 : page.tsx
 * 설명   : 임시 확인 화면 (홈 화면을 만들 때 교체한다)
 *          - 서버 연결 확인: api-client로 /api/codes?group=UNIT 호출 (단위 8개가 나오면 성공)
 *          - 공통 UI 확인: 디자인 토큰, Button, Input, 토스트
 *          - 2단계 UI 확인: Chip, ListRow, Checkbox, BottomSheet, ConfirmDialog
 *          - 3단계 UI 확인: DdayBadge, IngredientTag
 * 작성자 : 혜린, 김승주
 * 작성일 : 2026-12-19
 * 수정일 : 2026-12-21 2·3단계 UI 확인 추가
 */
import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { BottomSheet } from '@/components/ui/BottomSheet';
import { ConfirmDialog } from '@/components/ui/Dialog';
import { Chip } from '@/components/ui/Chip';
import { ListRow } from '@/components/ui/ListRow';
import { Checkbox } from '@/components/ui/Checkbox';
import { DdayBadge } from '@/components/ui/DdayBadge';
import { IngredientTag } from '@/components/ui/IngredientTag';
import { useToast } from '@/lib/hooks/useToast';
import { api } from '@/lib/api/client';
import { getErrorMessage } from '@/lib/messages';
import { queryKeys } from '@/lib/query-keys';

type CodeResponse = { code: string; name: string };

export default function Home() {
  const toast = useToast();
  const [sheetOpen, setSheetOpen] = useState(false);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [picked, setPicked] = useState<string[]>(['계란']);
  const [bought, setBought] = useState(false);

  const toggle = (name: string) =>
    setPicked((prev) => (prev.includes(name) ? prev.filter((n) => n !== name) : [...prev, name]));

  const { data, isPending, error } = useQuery({
    queryKey: queryKeys.codes('UNIT'),
    queryFn: () => api.get<CodeResponse[]>('/api/codes', { group: 'UNIT' }),
  });

  return (
    <div className="flex flex-col gap-6 p-5">
      {/* 서버 연결 확인 (api-client) */}
      <section className="flex flex-col gap-1 rounded-card bg-surface p-4">
        <h2 className="text-title-3">서버 연결</h2>
        {isPending && <p className="text-caption text-ink-600">불러오는 중…</p>}
        {error && <p className="text-caption text-danger-text">{getErrorMessage(error)}</p>}
        {data && (
          <p className="text-caption text-primary">
            단위 {data.length}개: {data.map((c) => c.name).join(', ')}
          </p>
        )}
      </section>

      {/* 디자인 토큰 확인 */}
      <section className="flex flex-col gap-2">
        <h1 className="text-title-1">오늘 쓸 재료를 골라요</h1>
        <p className="text-caption text-ink-600">세이지 그린 토큰 확인</p>
      </section>

      {/* 입력칸 확인 */}
      <section className="flex flex-col gap-3">
        <Input label="재료 이름" placeholder="재료 이름 검색" />
        <Input label="수량" defaultValue="0" error="1 이상으로 입력해 주세요." />
      </section>

      {/* 버튼·토스트 확인 */}
      <section className="flex flex-col gap-2">
        <Button onClick={() => toast.success('추가했어요')}>레시피 추천받기</Button>
        <Button variant="secondary" onClick={() => toast.error('서버에 연결할 수 없어요.')}>
          에러 토스트
        </Button>
        <div className="flex gap-2">
          <Button variant="ghost" size="sm" fullWidth={false}>
            나중에
          </Button>
          <Button variant="danger" size="sm" fullWidth={false}>
            삭제
          </Button>
          <Button size="sm" fullWidth={false} loading>
            저장
          </Button>
        </div>
      </section>

      {/* 3단계 UI 확인: 유통기한 배지, 고른 재료 칩 */}
      <section className="flex flex-col gap-3">
        <div className="flex flex-wrap gap-2">
          {[-1, 0, 1, 2, 3, 7].map((d) => (
            <DdayBadge key={d} days={d} />
          ))}
        </div>
        <div className="flex gap-2 overflow-x-auto">
          <IngredientTag name="계란" days={1} onRemove={() => toast.success('뺐어요')} />
          <IngredientTag name="양파" days={5} onRemove={() => toast.success('뺐어요')} />
          <IngredientTag name="마요네즈" isNew onRemove={() => toast.success('뺐어요')} />
        </div>
      </section>

      {/* 2단계 UI 확인 */}
      <section className="flex flex-col gap-3">
        <div className="flex flex-wrap gap-2">
          {['계란', '양파', '두부'].map((name) => (
            <Chip key={name} selected={picked.includes(name)} onClick={() => toggle(name)}>
              {name}
            </Chip>
          ))}
          <Chip onRemove={() => toast.success('뺐어요')}>대파</Chip>
        </div>

        <div className="overflow-hidden rounded-card">
          <ListRow
            left={<Checkbox checked={bought} onCheckedChange={setBought} />}
            title="우유"
            description="1개 · 냉장"
            right={<DdayBadge days={1} />}
          />
          <ListRow
            title="설정"
            onClick={() => toast.success('눌렀어요')}
            right={<span className="text-ink-400">›</span>}
          />
        </div>

        <Button variant="secondary" onClick={() => setSheetOpen(true)}>
          시트 열기
        </Button>
        <Button variant="danger" onClick={() => setDialogOpen(true)}>
          삭제 확인 창 열기
        </Button>
      </section>

      <BottomSheet
        open={sheetOpen}
        onOpenChange={setSheetOpen}
        title="새 재료 추가"
        description="개수와 유통기한을 입력해 주세요."
        footer={<Button onClick={() => setSheetOpen(false)}>추가</Button>}
      >
        <Input label="수량" placeholder="1" />
      </BottomSheet>

      <ConfirmDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        title="재료를 삭제할까요?"
        description="삭제하면 되돌릴 수 없어요."
        confirmLabel="삭제"
        danger
        onConfirm={() => {
          setDialogOpen(false);
          toast.success('삭제했어요');
        }}
      />
    </div>
  );
}
