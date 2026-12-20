'use client';

/**
 * 파일명 : page.tsx
 * 설명   : 임시 확인 화면 (홈 화면을 만들 때 교체한다)
 *          - 서버 연결 확인: api-client로 /api/codes?group=UNIT 호출 (단위 8개가 나오면 성공)
 *          - 공통 UI 확인: 디자인 토큰, Button, Input, 토스트
 * 작성자 : 혜린, 김승주
 * 작성일 : 2026-12-19
 */
import { useQuery } from '@tanstack/react-query';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { useToast } from '@/lib/hooks/useToast';
import { api } from '@/lib/api/client';
import { getErrorMessage } from '@/lib/messages';

type CodeResponse = { code: string; name: string };

export default function Home() {
  const toast = useToast();
  const { data, isPending, error } = useQuery({
    queryKey: ['codes', 'UNIT'],
    queryFn: () => api.get<CodeResponse[]>('/api/codes', { group: 'UNIT' }),
  });

  return (
    <main className="flex flex-col gap-6 p-5">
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
        <div className="flex gap-2">
          <span className="rounded-full bg-danger-soft px-2 text-label text-danger-text">D-1</span>
          <span className="rounded-full bg-warning-soft px-2 text-label text-warning-text">D-3</span>
          <span className="rounded-full bg-neutral-soft px-2 text-label text-ink-600">D-7</span>
        </div>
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
    </main>
  );
}
