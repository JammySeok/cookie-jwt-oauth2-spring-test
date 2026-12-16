"use client";

import { BaseResponse } from "@/types/response/BaseResponse";
import { ProfileResponse } from "@/types/response/ProfileResponse";
import Link from "next/link";
import { useEffect, useState } from "react";

const GENDER_LABEL: Record<string, string> = {
  MALE: "남성",
  FEMALE: "여성",
  NONE: "선택 안 함",
};

export default function ProfilePage() {
  const [name, setName] = useState("");
  const [gender, setGender] = useState("");
  const [birth, setBirth] = useState("");
  const [phone, setPhone] = useState("");
  const [error, setError] = useState("");

  useEffect(() => {
    async function getProfile() {
      try {
        const res = await fetch("/api/users/my/profile");

        if (res.ok) {
          const body: BaseResponse<ProfileResponse> = await res.json();

          setName(body.data.name ?? "");
          setGender(body.data.gender ?? "");
          setBirth(body.data.birth ?? "");
          setPhone(body.data.phone ?? "");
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

    getProfile();
  }, []);

  return (
    <div>
      <h1>프로필 페이지</h1>

      {error ? (
        <p>{error}</p>
      ) : (
        <div>
          <div>
            <label>성함: {name || "미기입"}</label>
          </div>
          <div>
            <label>성별: {GENDER_LABEL[gender] || "미기입"}</label>
          </div>
          <div>
            <label>생년월일: {birth || "미기입"}</label>
          </div>
          <div>
            <label>연락처: {phone || "미기입"}</label>
          </div>

          <Link href="/register/profile" className="font-bold">
            프로필 수정
          </Link>
        </div>
      )}

      <Link href="/my" className="font-bold">
        마이페이지로 돌아가기
      </Link>
    </div>
  );
}
