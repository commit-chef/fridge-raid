/**
 * 파일명 : DdayBadge.tsx
 * 설명   : 유통기한 배지. 남은 일수로 색을 나눈다.
 *          - 지남, D-day, D-1: 빨강 (바로 써야 함)
 *          - D-2, D-3: 주황 (곧 써야 함)
 *          - D-4 이상: 회색 (여유)
 *          사용 예) <DdayBadge days={daysUntil(item.expiresAt)} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { cn } from '@/lib/utils/cn';
import { formatDday } from '@/lib/utils/date';

export function DdayBadge({ days, className }: { days: number; className?: string }) {
  const tone =
    days <= 1
      ? 'bg-danger-soft text-danger-text'
      : days <= 3
        ? 'bg-warning-soft text-warning-text'
        : 'bg-neutral-soft text-ink-600';

  return (
    <span className={cn('inline-flex h-5 items-center rounded-full px-2 text-label', tone, className)}>
      {formatDday(days)}
    </span>
  );
}
