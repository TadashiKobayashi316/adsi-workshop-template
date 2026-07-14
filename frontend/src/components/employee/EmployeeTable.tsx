"use client";

import type { Employee } from "@/lib/types";

interface EmployeeTableProps {
  employees: Employee[];
  onEdit: (employee: Employee) => void;
}

const ROLE_LABELS: Record<string, string> = {
  ADMIN: "管理者",
  EMPLOYEE: "社員",
};

export function EmployeeTable({ employees, onEdit }: EmployeeTableProps) {
  return (
    <div className="overflow-x-auto">
      <table className="min-w-full divide-y divide-gray-200">
        <thead className="bg-gray-50">
          <tr>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              コード
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              氏名
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              メール
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              ロール
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              状態
            </th>
            <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
              操作
            </th>
          </tr>
        </thead>
        <tbody className="bg-white divide-y divide-gray-200">
          {employees.map((employee) => (
            <tr key={employee.id}>
              <td className="px-4 py-3 text-sm text-gray-900">
                {employee.employeeCode}
              </td>
              <td className="px-4 py-3 text-sm text-gray-900">
                {employee.name}
              </td>
              <td className="px-4 py-3 text-sm text-gray-500">
                {employee.email}
              </td>
              <td className="px-4 py-3 text-sm">
                <span
                  className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                    employee.role === "ADMIN"
                      ? "bg-purple-100 text-purple-800"
                      : "bg-gray-100 text-gray-800"
                  }`}
                >
                  {ROLE_LABELS[employee.role]}
                </span>
              </td>
              <td className="px-4 py-3 text-sm">
                <span
                  className={`inline-flex rounded-full px-2 text-xs font-semibold leading-5 ${
                    employee.active
                      ? "bg-green-100 text-green-800"
                      : "bg-red-100 text-red-800"
                  }`}
                >
                  {employee.active ? "有効" : "無効"}
                </span>
              </td>
              <td className="px-4 py-3 text-sm">
                <button
                  onClick={() => onEdit(employee)}
                  className="text-indigo-600 hover:text-indigo-900"
                >
                  編集
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
