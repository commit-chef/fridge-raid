/**
 * 파일명 : Chip.tsx
 * 설명   : 동그란 선택 칩 (자주 쓰는 재료, 분류 필터, 단위 고르기)
 *          - selected: 고른 상태면 초록
 *          - onRemove: 넣으면 오른쪽에 x 버튼 (고른 재료 지우기)
 * 작성자 : 김승주
 * 작성일 : 2026-12-22
 */
import { cn } from '@/lib/utils/cn';

type ChipProps = {
  children: React.ReactNode;
  selected?: boolean;
  onClick?: () => void;
  onRemove?: () => void;
};

export function Chip({ children, selected = false, onClick, onRemove }: ChipProps) {
  return (
    <span
      className={cn(
        'inline-flex h-9 items-center gap-1 rounded-full border text-body',
        selected ? 'border-primary bg-primary-50 text-primary' : 'border-line bg-surface text-ink-900',
      )}
    >
      <button type="button" aria-pressed={selected} onClick={onClick} className={cn('h-full', onRemove ? 'pl-3' : 'px-3')}>
        {children}
      </button>
      {onRemove && (
        <button
          type="button"
          aria-label={`${typeof children === 'string' ? children : ''} 빼기`}
          onClick={onRemove}
          className="flex h-full items-center pl-0.5 pr-2.5 text-ink-400"
        >
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
            <path d="M6 6l12 12M18 6L6 18" />
          </svg>
        </button>
      )}
    </span>
  );
}
