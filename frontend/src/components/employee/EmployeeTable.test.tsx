import { render, screen, cleanup } from "@testing-library/react";
import { describe, it, expect, afterEach } from "vitest";
import { EmployeeTable } from "./EmployeeTable";
import type { Employee } from "@/lib/types";

const mockEmployees: Employee[] = [
  {
    id: 1,
    employeeCode: "EMP001",
    name: "田中太郎",
    email: "tanaka@example.com",
    role: "ADMIN",
    active: true,
    version: 0,
  },
  {
    id: 2,
    employeeCode: "EMP002",
    name: "鈴木花子",
    email: "suzuki@example.com",
    role: "EMPLOYEE",
    active: true,
    version: 0,
  },
  {
    id: 3,
    employeeCode: "EMP003",
    name: "佐藤次郎",
    email: "sato@example.com",
    role: "EMPLOYEE",
    active: false,
    version: 0,
  },
];

describe("EmployeeTable", () => {
  afterEach(() => {
    cleanup();
  });

  it("社員一覧がテーブルに表示される", () => {
    render(<EmployeeTable employees={mockEmployees} onEdit={() => {}} />);

    expect(screen.getByText("田中太郎")).toBeInTheDocument();
    expect(screen.getByText("鈴木花子")).toBeInTheDocument();
    expect(screen.getByText("佐藤次郎")).toBeInTheDocument();
  });

  it("ロールが日本語で表示される", () => {
    render(<EmployeeTable employees={mockEmployees} onEdit={() => {}} />);

    expect(screen.getByText("管理者")).toBeInTheDocument();
    expect(screen.getAllByText("社員")).toHaveLength(2);
  });

  it("有効/無効ステータスが表示される", () => {
    render(<EmployeeTable employees={mockEmployees} onEdit={() => {}} />);

    expect(screen.getAllByText("有効")).toHaveLength(2);
    expect(screen.getByText("無効")).toBeInTheDocument();
  });

  it("社員コードが表示される", () => {
    render(<EmployeeTable employees={mockEmployees} onEdit={() => {}} />);

    expect(screen.getByText("EMP001")).toBeInTheDocument();
    expect(screen.getByText("EMP002")).toBeInTheDocument();
    expect(screen.getByText("EMP003")).toBeInTheDocument();
  });
});
