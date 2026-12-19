'use client';

/**
 * 파일명 : page.tsx
 * 설명   : 임시 확인 화면 (홈 화면을 만들 때 교체한다)
 *          - 서버 연결 확인: 백엔드 /actuator/health 호출 (혜린)
 *          - 공통 UI 확인: 디자인 토큰, Button, Input, 토스트 (승주)
 * 작성자 : 혜린, 승주
 * 작성일 : 2026-12-19
 */
import { useQuery } from '@tanstack/react-query';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { useToast } from '@/lib/hooks/useToast';
import { env } from '@/lib/env';

async function fetchHealth(): Promise<{ status: string }> {
  const res = await fetch(`${env.apiUrl}/actuator/health`);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export default function Home() {
  const toast = useToast();
  const { data, isPending, isError } = useQuery({
    queryKey: ['health'],
    queryFn: fetchHealth,
  });

  return (
    <main className="flex flex-col gap-6 p-5">
      {/* 서버 연결 확인 (혜린) */}
      <section className="flex flex-col gap-1 rounded-card bg-surface p-4">
        <h2 className="text-title-3">서버 연결</h2>
        {isPending && <p className="text-caption text-ink-600">서버 확인 중…</p>}
        {isError && <p className="text-caption text-danger-text">연결 실패 (백엔드 실행·CORS 확인)</p>}
        {data && <p className="text-caption text-primary">서버 연결됨 ({data.status})</p>}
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
