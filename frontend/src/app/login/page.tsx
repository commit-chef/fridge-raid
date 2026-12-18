/**
 * 파일명 : page.tsx (login)
 * 설명   : S-01 로그인 화면
 *          - 카카오·Google·Apple 버튼은 같은 크기로, 스크롤 없이 보이게 둔다. (iOS 심사 4.8)
 *          - 회원 입력 단계는 없다. 로그인 후 /auth/callback에서 POST /api/me를 부른다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
'use client';

import type { SocialProvider } from '@/features/auth/api';
import { useSocialLogin } from '@/features/auth/hooks';

const PROVIDERS: { id: SocialProvider; label: string; className: string }[] = [
  {
    id: 'kakao',
    label: '카카오로 시작하기',
    className: 'bg-[#FEE500] text-black/85',
  },
  {
    id: 'google',
    label: 'Google로 시작하기',
    className: 'border border-gray-300 bg-white text-gray-800',
  },
  { id: 'apple', label: 'Apple로 시작하기', className: 'bg-black text-white' },
];

export default function LoginPage() {
  const login = useSocialLogin();

  return (
    <main className="flex min-h-screen flex-col items-center justify-between px-6 py-12">
      <section className="flex flex-1 flex-col items-center justify-center gap-3 text-center">
        <h1 className="text-3xl font-bold">냉장고 털이</h1>
        <p className="text-lg font-semibold">남은 재료로 오늘 뭐 먹지?</p>
        <p className="text-gray-500">재료만 넣으면 레시피를 추천해 드려요.</p>
      </section>

      <section className="flex w-full max-w-sm flex-col gap-3">
        {PROVIDERS.map((p) => (
          <button
            key={p.id}
            type="button"
            disabled={login.isPending}
            onClick={() => login.mutate(p.id)}
            className={`h-12 w-full rounded-xl font-semibold disabled:opacity-50 ${p.className}`}
          >
            {p.label}
          </button>
        ))}
        {login.isError && (
          <p role="alert" className="text-center text-sm text-red-600">
            로그인을 시작하지 못했어요. 잠시 후 다시 시도해 주세요.
          </p>
        )}
        <p className="mt-2 text-center text-xs text-gray-400">
          시작하면 개인정보처리방침에 동의한 것으로 봐요
        </p>
      </section>
    </main>
  );
}
