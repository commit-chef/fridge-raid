/**
 * 파일명 : page.tsx (auth/callback)
 * 설명   : 소셜 로그인 후 돌아오는 화면
 *          - Supabase 세션을 확인하고 POST /api/me로 회원을 등록한다.
 *          - 처음(firstLogin true)이면 S-02 알림 권한 안내, 아니면 S-10 홈으로 간다.
 *            S-02 화면이 아직 없어서 지금은 둘 다 홈으로 보낸다. (TODO: S-02 주소 확정 후 변경)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
'use client';

import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useEffect, useRef } from 'react';
import { ApiError } from '@/features/auth/api';
import { useCompleteLogin } from '@/features/auth/hooks';

const HOME_PATH = '/';
const FIRST_LOGIN_PATH = '/'; // TODO: S-02 알림 권한 안내 주소

export default function AuthCallbackPage() {
  const router = useRouter();
  const { mutate, isError, error } = useCompleteLogin();
  const started = useRef(false);

  useEffect(() => {
    // 개발 모드에서 effect가 두 번 돌아도 한 번만 부른다
    if (started.current) return;
    started.current = true;
    mutate(undefined, {
      onSuccess: (me) =>
        router.replace(me.firstLogin ? FIRST_LOGIN_PATH : HOME_PATH),
    });
  }, [mutate, router]);

  if (isError) {
    const message =
      error instanceof ApiError
        ? error.message
        : '로그인을 마치지 못했어요. 다시 시도해 주세요.';
    return (
      <main className="flex min-h-screen flex-col items-center justify-center gap-4 px-6 text-center">
        <p role="alert" className="text-red-600">
          {message}
        </p>
        <Link href="/login/" className="font-semibold underline">
          로그인 화면으로
        </Link>
      </main>
    );
  }

  return (
    <main className="flex min-h-screen items-center justify-center">
      <p className="text-gray-500">로그인 중...</p>
    </main>
  );
}
