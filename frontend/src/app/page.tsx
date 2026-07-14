"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { getEmployee, isAuthenticated, clearAuth } from "@/lib/auth";
import type { Employee } from "@/lib/types";

export default function HomePage() {
  const router = useRouter();
  const [employee, setEmployee] = useState<Employee | null>(null);

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push("/login");
      return;
    }
    setEmployee(getEmployee());
  }, [router]);

  function handleLogout() {
    clearAuth();
    router.push("/login");
  }

  if (!employee) return null;

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4 flex justify-between items-center">
          <h1 className="text-xl font-bold text-gray-900">勤怠管理システム</h1>
          <div className="flex items-center gap-4">
            <span className="text-sm text-gray-600">{employee.name}</span>
            <button
              onClick={handleLogout}
              className="text-sm text-gray-500 hover:text-gray-700"
            >
              ログアウト
            </button>
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-7xl px-4 py-8">
        <p className="text-gray-600">打刻画面（Unit 1 で実装予定）</p>
      </main>
    </div>
  );
}
