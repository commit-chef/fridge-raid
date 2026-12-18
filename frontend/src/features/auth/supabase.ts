/**
 * 파일명 : supabase.ts
 * 설명   : Supabase 로그인 클라이언트 (S-01 로그인 전용 임시 위치)
 *          - 공용 lib/supabase.ts가 생기면 그쪽으로 바꾼다.
 *          - 키가 없을 때 빌드·테스트가 깨지지 않도록 처음 쓸 때 만든다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-18
 */
import { createClient, type SupabaseClient } from '@supabase/supabase-js';

let client: SupabaseClient | null = null;

export function getSupabase(): SupabaseClient {
  if (client) return client;

  const url = process.env.NEXT_PUBLIC_SUPABASE_URL;
  const anonKey = process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY;
  if (!url || !anonKey) {
    throw new Error(
      '.env.local에 NEXT_PUBLIC_SUPABASE_URL, NEXT_PUBLIC_SUPABASE_ANON_KEY를 넣어 주세요.',
    );
  }

  client = createClient(url, anonKey, {
    // 소셜 로그인 후 돌아온 주소의 code를 토큰으로 바꾼다
    auth: { flowType: 'pkce', detectSessionInUrl: true },
  });
  return client;
}
