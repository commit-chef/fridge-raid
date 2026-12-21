/**
 * 파일명 : FridgeListSkeleton.tsx
 * 설명   : 내 냉장고 목록 불러오는 중 (캔버스 ST-S30-loading). 묶음 2개, 4줄 + 2줄
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { Skeleton } from '@/components/ui/Skeleton';

function SkeletonGroup({ rows }: { rows: number }) {
  return (
    <div className="flex flex-col gap-2">
      <Skeleton className="h-3 w-10" />
      <div className="divide-line rounded-card bg-surface divide-y">
        {Array.from({ length: rows }, (_, i) => (
          <div key={i} className="flex min-h-14 items-center gap-3 px-5 py-3">
            <Skeleton className="h-3.5 flex-1" />
            <Skeleton className="h-3.5 w-10" />
            <Skeleton className="h-5 w-11 rounded-full" />
          </div>
        ))}
      </div>
    </div>
  );
}

export function FridgeListSkeleton() {
  return (
    <div role="status" aria-label="불러오는 중" className="flex flex-col gap-4">
      <SkeletonGroup rows={4} />
      <SkeletonGroup rows={2} />
    </div>
  );
}
