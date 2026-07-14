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
