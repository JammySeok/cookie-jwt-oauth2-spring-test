import Link from "next/link";

export default function Home() {
  return (
    <div className="m-5">
      <Link href="/login">로그인</Link>
    </div>
  );
}
