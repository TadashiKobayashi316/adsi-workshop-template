"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { LeaveRequest, LeaveBalance, LeaveBalancesResponse, LeaveType } from "@/lib/types";

const LEAVE_TYPE_LABELS: Record<LeaveType, string> = {
  PAID_FULL: "有給（全休）",
  PAID_AM: "有給（午前半休）",
  PAID_PM: "有給（午後半休）",
  SPECIAL: "特別休暇",
  COMPENSATORY: "代休",
};

const STATUS_LABELS: Record<string, string> = {
  PENDING: "申請中",
  APPROVED: "承認済み",
  REJECTED: "却下",
};

export default function LeaveRequestPage() {
  const router = useRouter();
  const [leaveType, setLeaveType] = useState<LeaveType>("PAID_FULL");
  const [leaveDate, setLeaveDate] = useState("");
  const [reason, setReason] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [balances, setBalances] = useState<LeaveBalance[]>([]);
  const [requests, setRequests] = useState<LeaveRequest[]>([]);

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    fetchBalances();
    fetchRequests();
  }, [router]);

  async function fetchBalances() {
    try {
      const now = new Date();
      const fiscalYear = now.getMonth() >= 3 ? now.getFullYear() : now.getFullYear() - 1;
      const data = await apiClient<LeaveBalancesResponse>(`/leave-balances?fiscalYear=${fiscalYear}`);
      setBalances(data.balances);
    } catch { /* ignore */ }
  }

  async function fetchRequests() {
    try {
      const now = new Date();
      const data = await apiClient<LeaveRequest[]>(`/leave-requests?year=${now.getFullYear()}&month=${now.getMonth() + 1}`);
      setRequests(data);
    } catch { /* ignore */ }
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(""); setSuccess("");
    try {
      await apiClient("/leave-requests", {
        method: "POST",
        body: JSON.stringify({ leaveType, leaveDate, reason }),
      });
      setSuccess("休暇を申請しました");
      setLeaveDate(""); setReason("");
      fetchBalances();
      fetchRequests();
    } catch (err: unknown) {
      setError((err as { message?: string }).message || "申請に失敗しました");
    }
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">休暇申請</h1>
        </div>
      </header>
      <main className="mx-auto max-w-3xl px-4 py-8">
        <form onSubmit={handleSubmit} className="bg-white rounded-lg shadow p-6 mb-6">
          {error && <div className="rounded-md bg-red-50 p-3 mb-4"><p className="text-sm text-red-700">{error}</p></div>}
          {success && <div className="rounded-md bg-green-50 p-3 mb-4"><p className="text-sm text-green-700">{success}</p></div>}
          <div className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-gray-700">休暇種別</label>
              <select value={leaveType} onChange={(e) => setLeaveType(e.target.value as LeaveType)}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2">
                {Object.entries(LEAVE_TYPE_LABELS).map(([key, label]) => (
                  <option key={key} value={key}>{label}</option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700">日付</label>
              <input type="date" required value={leaveDate} onChange={(e) => setLeaveDate(e.target.value)}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2" />
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700">理由</label>
              <input type="text" value={reason} onChange={(e) => setReason(e.target.value)}
                className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2" />
            </div>
          </div>
          <button type="submit" className="mt-4 w-full rounded-md bg-blue-600 px-4 py-2 text-white font-medium hover:bg-blue-700">
            申請する
          </button>
        </form>

        {balances.length > 0 && (
          <div className="bg-white rounded-lg shadow p-6 mb-6">
            <h2 className="text-sm font-medium text-gray-500 mb-3">残日数</h2>
            <div className="space-y-2">
              {balances.map((b) => (
                <div key={b.leaveType} className="flex justify-between">
                  <span className="text-gray-700">{LEAVE_TYPE_LABELS[b.leaveType] || b.leaveType}</span>
                  <span className="font-medium">{b.remainingDays} / {b.totalDays} 日</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {requests.length > 0 && (
          <div className="bg-white rounded-lg shadow overflow-hidden">
            <h2 className="px-6 py-3 text-sm font-medium text-gray-500 bg-gray-50">申請履歴</h2>
            <table className="w-full">
              <thead className="bg-gray-50"><tr>
                <th className="px-4 py-2 text-left text-xs text-gray-500">日付</th>
                <th className="px-4 py-2 text-left text-xs text-gray-500">種別</th>
                <th className="px-4 py-2 text-left text-xs text-gray-500">状態</th>
              </tr></thead>
              <tbody className="divide-y divide-gray-200">
                {requests.map((r) => (
                  <tr key={r.id}>
                    <td className="px-4 py-2 text-sm">{r.leaveDate}</td>
                    <td className="px-4 py-2 text-sm">{LEAVE_TYPE_LABELS[r.leaveType]}</td>
                    <td className="px-4 py-2 text-sm">{STATUS_LABELS[r.status]}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>
    </div>
  );
}
