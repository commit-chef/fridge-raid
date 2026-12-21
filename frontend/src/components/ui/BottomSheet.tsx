'use client';

/**
 * 파일명 : BottomSheet.tsx
 * 설명   : 아래에서 올라오는 시트 (S-13 새 재료, S-14 냉장고에서 고르기, S-31 편집, S-41 장보기 추가)
 *          - 위 손잡이를 끌어내리거나 바깥을 누르면 닫힌다.
 *          - footer: 시트 아래 고정 버튼 자리 (저장, 추가 등)
 *          사용 예)
 *            const [open, setOpen] = useState(false);
 *            <BottomSheet open={open} onOpenChange={setOpen} title="재료 추가" footer={<Button>추가</Button>}>
 *              ...내용
 *            </BottomSheet>
 * 작성자 : 김승주
 * 작성일 : 2026-12-22
 */
import { Drawer } from 'vaul';

type BottomSheetProps = {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  title: string;
  description?: string;
  children: React.ReactNode;
  footer?: React.ReactNode;
};

export function BottomSheet({ open, onOpenChange, title, description, children, footer }: BottomSheetProps) {
  return (
    <Drawer.Root open={open} onOpenChange={onOpenChange}>
      <Drawer.Portal>
        <Drawer.Overlay className="fixed inset-0 z-40 bg-black/40" />
        <Drawer.Content className="fixed inset-x-0 bottom-0 z-50 mx-auto flex max-h-[90dvh] w-full max-w-[430px] flex-col rounded-t-sheet bg-surface outline-none">
          <Drawer.Handle className="mt-3 !h-1 !w-10 !bg-line" />
          <div className="px-5 pb-2 pt-4">
            <Drawer.Title className="text-title-3">{title}</Drawer.Title>
            {description ? (
              <Drawer.Description className="mt-1 text-caption text-ink-600">{description}</Drawer.Description>
            ) : (
              <Drawer.Description className="sr-only">{title}</Drawer.Description>
            )}
          </div>
          <div className="flex-1 overflow-y-auto px-5 py-2">{children}</div>
          {footer && <div className="px-5 pb-[calc(16px+env(safe-area-inset-bottom))] pt-3">{footer}</div>}
        </Drawer.Content>
      </Drawer.Portal>
    </Drawer.Root>
  );
}
