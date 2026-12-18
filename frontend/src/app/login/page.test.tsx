/**
 * 파일명 : page.test.tsx (login)
 * 설명   : S-01 로그인 화면 테스트 (Supabase는 가짜로 대체)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import LoginPage from './page';

const signInWithProvider = vi.fn();
vi.mock('@/features/auth/api', () => ({
  signInWithProvider: (p: string) => signInWithProvider(p),
}));

afterEach(() => {
  vi.clearAllMocks();
  document.body.innerHTML = '';
});

function renderPage() {
  render(
    <QueryClientProvider client={new QueryClient()}>
      <LoginPage />
    </QueryClientProvider>,
  );
}

test('소셜 로그인 버튼 3개가 보인다', () => {
  renderPage();
  expect(
    screen.getByRole('button', { name: '카카오로 시작하기' }),
  ).toBeDefined();
  expect(
    screen.getByRole('button', { name: 'Google로 시작하기' }),
  ).toBeDefined();
  expect(
    screen.getByRole('button', { name: 'Apple로 시작하기' }),
  ).toBeDefined();
});

test('카카오 버튼을 누르면 kakao로 로그인을 시작한다', async () => {
  signInWithProvider.mockResolvedValue(undefined);
  renderPage();
  fireEvent.click(screen.getByRole('button', { name: '카카오로 시작하기' }));
  await waitFor(() => expect(signInWithProvider).toHaveBeenCalledWith('kakao'));
});

test('로그인 시작에 실패하면 안내 문구가 보인다', async () => {
  signInWithProvider.mockRejectedValue(new Error('fail'));
  renderPage();
  fireEvent.click(screen.getByRole('button', { name: 'Google로 시작하기' }));
  expect(await screen.findByRole('alert')).toBeDefined();
});
