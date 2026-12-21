/**
 * 파일명 : ListRow.tsx
 * 설명   : 목록 한 줄 (냉장고 재료, 장보기 항목, 설정)
 *          - left: 왼쪽 (체크박스, 아이콘)
 *          - right: 오른쪽 (D-day 배지, 수량, 화살표)
 *          - onClick을 넣으면 누를 수 있는 줄이 된다.
 *          사용 예) <ListRow title="계란" description="10개 · 냉장" right={<DdayBadge days={3} />} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-22
 */
import { cn } from '@/lib/utils/cn';

type ListRowProps = {
  title: React.ReactNode;
  description?: React.ReactNode;
  left?: React.ReactNode;
  right?: React.ReactNode;
  onClick?: () => void;
};

export function ListRow({ title, description, left, right, onClick }: ListRowProps) {
  const content = (
    <>
      {left && <div className="shrink-0">{left}</div>}
      <div className="flex min-w-0 flex-1 flex-col">
        <span className="truncate text-body text-ink-900">{title}</span>
        {description && <span className="truncate text-caption text-ink-600">{description}</span>}
      </div>
      {right && <div className="shrink-0">{right}</div>}
    </>
  );

  const className = 'flex min-h-14 w-full items-center gap-3 bg-surface px-5 py-3 text-left';

  return onClick ? (
    <button type="button" onClick={onClick} className={cn(className, 'active:bg-bg')}>
      {content}
    </button>
  ) : (
    <div className={className}>{content}</div>
  );
}
