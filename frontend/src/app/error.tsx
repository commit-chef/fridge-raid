'use client';

/**
 * 파일명 : error.tsx
 * 설명   : 화면을 그리다 예상 못한 오류가 났을 때 화면 (흰 화면 대신 보여 준다)
 *          - 다시 시도: 그 화면만 다시 그린다
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { useEffect } from 'react';
import { Button } from '@/components/ui/Button';

export default function Error({ error, reset }: { error: Error & { digest?: string }; reset: () => void }) {
  useEffect(() => {
    console.error(error);
  }, [error]);

  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-3 p-5 text-center">
      <p className="text-title-2">문제가 생겼어요</p>
      <p className="text-body text-ink-600">잠시 후 다시 시도해 주세요.</p>
      <div className="mt-2 w-40">
        <Button onClick={reset}>다시 시도</Button>
      </div>
    </div>
  );
}
