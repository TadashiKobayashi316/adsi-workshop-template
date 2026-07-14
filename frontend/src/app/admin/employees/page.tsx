"use client";

import { useEffect, useState, useCallback } from "react";
import { useRouter } from "next/navigation";
import { isAuthenticated, getEmployee } from "@/lib/auth";
import { apiClient } from "@/lib/api-client";
import { EmployeeTable } from "@/components/employee/EmployeeTable";
import { EmployeeFormModal } from "@/components/employee/EmployeeFormModal";
import type {
  Employee,
  EmployeeListResponse,
  CreateEmployeeRequest,
  CreateEmployeeResponse,
  UpdateEmployeeRequest,
  ErrorResponse,
} from "@/lib/types";

export default function AdminEmployeesPage() {
  const router = useRouter();
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [keyword, setKeyword] = useState("");
  const [roleFilter, setRoleFilter] = useState("");
  const [activeFilter, setActiveFilter] = useState("");
  const [showModal, setShowModal] = useState(false);
  const [editTarget, setEditTarget] = useState<Employee | null>(null);
  const [temporaryPassword, setTemporaryPassword] = useState("");
  const [error, setError] = useState("");

  const fetchEmployees = useCallback(async () => {
    try {
      const params = new URLSearchParams();
      if (keyword) params.set("keyword", keyword);
      if (roleFilter) params.set("role", roleFilter);
      if (activeFilter) params.set("active", activeFilter);
      const query = params.toString();
      const path = `/admin/employees${query ? `?${query}` : ""}`;
      const data = await apiClient<EmployeeListResponse>(path);
      setEmployees(data.employees);
    } catch (err) {
      const e = err as ErrorResponse;
      setError(e.message || "社員一覧の取得に失敗しました");
    }
  }, [keyword, roleFilter, activeFilter]);

  useEffect(() => {
    if (!isAuthenticated()) {
      router.push("/login");
      return;
    }
    const currentUser = getEmployee();
    if (currentUser?.role !== "ADMIN") {
      router.push("/");
      return;
    }
    // eslint-disable-next-line react-hooks/set-state-in-effect -- data fetch on mount
    fetchEmployees();
  }, [router, fetchEmployees]);

  async function handleCreate(data: CreateEmployeeRequest | UpdateEmployeeRequest) {
    try {
      setError("");
      const response = await apiClient<CreateEmployeeResponse>("/admin/employees", {
        method: "POST",
        body: JSON.stringify(data),
      });
      setTemporaryPassword(response.temporaryPassword);
      setShowModal(false);
      fetchEmployees();
    } catch (err) {
      const e = err as ErrorResponse;
      setError(e.message || "登録に失敗しました");
    }
  }

  async function handleUpdate(data: CreateEmployeeRequest | UpdateEmployeeRequest) {
    if (!editTarget) return;
    try {
      setError("");
      await apiClient<Employee>(`/admin/employees/${editTarget.id}`, {
        method: "PUT",
        body: JSON.stringify(data),
      });
      setEditTarget(null);
      fetchEmployees();
    } catch (err) {
      const e = err as ErrorResponse;
      setError(e.message || "更新に失敗しました");
    }
  }

  function handleEdit(employee: Employee) {
    setEditTarget(employee);
  }

  return (
    <div className="min-h-full">
      <header className="bg-white shadow">
        <div className="mx-auto max-w-7xl px-4 py-4 flex justify-between items-center">
          <h1 className="text-xl font-bold text-gray-900">社員管理</h1>
          <button
            onClick={() => setShowModal(true)}
            className="rounded-md bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700"
          >
            + 新規登録
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-6">
        {error && (
          <div className="mb-4 rounded-md bg-red-50 p-3 text-sm text-red-700">
            {error}
          </div>
        )}

        {temporaryPassword && (
          <div className="mb-4 rounded-md bg-blue-50 p-4">
            <p className="text-sm font-medium text-blue-800">
              仮パスワード: <span className="font-mono">{temporaryPassword}</span>
            </p>
            <p className="mt-1 text-xs text-blue-600">
              このパスワードを社員に伝えてください。この画面を離れると再表示できません。
            </p>
            <button
              onClick={() => setTemporaryPassword("")}
              className="mt-2 text-xs text-blue-700 underline"
            >
              閉じる
            </button>
          </div>
        )}

        <div className="mb-4 flex gap-3 items-end">
          <div>
            <label className="block text-xs text-gray-500 mb-1">検索</label>
            <input
              type="text"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="氏名で検索"
              className="rounded-md border-gray-300 shadow-sm text-sm focus:border-indigo-500 focus:ring-indigo-500"
            />
          </div>
          <div>
            <label className="block text-xs text-gray-500 mb-1">ロール</label>
            <select
              value={roleFilter}
              onChange={(e) => setRoleFilter(e.target.value)}
              className="rounded-md border-gray-300 shadow-sm text-sm"
            >
              <option value="">全て</option>
              <option value="ADMIN">管理者</option>
              <option value="EMPLOYEE">社員</option>
            </select>
          </div>
          <div>
            <label className="block text-xs text-gray-500 mb-1">状態</label>
            <select
              value={activeFilter}
              onChange={(e) => setActiveFilter(e.target.value)}
              className="rounded-md border-gray-300 shadow-sm text-sm"
            >
              <option value="">全て</option>
              <option value="true">有効</option>
              <option value="false">無効</option>
            </select>
          </div>
          <button
            onClick={fetchEmployees}
            className="rounded-md bg-gray-100 px-3 py-2 text-sm text-gray-700 hover:bg-gray-200"
          >
            検索
          </button>
        </div>

        <EmployeeTable employees={employees} onEdit={handleEdit} />
      </main>

      {showModal && (
        <EmployeeFormModal
          onClose={() => setShowModal(false)}
          onSubmit={handleCreate}
        />
      )}

      {editTarget && (
        <EmployeeFormModal
          employee={editTarget}
          onClose={() => setEditTarget(null)}
          onSubmit={handleUpdate}
        />
      )}
    </div>
  );
}
