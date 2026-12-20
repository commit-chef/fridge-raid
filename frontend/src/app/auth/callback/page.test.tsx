/**
 * 파일명 : page.test.tsx (auth/callback)
 * 설명   : 로그인 후 돌아오는 화면 테스트 (Supabase·백엔드는 가짜로 대체)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import { ApiError } from '@/lib/api/api-error';
import AuthCallbackPage from './page';

const replace = vi.fn();
vi.mock('next/navigation', () => ({ useRouter: () => ({ replace }) }));

const completeLogin = vi.fn();
vi.mock('@/features/auth/hooks', async () => {
  const { useMutation } = await import('@tanstack/react-query');
  return {
    useCompleteLogin: () => useMutation({ mutationFn: () => completeLogin() }),
  };
});

afterEach(() => {
  vi.clearAllMocks();
  document.body.innerHTML = '';
});

function renderPage() {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <AuthCallbackPage />
    </QueryClientProvider>,
  );
}

test('회원 등록이 끝나면 홈으로 이동한다', async () => {
  completeLogin.mockResolvedValue({ firstLogin: false });
  renderPage();
  await waitFor(() => expect(replace).toHaveBeenCalledWith('/'));
  expect(completeLogin).toHaveBeenCalledTimes(1);
});

test('탈퇴한 계정이면 서버 메시지를 보여 준다', async () => {
  completeLogin.mockRejectedValue(
    new ApiError(401, 'AUTH_WITHDRAWN_USER', '탈퇴한 계정이에요.'),
  );
  renderPage();
  expect((await screen.findByRole('alert')).textContent).toBe(
    '탈퇴한 계정이에요.',
  );
  expect(replace).not.toHaveBeenCalled();
});
