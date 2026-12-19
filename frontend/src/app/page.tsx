'use client';

import { useQuery } from '@tanstack/react-query';

async function fetchHealth(): Promise<{ status: string }> {
  const res = await fetch(`${process.env.NEXT_PUBLIC_API_URL}/actuator/health`);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export default function Home() {
  return (
    <main className="p-5 flex flex-col gap-3">
      <h1 className="text-title-1">오늘 쓸 재료를 골라요</h1>
      <p className="text-caption text-ink-600">세이지 그린 토큰 확인</p>
      <button className="h-[52px] rounded-control bg-primary text-white text-title-3">레시피 추천받기</button>
      <span className="w-fit rounded-full bg-danger-soft px-2 text-label text-danger-text">D-1</span>
    </main>
  );
}
// export default function Home() {
//   const { data, isPending, isError } = useQuery({
//     queryKey: ['health'],
//     queryFn: fetchHealth,
//   });
//
//   return (
//     <main className="flex min-h-screen flex-col items-center justify-center gap-4">
//       <h1 className="text-3xl font-bold">냉장고를 부탁해</h1>
//       {isPending && <p className="text-gray-500">서버 확인 중...</p>}
//       {isError && (
//         <p className="text-red-600">연결 실패 (백엔드 실행·CORS 확인)</p>
//       )}
//       {data && <p className="text-green-600">서버 연결됨 ({data.status})</p>}
//     </main>
//   );
// }
