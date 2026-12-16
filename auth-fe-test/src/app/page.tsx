"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";

export default function Home() {
  const router = useRouter();

  async function handleLogout() {
    try {
      const res = await fetch("/api/auth/logout", { method: "POST" });

      if (res.ok) {
        alert("로그아웃되었습니다.");
        router.push("/");
      } else {
        const body = await res.json().catch(() => null);
        const detail =
          body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
        alert(`로그아웃 실패 (${detail})`);
      }
    } catch {
      alert("서버에 연결할 수 없습니다.");
    }
  }

  async function handleReissue() {
    try {
      const res = await fetch("/api/auth/reissue", { method: "POST" }); // refresh 쿠키 자동 전송

      if (res.ok) {
        alert("토큰이 재발급되었습니다."); // 새 accessToken 쿠키는 응답으로 자동 저장됨
      } else {
        const body = await res.json().catch(() => null);
        const detail =
          body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
        alert(`재발급 실패 (${detail})`);
      }
    } catch {
      alert("서버에 연결할 수 없습니다.");
    }
  }

  return (
    <div className="m-5">
      <Link href="/login">로그인</Link> <br />
      <Link href="/my">마이페이지</Link> <br />
      <button type="button" onClick={handleReissue}>
        토큰 재발급
      </button>
      <br />
      <button type="button" onClick={handleLogout}>
        로그아웃
      </button>
    </div>
  );
}
