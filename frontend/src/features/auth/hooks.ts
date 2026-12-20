/**
 * 파일명 : hooks.ts
 * 설명   : 로그인 화면에서 쓰는 Query 훅
 *          - useSocialLogin: 소셜 로그인 버튼
 *          - useCompleteLogin: 로그인 후 돌아왔을 때 세션 확인 → POST /api/me
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { useMutation } from '@tanstack/react-query';
import {
  registerMe,
  signInWithProvider,
  type RegisterMeResponse,
  type SocialProvider,
} from './api';
import { getSupabase } from './supabase';

export function useSocialLogin() {
  return useMutation({
    mutationFn: (provider: SocialProvider) => signInWithProvider(provider),
  });
}

export async function completeLogin(): Promise<RegisterMeResponse> {
  // 돌아온 주소의 code를 Supabase가 토큰으로 바꾼 뒤 세션을 돌려준다
  const { data, error } = await getSupabase().auth.getSession();
  if (error) throw error;
  if (!data.session) throw new Error('로그인 정보가 없어요.');
  // 토큰은 api.ts에서 등록한 setTokenProvider가 붙여 준다
  return registerMe();
}

export function useCompleteLogin() {
  return useMutation({ mutationFn: completeLogin });
}
