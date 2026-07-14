"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated, getEmployee } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { TodayDashboardResponse, LeaveSummaryResponse } from "@/lib/types";

export default function AdminDashboardPage() {
  const router = useRouter();
  const [today, setToday] = useState<TodayDashboardResponse | null>(null);
  const [leaveSummary, setLeaveSummary] = useState<LeaveSummaryResponse | null>(null);

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    const emp = getEmployee();
    if (emp?.role !== "ADMIN") { router.push("/"); return; }

    apiClient<TodayDashboardResponse>("/admin/dashboard/today")
      .then(setToday).catch(() => {});

    const now = new Date();
    const fiscalYear = now.getMonth() >= 3 ? now.getFullYear() : now.getFullYear() - 1;
    apiClient<LeaveSummaryResponse>(`/admin/dashboard/leave-summary?fiscalYear=${fiscalYear}`)
      .then(setLeaveSummary).catch(() => {});
  }, [router]);

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">管理者ダッシュボード</h1>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-8 space-y-8">
        {today && (
          <section>
            <h2 className="text-lg font-semibold text-gray-900 mb-4">本日の出勤状況</h2>
            <div className="grid grid-cols-4 gap-4 mb-4">
              <div className="bg-white rounded-lg shadow p-4 text-center">
                <p className="text-xs text-gray-500">全社員</p>
                <p className="text-2xl font-bold">{today.summary.total}</p>
              </div>
              <div className="bg-white rounded-lg shadow p-4 text-center">
                <p className="text-xs text-gray-500">出勤</p>
                <p className="text-2xl font-bold text-green-600">{today.summary.present}</p>
              </div>
              <div className="bg-white rounded-lg shadow p-4 text-center">
                <p className="text-xs text-gray-500">休暇</p>
                <p className="text-2xl font-bold text-blue-600">{today.summary.onLeave}</p>
              </div>
              <div className="bg-white rounded-lg shadow p-4 text-center">
                <p className="text-xs text-gray-500">未出勤</p>
                <p className="text-2xl font-bold text-red-600">{today.summary.absent}</p>
              </div>
            </div>
            <div className="bg-white rounded-lg shadow overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-2 text-left text-xs text-gray-500">氏名</th>
                    <th className="px-4 py-2 text-left text-xs text-gray-500">ステータス</th>
                    <th className="px-4 py-2 text-left text-xs text-gray-500">出勤時刻</th>
                    <th className="px-4 py-2 text-left text-xs text-gray-500">備考</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {today.employees.map((emp) => (
                    <tr key={emp.id}>
                      <td className="px-4 py-2">{emp.name}</td>
                      <td className="px-4 py-2">
                        <span className={`text-xs px-2 py-1 rounded font-medium ${
                          emp.status === "PRESENT" ? "bg-green-100 text-green-700" :
                          emp.status === "ON_LEAVE" ? "bg-blue-100 text-blue-700" :
                          "bg-red-100 text-red-700"
                        }`}>
                          {emp.status === "PRESENT" ? "出勤" :
                           emp.status === "ON_LEAVE" ? "休暇" : "未出勤"}
                        </span>
                      </td>
                      <td className="px-4 py-2 font-mono">{emp.clockIn || "-"}</td>
                      <td className="px-4 py-2 text-gray-500">{emp.leaveType || ""}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        )}

        {leaveSummary && (
          <section>
            <h2 className="text-lg font-semibold text-gray-900 mb-4">休暇取得状況（{leaveSummary.fiscalYear}年度）</h2>
            <div className="bg-white rounded-lg shadow overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-2 text-left text-xs text-gray-500">氏名</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">有給(付与)</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">有給(消化)</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">有給(残)</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">特別(付与)</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">特別(消化)</th>
                    <th className="px-4 py-2 text-right text-xs text-gray-500">特別(残)</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {leaveSummary.employees.map((emp) => (
                    <tr key={emp.id}>
                      <td className="px-4 py-2">{emp.name}</td>
                      <td className="px-4 py-2 text-right">{emp.paidLeave.total}</td>
                      <td className="px-4 py-2 text-right">{emp.paidLeave.used}</td>
                      <td className="px-4 py-2 text-right font-bold">{emp.paidLeave.remaining}</td>
                      <td className="px-4 py-2 text-right">{emp.specialLeave.total}</td>
                      <td className="px-4 py-2 text-right">{emp.specialLeave.used}</td>
                      <td className="px-4 py-2 text-right font-bold">{emp.specialLeave.remaining}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
