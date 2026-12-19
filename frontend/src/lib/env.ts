/**
 * 파일명 : env.ts
 * 설명   : 환경변수를 한 곳에서 읽는다.
 *          - 값이 없으면 바로 에러를 내서, "undefined/api/..."로 요청이 가는 일을 막는다.
 *          - NEXT_PUBLIC_ 변수는 빌드할 때 코드에 박히므로 process.env.이름을 그대로 적어야 한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
function required(name: string, value: string | undefined): string {
  if (!value) {
    throw new Error(`환경변수 ${name}가 없어요. frontend/.env.local을 확인해 주세요.`);
  }
  return value;
}

export const env = {
  apiUrl: required('NEXT_PUBLIC_API_URL', process.env.NEXT_PUBLIC_API_URL),
};
