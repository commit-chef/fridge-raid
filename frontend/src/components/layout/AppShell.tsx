'use client';

/**
 * 파일명 : AppShell.tsx
 * 설명   : 모든 화면의 바깥 틀
 *          - 모바일 폭(최대 430px)으로 가운데 정렬
 *          - 탭 화면이면 하단 탭을 보여 주고, 내용이 탭에 가리지 않게 아래 여백을 준다
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { usePathname } from 'next/navigation';
import { BottomTab } from './BottomTab';
import { TAB_ROUTES, normalizePath } from '@/lib/routes';
import { cn } from '@/lib/utils/cn';

export function AppShell({ children }: { children: React.ReactNode }) {
  const pathname = normalizePath(usePathname());
  const showTab = TAB_ROUTES.includes(pathname);

  return (
    <div className="mx-auto flex min-h-dvh w-full max-w-[430px] flex-col bg-bg">
      <main
        className={cn(
          'flex flex-1 flex-col',
          showTab && 'pb-[calc(64px+env(safe-area-inset-bottom))]',
        )}
      >
        {children}
      </main>
      {showTab && <BottomTab />}
    </div>
  );
}
