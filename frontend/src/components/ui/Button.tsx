/**
 * 파일명 : Button.tsx
 * 설명   : 공통 버튼 (디자인 시스템 · 세이지 그린)
 *          - variant: primary(주 버튼), secondary(흰 버튼), ghost(글자만), danger(삭제)
 *          - size: md(52px, 화면 하단 주 버튼), sm(44px, 카드·시트 안)
 *          - loading이면 누를 수 없고 "처리 중…"을 보여 준다. (중복 요청 방지)
 *          사용 예) <Button onClick={save}>저장</Button>
 *                  <Button variant="secondary" size="sm" fullWidth={false}>취소</Button>
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
import type { ButtonHTMLAttributes } from 'react';
import { cn } from '@/lib/utils/cn';

type Variant = 'primary' | 'secondary' | 'ghost' | 'danger';
type Size = 'md' | 'sm';

type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: Variant;
  size?: Size;
  fullWidth?: boolean;
  loading?: boolean;
};

const variantClass: Record<Variant, string> = {
  primary: 'bg-primary text-white',
  secondary: 'bg-surface text-ink-900 shadow-[inset_0_0_0_1px_var(--color-line)]',
  ghost: 'bg-transparent text-ink-600',
  danger: 'bg-transparent text-danger-text',
};

const sizeClass: Record<Size, string> = {
  md: 'h-[52px] px-4 text-title-3',
  sm: 'h-11 px-4 text-body font-medium',
};

export function Button({
                         variant = 'primary',
                         size = 'md',
                         fullWidth = true,
                         loading = false,
                         disabled,
                         className,
                         children,
                         type = 'button',
                         ...props
                       }: ButtonProps) {
  return (
    <button
      type={type}
      disabled={disabled || loading}
      aria-busy={loading}
      className={cn(
        'inline-flex items-center justify-center gap-1.5 rounded-control transition-opacity',
        'active:opacity-80 disabled:cursor-not-allowed disabled:opacity-40',
        variantClass[variant],
        sizeClass[size],
        fullWidth && 'w-full',
        className,
      )}
      {...props}
    >
      {loading ? '처리 중…' : children}
    </button>
  );
}
