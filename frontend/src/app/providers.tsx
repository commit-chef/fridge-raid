'use client';

/**
 * 파일명 : providers.tsx
 * 설명   : 앱 전체에 필요한 전역 설정을 감싸는 곳
 *          - TanStack Query: 서버 데이터 캐시 (혜린)
 *          - Toaster: 토스트 알림이 뜨는 자리 (승주)
 * 작성자 : 혜린, 승주
 * 작성일 : 2026-12-19
 */
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { useState, type ReactNode } from 'react';
import { Toaster } from 'sonner';

export default function Providers({ children }: { children: ReactNode }) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } },
      }),
  );

  return (
    <QueryClientProvider client={queryClient}>
      {children}
      {/* 토스트: 하단 탭(64px) 위에 뜨게 offset 80 */}
      <Toaster
        position="bottom-center"
        offset={80}
        toastOptions={{
          style: { background: '#191f28', color: '#ffffff', borderRadius: '12px', fontSize: '13px' },
        }}
      />
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  );
}
