'use client';

/**
 * 파일명 : Dialog.tsx
 * 설명   : 확인 창 (삭제 확인 등). 취소·확인 버튼 두 개
 *          - danger: 확인 버튼을 빨간색으로 (삭제처럼 되돌릴 수 없는 작업)
 *          사용 예)
 *            <ConfirmDialog open={open} onOpenChange={setOpen} title="재료를 삭제할까요?"
 *              description="삭제하면 되돌릴 수 없어요." confirmLabel="삭제" danger onConfirm={handleDelete} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-22
 */
import * as RadixDialog from '@radix-ui/react-dialog';
import { Button } from './Button';

type ConfirmDialogProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description?: string;
  confirmLabel?: string;
  cancelLabel?: string;
  danger?: boolean;
  loading?: boolean;
  onConfirm: () => void;
};

export function ConfirmDialog({
                                open,
                                onOpenChange,
                                title,
                                description,
                                confirmLabel = '확인',
                                cancelLabel = '취소',
                                danger = false,
                                loading = false,
                                onConfirm,
                              }: ConfirmDialogProps) {
  return (
    <RadixDialog.Root open={open} onOpenChange={onOpenChange}>
      <RadixDialog.Portal>
        <RadixDialog.Overlay className="fixed inset-0 z-40 bg-black/40" />
        <RadixDialog.Content className="fixed left-1/2 top-1/2 z-50 w-[calc(100%-48px)] max-w-[340px] -translate-x-1/2 -translate-y-1/2 rounded-card bg-surface p-5 outline-none">
          <RadixDialog.Title className="text-title-3">{title}</RadixDialog.Title>
          {description ? (
            <RadixDialog.Description className="mt-2 text-body text-ink-600">{description}</RadixDialog.Description>
          ) : (
            <RadixDialog.Description className="sr-only">{title}</RadixDialog.Description>
          )}
          <div className="mt-5 flex gap-2">
            <RadixDialog.Close asChild>
              <Button variant="secondary" size="sm">
                {cancelLabel}
              </Button>
            </RadixDialog.Close>
            <Button variant={danger ? 'danger' : 'primary'} size="sm" loading={loading} onClick={onConfirm}>
              {confirmLabel}
            </Button>
          </div>
        </RadixDialog.Content>
      </RadixDialog.Portal>
    </RadixDialog.Root>
  );
}
