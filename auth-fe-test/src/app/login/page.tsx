"use client";

import { LoginRequest } from "@/types/requset/LoginRequest";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const router = useRouter();
  // OAuth2 로그인 실패 시 백엔드가 /login?error=코드 로 리다이렉트 -> 실패 사유 표시
  useEffect(() => {
    const code = new URLSearchParams(window.location.search).get("error");
    if (code) setError(`로그인 실패 (${code})`);
  }, []);

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError("");

    const loginData: LoginRequest = {
      email: email,
      password: password,
    };

    try {
      const res = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(loginData),
      });

      if (res.ok) {
        router.push("/");
      } else {
        const body = await res.json().catch(() => null);
        const detail =
          body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
        setError(`로그인 실패 (${detail})`);
      }
    } catch (e) {
      setError("서버에 연결할 수 없습니다.");
    }
  }

  return (
    <div className="m-5">
      <h1>로그인</h1>
      <form onSubmit={handleSubmit} className="flex flex-col gap-2 w-64">
        <input
          type="text"
          placeholder="이메일"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          className="border border-gray-400 rounded px-2 py-1"
        />
        <input
          type="password"
          placeholder="패스워드"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          className="border border-gray-400 rounded px-2 py-1"
        />

        {error && <p className="text-sm text-red-500">{error}</p>}

        <button
          type="submit"
          className="border rounded px-2 py-1 bg-blue-500 text-white"
        >
          로그인
        </button>
        <Link
          href="/register"
          className="border border-blue-500 rounded px-2 py-1 bg-white text-blue-500 text-center"
        >
          회원가입
        </Link>
        <a
          href="http://localhost:8080/auth/oauth2/authorization/google"
          className="text-[#4285F4] font-bold"
        >
          구글 로그인
        </a>
        <a
          href="http://localhost:8080/auth/oauth2/authorization/kakao"
          className="text-[#3C1E1E] font-bold"
        >
          카카오 로그인
        </a>
        <a
          href="http://localhost:8080/auth/oauth2/authorization/naver"
          className="text-[#03C75A] font-bold"
        >
          네이버 로그인
        </a>
      </form>

      <Link href="/" className="font-bold">
        홈으로
      </Link>
    </div>
  );
}
