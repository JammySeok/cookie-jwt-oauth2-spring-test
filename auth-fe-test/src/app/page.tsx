"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";

export default function Home() {
  const router = useRouter();

  async function handleLogout() {
    try {
      const res = await fetch("/api/auth/logout", { method: "POST" });

      if (res.ok) {
        router.push("/");
      } else {
        alert(`로그아웃 실패 (${res.status})`);
      }
    } catch {
      alert("서버에 연결할 수 없습니다.");
    }
  }

  return (
    <div className="m-5">
      <Link href="/login">로그인</Link> <br />
      <Link href="/my">마이페이지</Link> <br />
      <button type="button" onClick={handleLogout}>
        로그아웃
      </button>
    </div>
  );
}
