'use client';

/**
 * 파일명 : page.tsx (fridge)
 * 설명   : S-30 내 냉장고
 *          - 보관 중 / 지난 재료 탭, 정렬(유통기한 임박순 / 등록순), 보관 위치별 묶음, D-day 배지
 *          - 상태: 로딩(300ms 넘을 때만 스켈레톤), 빈 냉장고, 오류(다시 시도)
 *          - API: GET /api/fridge/ingredients?status=active|expired&sort=expiry|created
 *          - 아직 없음: 편집(여러 개 선택·다 썼어요), 챗봇(S-32), 재료 수정 시트(S-31)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { Header } from '@/components/layout/Header';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';
import { ErrorState } from '@/components/ui/ErrorState';
import { SegmentedTabs } from '@/components/ui/SegmentedTabs';
import { FridgeGroupList } from '@/features/fridge/components/FridgeGroupList';
import { FridgeListSkeleton } from '@/features/fridge/components/FridgeListSkeleton';
import { useFridgeItems } from '@/features/fridge/hooks';
import type { FridgeSort, FridgeStatus } from '@/features/fridge/types';
import { useDelayedFlag } from '@/lib/hooks/useDelayedFlag';
import { ROUTES } from '@/lib/routes';

const SORT_LABEL: Record<FridgeSort, string> = {
  expiry: '유통기한 임박순',
  created: '등록순',
};

const EMPTY_TEXT: Record<FridgeStatus, { title: string; description: string }> =
  {
    active: {
      title: '냉장고가 비어 있어요',
      description: '홈에서 재료를 넣어 보세요.',
    },
    expired: {
      title: '지난 재료가 없어요',
      description: '유통기한이 지난 재료가 여기에 모여요.',
    },
  };

export default function FridgePage() {
  const router = useRouter();
  const [status, setStatus] = useState<FridgeStatus>('active');
  const [sort, setSort] = useState<FridgeSort>('expiry');

  // 탭 숫자를 보여 주려고 두 탭을 함께 불러온다 (사용자당 재료가 많지 않아 전부 받는 API)
  const active = useFridgeItems({ status: 'active', sort });
  const expired = useFridgeItems({ status: 'expired', sort });
  const current = status === 'active' ? active : expired;

  const showSkeleton = useDelayedFlag(current.isPending);
  const items = current.data?.items ?? [];

  return (
    <>
      <Header title="내 냉장고" />

      <div className="flex flex-1 flex-col gap-4 px-5 pt-3 pb-24">
        <SegmentedTabs
          ariaLabel="재료 상태"
          value={status}
          onChange={setStatus}
          options={[
            {
              value: 'active',
              label: '보관 중',
              count: active.data?.items.length,
            },
            {
              value: 'expired',
              label: '지난 재료',
              count: expired.data?.items.length,
            },
          ]}
        />

        {current.isError ? (
          <ErrorState
            error={current.error}
            onRetry={() => current.refetch()}
            retrying={current.isFetching}
          />
        ) : current.isPending ? (
          showSkeleton && <FridgeListSkeleton />
        ) : items.length === 0 ? (
          <EmptyState
            {...EMPTY_TEXT[status]}
            action={
              status === 'active' && (
                <Button onClick={() => router.push(ROUTES.home)}>
                  재료 넣으러 가기
                </Button>
              )
            }
          />
        ) : (
          <>
            <div className="flex items-center justify-between">
              <span className="text-caption text-ink-600">
                {items.length}개
              </span>
              <label className="text-caption text-ink-600">
                <span className="sr-only">정렬</span>
                <select
                  value={sort}
                  onChange={(e) => setSort(e.target.value as FridgeSort)}
                  className="bg-transparent text-right"
                >
                  {(Object.keys(SORT_LABEL) as FridgeSort[]).map((key) => (
                    <option key={key} value={key}>
                      {SORT_LABEL[key]}
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <FridgeGroupList items={items} />
          </>
        )}
      </div>

      {/* 재료 추가: 홈(S-10) 입력 화면으로 */}
      <button
        type="button"
        onClick={() => router.push(ROUTES.home)}
        className="bg-primary text-body fixed right-[max(20px,calc(50vw-195px))] bottom-[calc(84px+env(safe-area-inset-bottom))] z-10 flex h-[52px] items-center gap-1.5 rounded-full pr-5 pl-4 font-semibold text-white shadow-lg"
      >
        <svg
          width="20"
          height="20"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          aria-hidden="true"
        >
          <path d="M12 5v14M5 12h14" />
        </svg>
        재료 추가
      </button>
    </>
  );
}
