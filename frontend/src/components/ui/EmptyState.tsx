/**
 * 파일명 : EmptyState.tsx
 * 설명   : 목록이 비었을 때 가운데 안내 (빈 냉장고, 빈 장보기, 빈 알림함)
 *          - action: 아래 버튼 자리 (Button을 넣는다)
 *          사용 예) <EmptyState title="냉장고가 비어 있어요" description="..." action={<Button>재료 넣으러 가기</Button>} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
type EmptyStateProps = {
  title: string;
  description?: string;
  action?: React.ReactNode;
};

export function EmptyState({ title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-3 p-6 text-center">
      <p className="text-title-3 text-ink-900">{title}</p>
      {description && <p className="text-body text-ink-600">{description}</p>}
      {action && <div className="mt-2 flex w-56 flex-col gap-2">{action}</div>}
    </div>
  );
}
