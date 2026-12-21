'use client';

/**
 * 파일명 : BottomTab.tsx
 * 설명   : 하단 탭 5개. 지금 화면의 탭은 초록색으로 표시한다.
 *          - 아이폰 하단 홈 막대에 가리지 않게 safe-area 만큼 아래 여백을 준다
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { ROUTES, normalizePath } from '@/lib/routes';
import { cn } from '@/lib/utils/cn';

const TABS = [
  { href: ROUTES.home, label: '홈', icon: 'M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6h-6v6H4a1 1 0 0 1-1-1z' },
  { href: ROUTES.fridge, label: '내 냉장고', icon: 'M6 3h12a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1zM5 10h14M9 6v2M9 13v3' },
  { href: ROUTES.shopping, label: '장보기', icon: 'M3 4h2l2.4 11h10.2L20 7H6.2M9 20h.01M17 20h.01' },
  { href: ROUTES.favorites, label: '즐겨찾기', icon: 'M12 20s-7-4.4-7-10a4 4 0 0 1 7-2.6A4 4 0 0 1 19 10c0 5.6-7 10-7 10z' },
  { href: ROUTES.history, label: '기록', icon: 'M5 4h14v16H5zM9 8h6M9 12h6M9 16h3' },
];

export function BottomTab() {
  const pathname = normalizePath(usePathname());

  return (
    <nav className="fixed bottom-0 left-1/2 z-20 w-full max-w-[430px] -translate-x-1/2 border-t border-line bg-surface pb-[env(safe-area-inset-bottom)]">
      <ul className="flex h-16">
        {TABS.map((tab) => {
          const active = pathname === tab.href;
          return (
            <li key={tab.href} className="flex-1">
              <Link
                href={tab.href}
                aria-current={active ? 'page' : undefined}
                className={cn(
                  'flex h-full flex-col items-center justify-center gap-1 text-label',
                  active ? 'text-primary' : 'text-ink-400',
                )}
              >
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                  <path d={tab.icon} />
                </svg>
                {tab.label}
              </Link>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
