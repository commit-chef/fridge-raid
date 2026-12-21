/**
 * 파일명 : IngredientTag.tsx
 * 설명   : 고른 재료 칩 (홈 B안 하단 트레이)
 *          - 냉장고에 있는 재료: 이름 + D-day 배지
 *          - 새 재료(냉장고에 없음): 이름 + "새 재료" 테두리 배지
 *          - onRemove: x 버튼으로 빼기
 *          사용 예) <IngredientTag name="계란" days={2} onRemove={() => remove('계란')} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { DdayBadge } from './DdayBadge';

type IngredientTagProps = {
  name: string;
  days?: number | null;
  isNew?: boolean;
  onRemove?: () => void;
};

export function IngredientTag({ name, days, isNew = false, onRemove }: IngredientTagProps) {
  return (
    <span className="inline-flex h-9 shrink-0 items-center gap-1.5 rounded-full border border-line bg-surface pl-3 pr-1 text-body text-ink-900">
      {name}
      {isNew ? (
        <span className="inline-flex h-5 items-center rounded-full border border-primary px-1.5 text-label text-primary">
          새 재료
        </span>
      ) : (
        days != null && <DdayBadge days={days} />
      )}
      {onRemove ? (
        <button
          type="button"
          aria-label={`${name} 빼기`}
          onClick={onRemove}
          className="flex size-7 items-center justify-center text-ink-400"
        >
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
            <path d="M6 6l12 12M18 6L6 18" />
          </svg>
        </button>
      ) : (
        <span className="w-2" />
      )}
    </span>
  );
}
