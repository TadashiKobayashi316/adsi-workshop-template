"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated, getEmployee } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { LeaveRequest, LeaveType } from "@/lib/types";

const LEAVE_TYPE_LABELS: Record<LeaveType, string> = {
  PAID_FULL: "有給（全休）",
  PAID_AM: "有給（午前半休）",
  PAID_PM: "有給（午後半休）",
  SPECIAL: "特別休暇",
  COMPENSATORY: "代休",
};

export default function AdminLeavePage() {
  const router = useRouter();
  const [requests, setRequests] = useState<LeaveRequest[]>([]);

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    const emp = getEmployee();
    if (emp?.role !== "ADMIN") { router.push("/"); return; }
    fetchPending();
  }, [router]);

  async function fetchPending() {
    try {
      const data = await apiClient<LeaveRequest[]>("/admin/leave-requests?status=PENDING");
      setRequests(data);
    } catch { /* ignore */ }
  }

  async function handleApprove(id: number) {
    await apiClient(`/admin/leave-requests/${id}/approve`, { method: "PUT" });
    fetchPending();
  }

  async function handleReject(id: number) {
    const reason = prompt("却下理由を入力してください");
    if (reason === null) return;
    await apiClient(`/admin/leave-requests/${id}/reject`, {
      method: "PUT",
      body: JSON.stringify({ reason }),
    });
    fetchPending();
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">休暇承認</h1>
        </div>
      </header>
      <main className="mx-auto max-w-4xl px-4 py-8">
        {requests.length === 0 ? (
          <p className="text-center text-gray-500">未承認の申請はありません</p>
        ) : (
          <div className="bg-white rounded-lg shadow overflow-hidden">
            <table className="w-full">
              <thead className="bg-gray-50"><tr>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500">社員ID</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500">日付</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500">種別</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500">理由</th>
                <th className="px-4 py-3 text-left text-xs font-medium text-gray-500">操作</th>
              </tr></thead>
              <tbody className="divide-y divide-gray-200">
                {requests.map((r) => (
                  <tr key={r.id}>
                    <td className="px-4 py-3 text-sm">{r.employeeId}</td>
                    <td className="px-4 py-3 text-sm">{r.leaveDate}</td>
                    <td className="px-4 py-3 text-sm">{LEAVE_TYPE_LABELS[r.leaveType]}</td>
                    <td className="px-4 py-3 text-sm text-gray-500">{r.reason || "-"}</td>
                    <td className="px-4 py-3 text-sm space-x-2">
                      <button onClick={() => handleApprove(r.id)}
                        className="px-3 py-1 bg-green-600 text-white rounded text-xs hover:bg-green-700">承認</button>
                      <button onClick={() => handleReject(r.id)}
                        className="px-3 py-1 bg-red-600 text-white rounded text-xs hover:bg-red-700">却下</button>
                    </td>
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
