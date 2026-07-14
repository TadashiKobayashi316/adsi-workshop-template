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
