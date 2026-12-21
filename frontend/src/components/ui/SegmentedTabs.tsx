'use client';

/**
 * 파일명 : SegmentedTabs.tsx
 * 설명   : 회색 바탕에 흰 칸이 움직이는 2~3칸 탭 (보관 중 / 지난 재료, 살 것 / 산 것)
 *          - count를 넣으면 이름 옆에 숫자를 붙인다 ("보관 중 12")
 *          사용 예) <SegmentedTabs value={tab} onChange={setTab} options={[{ value: 'a', label: '보관 중', count: 12 }]} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { cn } from '@/lib/utils/cn';

type Option<T extends string> = { value: T; label: string; count?: number };

type SegmentedTabsProps<T extends string> = {
  value: T;
  onChange: (value: T) => void;
  options: Option<T>[];
  ariaLabel?: string;
};

export function SegmentedTabs<T extends string>({
  value,
  onChange,
  options,
  ariaLabel,
}: SegmentedTabsProps<T>) {
  return (
    <div
      role="tablist"
      aria-label={ariaLabel}
      className="rounded-control bg-line grid auto-cols-fr grid-flow-col p-1"
    >
      {options.map((option) => {
        const selected = option.value === value;
        return (
          <button
            key={option.value}
            type="button"
            role="tab"
            aria-selected={selected}
            onClick={() => onChange(option.value)}
            className={cn(
              'text-body h-10 rounded-lg',
              selected
                ? 'bg-surface text-ink-900 font-semibold'
                : 'text-ink-600 font-medium',
            )}
          >
            {option.label}
            {option.count !== undefined && ` ${option.count}`}
          </button>
        );
      })}
    </div>
  );
}
