"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import { PasswordChangeForm } from "@/components/employee/PasswordChangeForm";
import type { ErrorResponse } from "@/lib/types";

export default function PasswordChangePage() {
  const router = useRouter();
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push("/login");
    }
  }, [router]);

  async function handleSubmit(currentPassword: string, newPassword: string) {
    try {
      setError("");
      setSuccess("");
      await apiClient<{ message: string }>("/profile/password", {
        method: "PUT",
        body: JSON.stringify({ currentPassword, newPassword }),
      });
      setSuccess("パスワードを変更しました");
    } catch (err) {
      const e = err as ErrorResponse;
      setError(e.message || "パスワードの変更に失敗しました");
    }
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">パスワード変更</h1>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-8">
        <PasswordChangeForm
          onSubmit={handleSubmit}
          error={error}
          success={success}
        />
      </main>
    </div>
  );
}
