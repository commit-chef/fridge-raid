/**
 * 파일명 : FridgeGroupList.tsx
 * 설명   : 내 냉장고 목록. 보관 위치(냉장·냉동·실온)별 카드로 묶고, 줄마다 수량과 D-day 배지를 보여 준다.
 *          - D-day는 서버 daysLeft 대신 daysUntil(expiresAt)로 계산한다 (서울 시간 기준 규칙)
 *          - 추정 기한은 "약 D-4"
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { DdayBadge } from '@/components/ui/DdayBadge';
import { ListRow } from '@/components/ui/ListRow';
import { daysUntil } from '@/lib/utils/date';
import type { FridgeItem } from '../types';
import { formatQuantity, groupByStorage } from '../utils';

export function FridgeGroupList({ items }: { items: FridgeItem[] }) {
  return (
    <div className="flex flex-col gap-4">
      {groupByStorage(items).map((group) => (
        <section
          key={group.storage}
          aria-label={group.label}
          className="flex flex-col gap-2"
        >
          <h2 className="text-label text-ink-600">{group.label}</h2>
          <ul className="divide-line rounded-card bg-surface divide-y overflow-hidden">
            {group.items.map((item) => (
              <li key={item.id}>
                <ListRow
                  title={item.name}
                  right={
                    <span className="flex items-center gap-3">
                      <span className="text-caption text-ink-600">
                        {formatQuantity(item.quantity, item.unit)}
                      </span>
                      {item.expiresAt && (
                        <DdayBadge
                          days={daysUntil(item.expiresAt)}
                          estimated={item.isExpiryEstimated}
                        />
                      )}
                    </span>
                  }
                />
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  );
}
