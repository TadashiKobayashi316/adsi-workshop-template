"use client";

import { Suspense, useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { isAuthenticated } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { DailyTimeRecordsResponse, WorkingTimeResponse } from "@/lib/types";

export default function DailyAttendancePage() {
  return (
    <Suspense fallback={<div className="p-8 text-center">読み込み中...</div>}>
      <DailyAttendanceContent />
    </Suspense>
  );
}

function DailyAttendanceContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const dateParam = searchParams.get("date") || new Date().toISOString().split("T")[0];

  const [date, setDate] = useState(dateParam);
  const [records, setRecords] = useState<DailyTimeRecordsResponse | null>(null);
  const [workingTime, setWorkingTime] = useState<WorkingTimeResponse | null>(null);

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push("/login");
    }
  }, [router]);

  useEffect(() => {
    async function fetch() {
      try {
        const [r, w] = await Promise.all([
          apiClient<DailyTimeRecordsResponse>(`/time-records?date=${date}`),
          apiClient<WorkingTimeResponse>(`/working-time?date=${date}`),
        ]);
        setRecords(r);
        setWorkingTime(w);
      } catch {
        // ignore
      }
    }
    fetch();
  }, [date]);

  function changeDate(offset: number) {
    const d = new Date(date);
    d.setDate(d.getDate() + offset);
    setDate(d.toISOString().split("T")[0]);
  }

  function formatTime(isoString: string): string {
    return new Date(isoString).toLocaleTimeString("ja-JP", {
      hour: "2-digit",
      minute: "2-digit",
    });
  }

  function formatMinutes(minutes: number): string {
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return `${h}:${m.toString().padStart(2, "0")}`;
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">日次勤怠</h1>
        </div>
      </header>

      <main className="mx-auto max-w-3xl px-4 py-8">
        <div className="flex items-center justify-center gap-4 mb-8">
          <button onClick={() => changeDate(-1)} className="px-3 py-1 text-gray-600 hover:text-gray-900">
            ◀
          </button>
          <span className="text-lg font-medium">{date}</span>
          <button onClick={() => changeDate(1)} className="px-3 py-1 text-gray-600 hover:text-gray-900">
            ▶
          </button>
        </div>

        {workingTime && (
          <div className="bg-white rounded-lg shadow p-6 mb-6">
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-4">
              <div>
                <p className="text-xs text-gray-500">勤務時間</p>
                <p className="text-lg font-bold">{formatMinutes(workingTime.totalMinutes)}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">休憩</p>
                <p className="text-lg font-bold">{formatMinutes(workingTime.breakMinutes)}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">残業</p>
                <p className="text-lg font-bold text-orange-600">{formatMinutes(workingTime.overtimeMinutes)}</p>
              </div>
              <div>
                <p className="text-xs text-gray-500">深夜</p>
                <p className="text-lg font-bold text-purple-600">{formatMinutes(workingTime.nightOvertimeMinutes)}</p>
              </div>
            </div>
          </div>
        )}

        {records && records.records.length > 0 && (
          <div className="bg-white rounded-lg shadow overflow-hidden">
            <table className="w-full">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500">種別</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500">時刻</th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-gray-500">備考</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-200">
                {records.records.map((record) => (
                  <tr key={record.id}>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span
                        className={`text-xs font-medium px-2 py-1 rounded ${
                          record.clockType === "CLOCK_IN"
                            ? "bg-blue-100 text-blue-700"
                            : "bg-red-100 text-red-700"
                        }`}
                      >
                        {record.clockType === "CLOCK_IN" ? "出勤" : "退勤"}
                      </span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap font-mono">
                      {formatTime(record.clockTime)}
                    </td>
                    <td className="px-6 py-4 text-sm text-gray-500">
                      {record.note || ""}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {records && records.records.length === 0 && (
          <p className="text-center text-gray-500">この日の打刻記録はありません</p>
        )}
      </main>
    </div>
  );
}
