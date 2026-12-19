/**
 * 파일명 : client.ts
 * 설명   : 모든 API 호출이 지나가는 공통 통로
 *          - 주소: env.apiUrl을 앞에 붙인다.
 *          - 토큰: setTokenProvider로 등록한 함수가 주는 토큰을 Authorization 헤더에 붙인다. (로그인 연동 때 등록)
 *          - 실패: 응답이 2xx가 아니면 ApiError로 바꿔 던진다. 서버에 닿지 못하면 NETWORK_ERROR
 *          - traceId: 응답 헤더 X-Trace-Id를 에러에 담아, 문의가 오면 서버 로그를 찾을 수 있게 한다.
 *          사용 예)
 *            const units = await api.get<CodeResponse[]>('/api/codes', { group: 'UNIT' });
 *            await api.post('/api/fridge/ingredients', { name: '계란' });
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
import { env } from '@/lib/env';
import { ApiError, type ErrorBody } from './api-error';

type Query = Record<string, string | number | boolean | undefined | null>;
type TokenProvider = () => Promise<string | null> | string | null;

let tokenProvider: TokenProvider = () => null;

/** 로그인 기능에서 토큰을 꺼내는 방법을 등록한다 */
export function setTokenProvider(provider: TokenProvider) {
  tokenProvider = provider;
}

function buildUrl(path: string, query?: Query): string {
  const url = new URL(path, env.apiUrl);
  if (query) {
    Object.entries(query).forEach(([key, value]) => {
      if (value !== undefined && value !== null) url.searchParams.set(key, String(value));
    });
  }
  return url.toString();
}

async function request<T>(
  method: string,
  path: string,
  options: { query?: Query; body?: unknown } = {},
): Promise<T> {
  const headers: Record<string, string> = { Accept: 'application/json' };
  const isForm = options.body instanceof FormData;
  if (options.body !== undefined && !isForm) headers['Content-Type'] = 'application/json';

  const token = await tokenProvider();
  if (token) headers.Authorization = `Bearer ${token}`;

  let res: Response;
  try {
    res = await fetch(buildUrl(path, options.query), {
      method,
      headers,
      body:
        options.body === undefined
          ? undefined
          : isForm
            ? (options.body as FormData)
            : JSON.stringify(options.body),
    });
  } catch {
    throw new ApiError(0, 'NETWORK_ERROR', '');
  }

  const traceId = res.headers.get('X-Trace-Id');

  if (!res.ok) {
    try {
      const body = (await res.json()) as ErrorBody;
      const e = body.error;
      throw new ApiError(res.status, e.code, e.message, e.details, e.traceId ?? traceId);
    } catch (err) {
      if (err instanceof ApiError) throw err;
      throw new ApiError(res.status, 'UNKNOWN', '', null, traceId);
    }
  }

  if (res.status === 204) return undefined as T;
  return (await res.json()) as T;
}

export const api = {
  get: <T>(path: string, query?: Query) => request<T>('GET', path, { query }),
  post: <T>(path: string, body?: unknown) => request<T>('POST', path, { body }),
  put: <T>(path: string, body?: unknown) => request<T>('PUT', path, { body }),
  patch: <T>(path: string, body?: unknown) => request<T>('PATCH', path, { body }),
  delete: <T>(path: string) => request<T>('DELETE', path),
};
