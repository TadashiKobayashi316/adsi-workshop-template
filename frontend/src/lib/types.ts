export interface Employee {
  id: number;
  employeeCode: string;
  name: string;
  email: string;
  role: 'ADMIN' | 'EMPLOYEE';
  active?: boolean;
  version?: number;
}

export interface LoginResponse {
  token: string;
  employee: Employee;
}

export interface ErrorResponse {
  error: string;
  message: string;
  details?: { field: string; message: string }[];
}

export interface TimeRecord {
  id: number;
  employeeId: number;
  clockType: 'CLOCK_IN' | 'CLOCK_OUT';
  clockTime: string;
  recordDate: string;
  note?: string;
}

export interface DailyTimeRecordsResponse {
  recordDate: string;
  records: TimeRecord[];
}

export interface WorkingTimeResponse {
  recordDate: string;
  totalMinutes: number;
  regularMinutes: number;
  overtimeMinutes: number;
  nightOvertimeMinutes: number;
  breakMinutes: number;
}

export interface DailyAttendanceRow {
  date: string;
  clockIn: string | null;
  clockOut: string | null;
  totalMinutes: number;
  overtimeMinutes: number;
  status: string;
}

export interface MonthlySummary {
  totalWorkingDays: number;
  presentDays: number;
  leaveDays: number;
  totalMinutes: number;
  totalOvertimeMinutes: number;
  totalNightOvertimeMinutes: number;
}

export interface MonthlyAttendanceResponse {
  year: number;
  month: number;
  days: DailyAttendanceRow[];
  summary: MonthlySummary;
}

export interface EmployeeListResponse {
  employees: Employee[];
  total: number;
}

export interface CreateEmployeeRequest {
  employeeCode: string;
  name: string;
  email: string;
  role: 'ADMIN' | 'EMPLOYEE';
}

export interface CreateEmployeeResponse extends Employee {
  temporaryPassword: string;
}

export interface UpdateEmployeeRequest {
  name: string;
  email: string;
  role: 'ADMIN' | 'EMPLOYEE';
  version: number;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface TemporaryPasswordResponse {
  temporaryPassword: string;
}

export interface TodayDashboardResponse {
  date: string;
  summary: { total: number; present: number; absent: number; onLeave: number };
  employees: EmployeeAttendanceStatus[];
}

export interface EmployeeAttendanceStatus {
  id: number;
  name: string;
  status: 'PRESENT' | 'ABSENT' | 'ON_LEAVE';
  clockIn?: string;
  leaveType?: string;
}

export interface LeaveSummaryResponse {
  fiscalYear: number;
  employees: EmployeeLeaveSummary[];
}

export interface EmployeeLeaveSummary {
  id: number;
  name: string;
  paidLeave: { total: number; used: number; remaining: number };
  specialLeave: { total: number; used: number; remaining: number };
}
