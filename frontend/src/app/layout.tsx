/**
 * 파일명 : layout.tsx
 * 설명   : 모든 화면의 최상위 틀
 *          - 탭 제목·설명(메타데이터), 한국어 설정, 글꼴(Noto Sans KR), 화면 크기 설정
 *          - Providers: TanStack Query 등 전역 설정 (혜린 작성)
 *          - AppShell: 모바일 폭 틀과 하단 탭 (승주 작성)
 * 작성자 : 혜린 (Providers), 승주 (메타데이터·글꼴·AppShell)
 * 작성일 : 2026-12-19
 * 수정일 : 2026-12-21 AppShell 추가
 */
import type { Metadata, Viewport } from 'next';
import { Noto_Sans_KR } from 'next/font/google';
import './globals.css';
import Providers from './providers';
import { AppShell } from '@/components/layout/AppShell';

// 글꼴: 빌드할 때 파일을 받아 앱 안에 넣는다. (정적 빌드·Capacitor 앱에서도 그대로 나옴)
// variable로 만든 --font-noto-sans-kr를 globals.css의 --font-sans가 사용한다.
const notoSansKr = Noto_Sans_KR({
  variable: '--font-noto-sans-kr',
  subsets: ['latin'],
  weight: ['400', '500', '600', '700'],
  display: 'swap',
});

export const metadata: Metadata = {
  title: { default: '냉장고 털이', template: '%s | 냉장고 털이' },
  description: '냉장고 속 재료로 만들 수 있는 레시피를 추천해요',
};

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  viewportFit: 'cover', // 아이폰 노치·하단 바 영역까지 사용 (안전 영역 여백은 AppShell에서 처리)
  themeColor: '#ffffff',
};

export default function RootLayout({ children }: LayoutProps<'/'>) {
  return (
    <html lang="ko" className={`${notoSansKr.variable} h-full antialiased`}>
    <body className="flex min-h-full flex-col">
    <Providers>
      <AppShell>{children}</AppShell>
    </Providers>
    </body>
    </html>
  );
}
