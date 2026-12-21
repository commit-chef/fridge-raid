/**
 * 파일명 : Checkbox.tsx
 * 설명   : 체크박스 (장보기 산 것 표시, 냉장고 편집에서 여러 개 고르기)
 *          - 실제 input을 숨기고 모양만 그린다. 그래서 키보드·화면 읽기도 그대로 동작한다.
 *          사용 예) <Checkbox checked={done} onCheckedChange={setDone} label="우유" />
 * 작성자 : 김승주
 * 작성일 : 2026-12-22
 */
import { useId } from 'react';
import { cn } from '@/lib/utils/cn';

type CheckboxProps = {
  checked: boolean;
  onCheckedChange: (checked: boolean) => void;
  label?: string;
  disabled?: boolean;
};

export function Checkbox({ checked, onCheckedChange, label, disabled = false }: CheckboxProps) {
  const id = useId();

  return (
    <label htmlFor={id} className={cn('inline-flex items-center gap-2', disabled ? 'opacity-40' : 'cursor-pointer')}>
      <input
        id={id}
        type="checkbox"
        checked={checked}
        disabled={disabled}
        onChange={(e) => onCheckedChange(e.target.checked)}
        className="peer sr-only"
        aria-label={label ? undefined : '선택'}
      />
      <span
        className={cn(
          'flex size-6 items-center justify-center rounded-md border-2 peer-focus-visible:ring-2 peer-focus-visible:ring-primary/40',
          checked ? 'border-primary bg-primary text-white' : 'border-ink-400 bg-surface text-transparent',
        )}
      >
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round">
          <path d="M5 12l5 5 9-10" />
        </svg>
      </span>
      {label && <span className="text-body text-ink-900">{label}</span>}
    </label>
  );
}
