/**
 * 파일명 : useDelayedFlag.ts
 * 설명   : 값이 true로 일정 시간 이어질 때만 true를 돌려준다
 *          - 로딩 300ms 안에 응답이 오면 스켈레톤 없이 바로 보여 주기 위해 쓴다 (깜빡임 방지)
 *          사용 예) const showSkeleton = useDelayedFlag(isPending);
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { useEffect, useState } from 'react';
import { LIMITS } from '@/lib/constants';

export function useDelayedFlag(
  flag: boolean,
  delayMs: number = LIMITS.skeletonDelayMs,
): boolean {
  const [delayed, setDelayed] = useState(false);

  useEffect(() => {
    if (!flag) return;
    const timer = setTimeout(() => setDelayed(true), delayMs);
    return () => {
      clearTimeout(timer);
      setDelayed(false);
    };
  }, [flag, delayMs]);

  return flag && delayed;
}
