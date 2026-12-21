'use client';

/**
 * 파일명 : providers.tsx
 * 설명   : 앱 전체에 필요한 전역 설정을 감싸는 곳
 *          - TanStack Query: 서버 데이터 캐시 (혜린)
 *          - Toaster: 토스트 알림이 뜨는 자리 (승주)
 *          - 재시도: 4xx는 다시 해도 같은 결과라 재시도하지 않는다. 5xx·네트워크 오류만 1번
 *          - 전역 에러: 모든 조회·저장 실패를 여기서 한 번에 에러 토스트로 보여 준다.
 *            화면에서 따로 처리하고 싶으면 useQuery/useMutation에 meta: { silent: true }를 넣는다.
 * 작성자 : 혜린, 승주
 * 작성일 : 2026-12-19
 * 수정일 : 2026-12-21 재시도 규칙, 전역 에러 토스트 (승주)
 */
import {
    MutationCache,
    QueryCache,
    QueryClient,
    QueryClientProvider,
} from '@tanstack/react-query';
import { ReactQueryDevtools } from '@tanstack/react-query-devtools';
import { useState, type ReactNode } from 'react';
import { Toaster, toast } from 'sonner';
import { ApiError } from '@/lib/api/api-error';
import { getErrorMessage } from '@/lib/messages';

/** 에러 토스트를 띄운다. meta.silent가 있으면 화면에서 직접 처리하므로 띄우지 않는다 */
function showError(error: unknown, meta?: Record<string, unknown>) {
    if (meta?.silent) return;
    toast.error(getErrorMessage(error));
}

export default function Providers({ children }: { children: ReactNode }) {
    const [queryClient] = useState(
        () =>
            new QueryClient({
                queryCache: new QueryCache({
                    onError: (error, query) => showError(error, query.meta),
                }),
                mutationCache: new MutationCache({
                    onError: (error, _variables, _context, mutation) => showError(error, mutation.meta),
                }),
                defaultOptions: {
                    queries: {
                        retry: (failureCount, error) => {
                            if (error instanceof ApiError && error.status >= 400 && error.status < 500) {
                                return false;
                            }
                            return failureCount < 1;
                        },
                        refetchOnWindowFocus: false,
                    },
                },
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
