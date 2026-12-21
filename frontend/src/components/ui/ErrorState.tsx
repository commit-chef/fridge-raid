'use client';

/**
 * 파일명 : ErrorState.tsx
 * 설명   : 목록을 불러오지 못했을 때 가운데 안내 + 다시 시도 (공통 에러 화면, C-03)
 *          - 문구는 getErrorMessage(error)로 서버 메시지 → 공통 문구 순서로 고른다
 *          - traceId는 화면에 보이지 않는다
 *          사용 예) <ErrorState error={error} onRetry={refetch} retrying={isFetching} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { Button } from '@/components/ui/Button';
import { getErrorMessage } from '@/lib/messages';

type ErrorStateProps = {
  title?: string;
  error: unknown;
  onRetry: () => void;
  retrying?: boolean;
};

export function ErrorState({
  title = '목록을 불러오지 못했어요',
  error,
  onRetry,
  retrying = false,
}: ErrorStateProps) {
  return (
    <div
      role="alert"
      className="flex flex-1 flex-col items-center justify-center gap-3 p-6 text-center"
    >
      <p className="text-title-3 text-ink-900">{title}</p>
      <p className="text-body text-ink-600">{getErrorMessage(error)}</p>
      <div className="mt-2 w-56">
        <Button onClick={onRetry} loading={retrying}>
          다시 시도
        </Button>
      </div>
    </div>
  );
}
