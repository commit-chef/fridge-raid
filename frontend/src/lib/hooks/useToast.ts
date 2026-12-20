/**
 * 파일명 : useToast.ts
 * 설명   : 토스트 알림 호출 (sonner 라이브러리를 감싼 것)
 *          - 라이브러리를 직접 부르지 않고 이걸 거치게 해서, 나중에 라이브러리를 바꿔도 화면 코드는 안 바뀐다.
 *          사용 예) const toast = useToast(); toast.success('추가했어요'); toast.error(getErrorMessage(e));
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
import { toast } from 'sonner';

export function useToast() {
  return {
    success: (message: string) => toast.success(message),
    error: (message: string) => toast.error(message),
    info: (message: string) => toast(message),
  };
}
