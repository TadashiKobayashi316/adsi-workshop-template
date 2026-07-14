import type { Employee } from './types';

const TOKEN_KEY = 'token';
const EMPLOYEE_KEY = 'employee';

export function saveAuth(token: string, employee: Employee): void {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(EMPLOYEE_KEY, JSON.stringify(employee));
}

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function getEmployee(): Employee | null {
  const data = localStorage.getItem(EMPLOYEE_KEY);
  if (!data) return null;
  return JSON.parse(data);
}

export function clearAuth(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(EMPLOYEE_KEY);
}

export function isAuthenticated(): boolean {
  return getToken() !== null;
}
