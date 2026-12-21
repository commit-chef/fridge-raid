'use client';

/**
 * 파일명 : Header.tsx
 * 설명   : 화면 위 제목줄
 *          - showBack: 뒤로가기 버튼 (상세·편집 화면)
 *          - right: 오른쪽 버튼 자리 (편집, 알림 등)
 *          사용 예) <Header title="내 냉장고" right={<button>편집</button>} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { useRouter } from 'next/navigation';

type HeaderProps = {
  title?: string;
  showBack?: boolean;
  right?: React.ReactNode;
};

export function Header({ title, showBack = false, right }: HeaderProps) {
  const router = useRouter();

  return (
    <header className="sticky top-0 z-10 flex h-14 items-center gap-1 bg-surface px-2 pt-[env(safe-area-inset-top)]">
      {showBack && (
        <button
          type="button"
          aria-label="뒤로 가기"
          onClick={() => router.back()}
          className="flex size-10 items-center justify-center rounded-control text-ink-900"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M15 18l-6-6 6-6" />
          </svg>
        </button>
      )}
      <h1 className={showBack ? 'flex-1 text-title-3' : 'flex-1 px-3 text-title-3'}>{title}</h1>
      {right && <div className="flex items-center gap-1 pr-1">{right}</div>}
    </header>
  );
}
