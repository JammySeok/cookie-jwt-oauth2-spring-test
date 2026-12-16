"use client";

import { BaseResponse } from "@/types/response/BaseResponse";
import { MyPageResponse } from "@/types/response/MyPageResponse";
import Link from "next/link";
import { useEffect, useState } from "react";

export default function MyPage() {
  const [email, setEmail] = useState("");
  const [nickname, setNickname] = useState("");
  const [joinDate, setJoinDate] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchMyPage() {
      try {
        const res = await fetch("/api/users/my");

        if (res.ok) {
          const body: BaseResponse<MyPageResponse> = await res.json();

          setEmail(body.data.email);
          setNickname(body.data.nickname);
          setJoinDate(body.data.joinDate);
        } else if (res.status == 401) {
          setError("로그인이 필요합니다.");
        } else {
          const body = await res.json().catch(() => null);
          const detail =
            body?.errors?.[0]?.defaultMessage ?? body?.message ?? res.status;
          setError(`조회 실패 (${detail})`);
        }
      } catch {
        setError("서버에 연결 할 수 없습니다.");
      }
    }

    fetchMyPage();
  }, []);

  return (
    <div>
      <h1>마이페이지</h1>

      {error ? (
        <p>{error}</p>
      ) : (
        <div>
          <div>
            <label>이메일: {email}</label>
          </div>
          <div>
            <label>닉네임: {nickname}</label>
          </div>
          <div>
            <label>가입일: {joinDate}</label>
          </div>

          <Link href="/my/profile" className="font-bold">
            프로필 정보
          </Link>
        </div>
      )}

      <Link href="/" className="font-bold">
        홈으로
      </Link>
    </div>
  );
}
