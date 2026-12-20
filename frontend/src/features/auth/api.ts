/**
 * 파일명 : api.ts
 * 설명   : 로그인 관련 API 호출
 *          - signInWithProvider: Supabase 소셜 로그인 화면으로 이동
 *          - registerMe: 로그인 직후 POST /api/me (처음이면 201 firstLogin true, 아니면 200 false)
 *          - API 호출은 공통 api(lib/api/client.ts)를 쓰고, 토큰은 setTokenProvider로 한 번 등록한다.
 *            (2026-12-20 전혜린, 임시 fetch·ApiError를 승주 공통 코드로 교체)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { api, setTokenProvider } from '@/lib/api/client';
import { getSupabase } from './supabase';

export type SocialProvider = 'kakao' | 'google' | 'apple';

export type RegisterMeResponse = {
  id: string;
  nickname: string;
  email: string | null;
  provider: 'KAKAO' | 'GOOGLE' | 'APPLE';
  firstLogin: boolean;
};

/** Supabase 세션의 access token. 로그인 전이면 null */
async function getAccessToken(): Promise<string | null> {
  const { data } = await getSupabase().auth.getSession();
  return data.session?.access_token ?? null;
}

// 모든 api 호출에 Authorization: Bearer 토큰이 붙도록 등록한다
// TODO: 로그인 화면 밖에서도 쓰이도록 앱 시작 지점(providers 등)으로 옮길지 승주와 정하기
setTokenProvider(getAccessToken);

export async function signInWithProvider(provider: SocialProvider) {
  const { error } = await getSupabase().auth.signInWithOAuth({
    provider,
    options: { redirectTo: `${window.location.origin}/auth/callback/` },
  });
  if (error) throw error;
}

export function registerMe(): Promise<RegisterMeResponse> {
  return api.post<RegisterMeResponse>('/api/me');
}
