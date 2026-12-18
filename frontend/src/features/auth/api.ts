/**
 * 파일명 : api.ts
 * 설명   : 로그인 관련 API 호출
 *          - signInWithProvider: Supabase 소셜 로그인 화면으로 이동
 *          - registerMe: 로그인 직후 POST /api/me (처음이면 201 firstLogin true, 아니면 200 false)
 *          - 공용 lib/api-client.ts가 생기면 fetch 부분을 그쪽으로 바꾼다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { getSupabase } from './supabase';

export type SocialProvider = 'kakao' | 'google' | 'apple';

export type RegisterMeResponse = {
  id: string;
  nickname: string;
  email: string | null;
  provider: 'KAKAO' | 'GOOGLE' | 'APPLE';
  firstLogin: boolean;
};

/** API·에러 공통 규칙(M0)의 에러 응답 */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
  ) {
    super(message);
  }
}

export async function signInWithProvider(provider: SocialProvider) {
  const { error } = await getSupabase().auth.signInWithOAuth({
    provider,
    options: { redirectTo: `${window.location.origin}/auth/callback/` },
  });
  if (error) throw error;
}

export async function registerMe(
  accessToken: string,
): Promise<RegisterMeResponse> {
  const res = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/api/me`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new ApiError(
      res.status,
      body?.error?.code ?? 'UNKNOWN',
      body?.error?.message ?? '잠시 후 다시 시도해 주세요.',
    );
  }
  return res.json();
}
