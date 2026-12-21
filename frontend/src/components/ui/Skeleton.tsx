/**
 * 파일명 : Skeleton.tsx
 * 설명   : 불러오는 중에 보여 주는 회색 자리 표시
 *          - 크기는 className으로 정한다
 *          - 응답이 빨리 오면 깜빡이므로 useDelayedFlag(isPending)과 같이 쓴다 (300ms 뒤에만 보임)
 *          사용 예) <Skeleton className="h-4 w-1/2" />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { cn } from '@/lib/utils/cn';

export function Skeleton({ className }: { className?: string }) {
  return (
    <div
      aria-hidden="true"
      className={cn('bg-line animate-pulse rounded-md', className)}
    />
  );
}
