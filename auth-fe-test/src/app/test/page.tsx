"use client";

import { LoginRequest } from "@/types/requset/LoginRequest";
import { useState, type FormEvent } from "react";

export default function TestPage() {
  const [count, setCount] = useState(0);
  const [inputValue, setInputValue] = useState("");
  const [submitted, setSubmitted] = useState("");
  const [isHide, setIsHide] = useState(false);
  const [response, setResponse] = useState("");

  function clickMethod() {
    return setCount(count + 1);
  }

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setSubmitted(inputValue);
  }

  function clickHideButton() {
    setIsHide(isHide ? false : true);
  }

  async function callApi() {
    const loginData: LoginRequest = {
      email: "test@test.com",
      password: "testPassword",
    };

    try {
      const res = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(loginData),
      });
      const text = await res.text();
      setResponse(`${res.status}\n${text}`);
    } catch (e) {
      setResponse(`요청 실패: ${e}`);
    }
  }

  return (
    <div>
      <div>
        <p>{count}</p>
        <button onClick={clickMethod}>버튼</button>
      </div>

      <form onSubmit={handleSubmit}>
        <input
          type="text"
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
        />
        <button type="submit">제출</button>
        <p>{submitted}</p>
      </form>

      <div>
        <button onClick={clickHideButton}>
          {isHide ? "보이기" : "숨기기"}
        </button>
        <span>{!isHide && "짜잔!"}</span>
      </div>

      <div>
        <button onClick={callApi}>API 호출</button>
        <pre>{response}</pre>
      </div>
    </div>
  );
}
