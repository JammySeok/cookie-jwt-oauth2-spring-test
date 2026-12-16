"use client";

import { AccountRequest } from "@/types/requset/AccountRequest";
import { RegisterRequest } from "@/types/requset/RegisterRequest";
import { Gender, UserRequest } from "@/types/requset/UserRequest";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";

export default function RegisterPage() {
  // Account 정보
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [nickname, setNickname] = useState("");
  // User 정보
  const [name, setName] = useState("");
  const [birth, setBirth] = useState("");
  const [phone, setPhone] = useState("");
  const [gender, setGender] = useState<Gender>("NONE");
  const [error, setError] = useState("");

  const router = useRouter();

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setError("");

    const accountData: AccountRequest = {
      email: email,
      password: password,
      nickname: nickname,
    };

    const userData: UserRequest = {
      name: name || null,
      birth: birth || null,
      phone: phone || null,
      gender: gender,
    };

    const registerData: RegisterRequest = {
      account: accountData,
      user: userData,
    };

    try {
      const res = await fetch("/api/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(registerData),
      });

      if (res.ok) {
        alert("회원가입이 완료되었습니다.");
        router.push("/login");
      } else {
        const body = await res.json().catch(() => null);
        const detail =
          body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
        setError(`회원가입 실패 (${detail})`);
      }
    } catch {
      setError("서버에 연결할 수 없습니다.");
    }
  }

  return (
    <div className="m-5">
      <h1>회원가입</h1>

      <form onSubmit={handleSubmit} className="flex flex-col gap-2 w-64">
        <h3>계정 정보 (필수)</h3>
        <div className="flex items-center gap-2">
          <label htmlFor="email" className="w-20 shrink-0">
            이메일
          </label>
          <input
            id="email"
            type="email"
            placeholder="이메일"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <div className="flex items-center gap-2">
          <label htmlFor="password" className="w-20 shrink-0">
            패스워드
          </label>
          <input
            id="password"
            type="password"
            placeholder="패스워드"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <div className="flex items-center gap-2">
          <label htmlFor="nickname" className="w-20 shrink-0">
            닉네임
          </label>
          <input
            id="nickname"
            type="text"
            placeholder="닉네임"
            value={nickname}
            onChange={(e) => setNickname(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <h3>유저 정보 (선택)</h3>
        <div className="flex items-center gap-2">
          <label htmlFor="name" className="w-20 shrink-0">
            이름
          </label>
          <input
            id="name"
            type="text"
            placeholder="이름"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <div className="flex items-center gap-2">
          <label htmlFor="birth" className="w-20 shrink-0">
            생년월일
          </label>
          <input
            id="birth"
            type="date"
            value={birth}
            onChange={(e) => setBirth(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <div className="flex items-center gap-2">
          <label htmlFor="phone" className="w-20 shrink-0">
            연락처
          </label>
          <input
            id="phone"
            type="tel"
            placeholder="연락처"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            className="border border-gray-400 rounded px-2 py-1"
          />
        </div>

        <div className="flex items-center gap-2">
          <label htmlFor="gender" className="w-20 shrink-0">
            성별
          </label>
          <select
            id="gender"
            value={gender}
            onChange={(e) => setGender(e.target.value as Gender)}
            className="border border-gray-400 rounded px-2 py-1"
          >
            <option value="NONE">선택 안 함</option>
            <option value="MALE">남성</option>
            <option value="FEMALE">여성</option>
          </select>
        </div>

        {error && <p className="text-sm text-red-500">{error}</p>}

        <button
          type="submit"
          className="border rounded px-2 py-1 bg-blue-500 text-white"
        >
          회원가입
        </button>
        <Link href="/login">돌아가기</Link>
      </form>
    </div>
  );
}
