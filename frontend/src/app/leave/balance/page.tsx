"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import type { LeaveBalance, LeaveBalancesResponse, LeaveType } from "@/lib/types";

const LEAVE_TYPE_LABELS: Record<LeaveType, string> = {
  PAID_FULL: "有給休暇",
  PAID_AM: "有給（午前半休）",
  PAID_PM: "有給（午後半休）",
  SPECIAL: "特別休暇",
  COMPENSATORY: "代休",
};

export default function LeaveBalancePage() {
  const router = useRouter();
  const [balances, setBalances] = useState<LeaveBalance[]>([]);

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    const now = new Date();
    const fiscalYear = now.getMonth() >= 3 ? now.getFullYear() : now.getFullYear() - 1;
    apiClient<LeaveBalancesResponse>(`/leave-balances?fiscalYear=${fiscalYear}`)
      .then((data) => setBalances(data.balances))
      .catch(() => {});
  }, [router]);

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">休暇残日数</h1>
        </div>
      </header>
      <main className="mx-auto max-w-3xl px-4 py-8">
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="w-full">
            <thead className="bg-gray-50"><tr>
              <th className="px-6 py-3 text-left text-xs font-medium text-gray-500">種別</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500">付与</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500">消化</th>
              <th className="px-6 py-3 text-right text-xs font-medium text-gray-500">残</th>
            </tr></thead>
            <tbody className="divide-y divide-gray-200">
              {balances.map((b) => (
                <tr key={b.leaveType}>
                  <td className="px-6 py-4 text-sm font-medium text-gray-900">{LEAVE_TYPE_LABELS[b.leaveType] || b.leaveType}</td>
                  <td className="px-6 py-4 text-sm text-right">{b.totalDays}</td>
                  <td className="px-6 py-4 text-sm text-right">{b.usedDays}</td>
                  <td className="px-6 py-4 text-sm text-right font-bold">{b.remainingDays}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </main>
    </div>
  );
}
