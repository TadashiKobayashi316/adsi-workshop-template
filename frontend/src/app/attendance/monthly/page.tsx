"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { MonthlyAttendanceResponse } from "@/lib/types";

export default function MonthlyAttendancePage() {
  const router = useRouter();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [data, setData] = useState<MonthlyAttendanceResponse | null>(null);

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    fetchData();
  }, [router, year, month]);

  async function fetchData() {
    try {
      const res = await apiClient<MonthlyAttendanceResponse>(
        `/working-time/monthly?year=${year}&month=${month}`);
      setData(res);
    } catch { /* ignore */ }
  }

  function changeMonth(offset: number) {
    let m = month + offset;
    let y = year;
    if (m < 1) { m = 12; y--; }
    if (m > 12) { m = 1; y++; }
    setYear(y);
    setMonth(m);
  }

  function formatMinutes(min: number): string {
    const h = Math.floor(min / 60);
    const m = min % 60;
    return `${h}:${m.toString().padStart(2, "0")}`;
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">月次勤怠一覧</h1>
        </div>
      </header>
      <main className="mx-auto max-w-5xl px-4 py-8">
        <div className="flex items-center justify-center gap-4 mb-6">
          <button onClick={() => changeMonth(-1)} className="px-3 py-1 text-gray-600 hover:text-gray-900">◀</button>
          <span className="text-lg font-medium">{year}年{month}月</span>
          <button onClick={() => changeMonth(1)} className="px-3 py-1 text-gray-600 hover:text-gray-900">▶</button>
        </div>

        {data && (
          <>
            <div className="bg-white rounded-lg shadow p-4 mb-6 grid grid-cols-3 sm:grid-cols-6 gap-4 text-center">
              <div><p className="text-xs text-gray-500">出勤日</p><p className="font-bold">{data.summary.presentDays}日</p></div>
              <div><p className="text-xs text-gray-500">休暇日</p><p className="font-bold">{data.summary.leaveDays}日</p></div>
              <div><p className="text-xs text-gray-500">勤務合計</p><p className="font-bold">{formatMinutes(data.summary.totalMinutes)}</p></div>
              <div><p className="text-xs text-gray-500">残業合計</p><p className="font-bold text-orange-600">{formatMinutes(data.summary.totalOvertimeMinutes)}</p></div>
              <div><p className="text-xs text-gray-500">深夜合計</p><p className="font-bold text-purple-600">{formatMinutes(data.summary.totalNightOvertimeMinutes)}</p></div>
            </div>

            <div className="bg-white rounded-lg shadow overflow-hidden">
              <table className="w-full text-sm">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-3 py-2 text-left text-xs text-gray-500">日付</th>
                    <th className="px-3 py-2 text-left text-xs text-gray-500">出勤</th>
                    <th className="px-3 py-2 text-left text-xs text-gray-500">退勤</th>
                    <th className="px-3 py-2 text-right text-xs text-gray-500">勤務</th>
                    <th className="px-3 py-2 text-right text-xs text-gray-500">残業</th>
                    <th className="px-3 py-2 text-left text-xs text-gray-500">備考</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {data.days.map((row) => (
                    <tr key={row.date} className={row.status === "ABSENT" ? "text-gray-400" : ""}>
                      <td className="px-3 py-2">{row.date.slice(5)}</td>
                      <td className="px-3 py-2 font-mono">{row.clockIn || "-"}</td>
                      <td className="px-3 py-2 font-mono">{row.clockOut || "-"}</td>
                      <td className="px-3 py-2 text-right">{row.totalMinutes > 0 ? formatMinutes(row.totalMinutes) : "-"}</td>
                      <td className="px-3 py-2 text-right text-orange-600">{row.overtimeMinutes > 0 ? formatMinutes(row.overtimeMinutes) : "-"}</td>
                      <td className="px-3 py-2 text-xs">{row.status !== "PRESENT" && row.status !== "ABSENT" ? row.status : ""}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </main>
    </div>
  );
}
