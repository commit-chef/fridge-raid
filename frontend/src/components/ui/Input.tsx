/**
 * 파일명 : Input.tsx
 * 설명   : 공통 입력칸과 여러 줄 입력칸 (라벨, 에러 문구 포함)
 *          - label을 주면 위에 이름표가 붙고, 눌렀을 때 입력칸에 포커스가 간다.
 *          - error를 주면 빨간 테두리와 아래 문구가 보인다. (백엔드 VALIDATION_ERROR의 reason을 그대로 넣으면 됨)
 *          사용 예) <Input label="재료 이름" value={name} onChange={...} error={errors.name} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
import { useId, type InputHTMLAttributes, type TextareaHTMLAttributes } from 'react';
import { cn } from '@/lib/utils/cn';

type FieldProps = { label?: string; error?: string };

const fieldClass =
  'w-full rounded-control bg-surface px-3.5 text-body text-ink-900 placeholder:text-ink-600 ' +
  'border-[1.5px] border-transparent outline-none focus:border-accent';

function FieldWrapper({ id, label, error, children }: FieldProps & { id: string; children: React.ReactNode }) {
  return (
    <div className="flex flex-col gap-1.5">
      {label && (
        <label htmlFor={id} className="text-caption font-semibold text-ink-900">
          {label}
        </label>
      )}
      {children}
      {error && (
        <p id={`${id}-error`} className="text-label text-danger-text">
          {error}
        </p>
      )}
    </div>
  );
}

export function Input({ label, error, className, id, ...props }: InputHTMLAttributes<HTMLInputElement> & FieldProps) {
  const autoId = useId();
  const inputId = id ?? autoId;
  return (
    <FieldWrapper id={inputId} label={label} error={error}>
      <input
        id={inputId}
        aria-invalid={!!error}
        aria-describedby={error ? `${inputId}-error` : undefined}
        className={cn(fieldClass, 'h-[52px]', error && 'border-danger', className)}
        {...props}
      />
    </FieldWrapper>
  );
}

export function TextArea({
                           label,
                           error,
                           className,
                           id,
                           ...props
                         }: TextareaHTMLAttributes<HTMLTextAreaElement> & FieldProps) {
  const autoId = useId();
  const inputId = id ?? autoId;
  return (
    <FieldWrapper id={inputId} label={label} error={error}>
      <textarea
        id={inputId}
        aria-invalid={!!error}
        aria-describedby={error ? `${inputId}-error` : undefined}
        className={cn(fieldClass, 'min-h-24 py-3', error && 'border-danger', className)}
        {...props}
      />
    </FieldWrapper>
  );
}
