export interface Employee {
  id: number;
  employeeCode: string;
  name: string;
  email: string;
  role: 'ADMIN' | 'EMPLOYEE';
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
