"use client";

import { BaseResponse } from "@/types/response/BaseResponse";
import { MyPageResponse } from "@/types/response/MyPageResponse";
import Link from "next/link";
import { useEffect, useState } from "react";

export default function myPage() {
  const [email, setEmail] = useState("");
  const [nickname, setNickanme] = useState("");
  const [joinData, setJoinData] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchMyPage() {
      try {
        const res = await fetch("/api/users/my");

        if (res.ok) {
          const body: BaseResponse<MyPageResponse> = await res.json();

          setEmail(body.data.email);
          setNickanme(body.data.nickname);
          setJoinData(body.data.joinDate);
        } else if (res.status == 401) {
          setError("로그인이 필요합니다.");
        } else {
          setError(`조회 실패 (${res.status})`);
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
            <label>가입일: {joinData}</label>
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
