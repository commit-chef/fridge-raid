/**
 * 파일명 : not-found.tsx
 * 설명   : 없는 주소로 들어왔을 때 화면
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import Link from 'next/link';
import { ROUTES } from '@/lib/routes';

export default function NotFound() {
  return (
    <div className="flex flex-1 flex-col items-center justify-center gap-3 p-5 text-center">
      <p className="text-title-2">페이지를 찾을 수 없어요</p>
      <p className="text-body text-ink-600">주소가 바뀌었거나 없는 화면이에요.</p>
      <Link href={ROUTES.home} className="mt-2 rounded-control bg-primary px-5 py-3 text-body font-semibold text-white">
        홈으로 가기
      </Link>
    </div>
  );
}
