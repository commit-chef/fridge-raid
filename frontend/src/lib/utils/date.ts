/**
 * 파일명 : date.ts
 * 설명   : 날짜 계산 (항상 서울 시간 기준)
 *          - 휴대폰 시간대가 달라도 D-day가 같게 나오도록 서울 날짜로 계산한다.
 *          - 유통기한은 백엔드에서 'YYYY-MM-DD' 문자열로 온다.
 *          사용 예) <DdayBadge days={daysUntil(item.expiresAt)} />
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
const DAY_MS = 24 * 60 * 60 * 1000;

/** 오늘 서울 날짜 'YYYY-MM-DD' */
export function todaySeoul(now: Date = new Date()): string {
  // en-CA 형식이 YYYY-MM-DD 로 나온다
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Seoul' }).format(now);
}

function toUtcMs(date: string): number {
  const [y, m, d] = date.split('-').map(Number);
  return Date.UTC(y, m - 1, d);
}

/** 오늘부터 그 날짜까지 남은 일수. 오늘이면 0, 지났으면 음수 */
export function daysUntil(date: string, now: Date = new Date()): number {
  return Math.round((toUtcMs(date) - toUtcMs(todaySeoul(now))) / DAY_MS);
}

/** 남은 일수를 표시 글자로. 지남, D-day, D-3 */
export function formatDday(days: number): string {
  if (days < 0) return '지남';
  if (days === 0) return 'D-day';
  return `D-${days}`;
}
