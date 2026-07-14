"use client";

import { useEffect, useState, useCallback } from "react";
import { useRouter } from "next/navigation";
import { getEmployee, isAuthenticated, clearAuth } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { Employee, TimeRecord, DailyTimeRecordsResponse, WorkingTimeResponse } from "@/lib/types";

export default function HomePage() {
  const router = useRouter();
  const [employee, setEmployee] = useState<Employee | null>(null);
  const [records, setRecords] = useState<TimeRecord[]>([]);
  const [workingTime, setWorkingTime] = useState<WorkingTimeResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [currentTime, setCurrentTime] = useState(new Date());

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push("/login");
      return;
    }
    setEmployee(getEmployee());
  }, [router]);

  useEffect(() => {
    const timer = setInterval(() => setCurrentTime(new Date()), 1000);
    return () => clearInterval(timer);
  }, []);

  const today = new Date().toISOString().split("T")[0];

  const fetchRecords = useCallback(async () => {
    try {
      const data = await apiClient<DailyTimeRecordsResponse>(
        `/time-records?date=${today}`
      );
      setRecords(data.records);
    } catch {
      // ignore
    }
  }, [today]);

  const fetchWorkingTime = useCallback(async () => {
    try {
      const data = await apiClient<WorkingTimeResponse>(
        `/working-time?date=${today}`
      );
      setWorkingTime(data);
    } catch {
      // ignore
    }
  }, [today]);

  useEffect(() => {
    if (employee) {
      fetchRecords();
      fetchWorkingTime();
    }
  }, [employee, fetchRecords, fetchWorkingTime]);

  async function handleClockIn() {
    setError("");
    setLoading(true);
    try {
      await apiClient("/time-records/clock-in", { method: "POST" });
      await fetchRecords();
      await fetchWorkingTime();
    } catch (err: unknown) {
      setError((err as { message?: string }).message || "打刻に失敗しました");
    } finally {
      setLoading(false);
    }
  }

  async function handleClockOut() {
    setError("");
    setLoading(true);
    try {
      await apiClient("/time-records/clock-out", { method: "POST" });
      await fetchRecords();
      await fetchWorkingTime();
    } catch (err: unknown) {
      setError((err as { message?: string }).message || "打刻に失敗しました");
    } finally {
      setLoading(false);
    }
  }

  function handleLogout() {
    clearAuth();
    router.push("/login");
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
    return `${h}時間${m.toString().padStart(2, "0")}分`;
  }

  if (!employee) return null;

  const lastRecord = records.length > 0 ? records[records.length - 1] : null;
  const isClockedIn = lastRecord?.clockType === "CLOCK_IN";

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
        <div className="text-center mb-8">
          <p className="text-lg text-gray-600">
            {currentTime.toLocaleDateString("ja-JP", {
              year: "numeric",
              month: "long",
              day: "numeric",
              weekday: "long",
            })}
          </p>
          <p className="text-4xl font-mono font-bold text-gray-900 mt-2">
            {currentTime.toLocaleTimeString("ja-JP")}
          </p>
        </div>

        {error && (
          <div className="rounded-md bg-red-50 p-4 mb-6 max-w-md mx-auto" role="alert">
            <p className="text-sm text-red-700">{error}</p>
          </div>
        )}

        <div className="flex justify-center gap-6 mb-8">
          <button
            onClick={handleClockIn}
            disabled={loading || isClockedIn}
            className="w-40 h-40 rounded-xl bg-blue-600 text-white text-xl font-bold hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed shadow-lg"
          >
            出勤
          </button>
          <button
            onClick={handleClockOut}
            disabled={loading || !isClockedIn}
            className="w-40 h-40 rounded-xl bg-red-600 text-white text-xl font-bold hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed shadow-lg"
          >
            退勤
          </button>
        </div>

        {workingTime && workingTime.totalMinutes > 0 && (
          <div className="max-w-md mx-auto bg-white rounded-lg shadow p-6 mb-6">
            <h2 className="text-sm font-medium text-gray-500 mb-2">本日の勤務時間</h2>
            <p className="text-2xl font-bold text-gray-900">
              {formatMinutes(workingTime.totalMinutes)}
            </p>
            {workingTime.overtimeMinutes > 0 && (
              <p className="text-sm text-orange-600 mt-1">
                残業: {formatMinutes(workingTime.overtimeMinutes)}
              </p>
            )}
          </div>
        )}

        {records.length > 0 && (
          <div className="max-w-md mx-auto bg-white rounded-lg shadow p-6">
            <h2 className="text-sm font-medium text-gray-500 mb-3">本日の打刻記録</h2>
            <div className="space-y-2">
              {records.map((record) => (
                <div
                  key={record.id}
                  className="flex items-center gap-3 py-2 border-b border-gray-100 last:border-0"
                >
                  <span
                    className={`text-xs font-medium px-2 py-1 rounded ${
                      record.clockType === "CLOCK_IN"
                        ? "bg-blue-100 text-blue-700"
                        : "bg-red-100 text-red-700"
                    }`}
                  >
                    {record.clockType === "CLOCK_IN" ? "出勤" : "退勤"}
                  </span>
                  <span className="font-mono text-gray-900">
                    {formatTime(record.clockTime)}
                  </span>
                </div>
              ))}
            </div>
          </div>
        )}
      </main>
    </div>
  );
}
