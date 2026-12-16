"use client";

import { Gender, UserRequest } from "@/types/requset/UserRequest";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";

export default function ProfilePage() {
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

    const userData: UserRequest = {
      name: name || null,
      birth: birth || null,
      phone: phone || null,
      gender: gender,
    };

    try {
      const res = await fetch("/api/users/my/profile", {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(userData),
      });

      if (res.ok) {
        alert("정상 처리 되었습니다.");
        router.push("/");
      } else {
        const body = await res.json().catch(() => null);
        const detail =
          body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
        setError(`입력 실패 (${detail})`);
      }
    } catch {
      setError("서버에 연결할 수 없습니다.");
    }
  }

  return (
    <div className="m-5">
      <h1>추가 정보 입력</h1>

      <form onSubmit={handleSubmit} className="flex flex-col gap-2 w-80">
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
            className="flex-1 min-w-0 border border-gray-400 rounded px-2 py-1"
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
            className="flex-1 min-w-0 border border-gray-400 rounded px-2 py-1"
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
            className="flex-1 min-w-0 border border-gray-400 rounded px-2 py-1"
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
            className="flex-1 min-w-0 border border-gray-400 rounded px-2 py-1"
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
          입력하기
        </button>
        <Link href="/">건너뛰기</Link>
      </form>
    </div>
  );
}
