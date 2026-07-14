"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated, getEmployee } from "@/lib/auth";
import { withBasePath } from "@/lib/api-client";

export default function AdminReportsPage() {
  const router = useRouter();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [employeeId, setEmployeeId] = useState("1");

  useEffect(() => {
    if (!isAuthenticated()) { router.push("/login"); return; }
    const emp = getEmployee();
    if (emp?.role !== "ADMIN") { router.push("/"); }
  }, [router]);

  function handleDownload() {
    const token = localStorage.getItem("token");
    const url = withBasePath(
      `/api/admin/reports/attendance?year=${year}&month=${month}&employeeId=${employeeId}`
    );
    fetch(url, { headers: { Authorization: `Bearer ${token}` } })
      .then((res) => res.blob())
      .then((blob) => {
        const a = document.createElement("a");
        a.href = URL.createObjectURL(blob);
        a.download = `attendance_${year}_${String(month).padStart(2, "0")}.csv`;
        a.click();
      });
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4">
          <h1 className="text-xl font-bold text-gray-900">CSV出力</h1>
        </div>
      </header>
      <main className="mx-auto max-w-md px-4 py-8">
        <div className="bg-white rounded-lg shadow p-6 space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700">年</label>
            <input type="number" value={year} onChange={(e) => setYear(Number(e.target.value))}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">月</label>
            <input type="number" min={1} max={12} value={month} onChange={(e) => setMonth(Number(e.target.value))}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700">社員ID</label>
            <input type="text" value={employeeId} onChange={(e) => setEmployeeId(e.target.value)}
              className="mt-1 block w-full rounded-md border border-gray-300 px-3 py-2" />
          </div>
          <button onClick={handleDownload}
            className="w-full rounded-md bg-blue-600 px-4 py-2 text-white font-medium hover:bg-blue-700">
            CSVダウンロード
          </button>
        </div>
      </main>
    </div>
  );
}
