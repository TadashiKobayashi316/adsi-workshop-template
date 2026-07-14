# API 設計

## 共通仕様

- ベースパス: `/api`
- Content-Type: `application/json`
- 認証: JWT Bearer トークン（Login で取得）
- エラーレスポンス形式:

```json
{
  "error": "ERROR_CODE",
  "message": "ユーザー向けメッセージ",
  "details": [
    { "field": "email", "message": "必須項目です" }
  ]
}
```

- HTTP ステータス:
  - 200: 成功
  - 201: 作成成功
  - 400: バリデーションエラー
  - 401: 未認証
  - 403: 権限不足
  - 404: リソース未発見
  - 409: 競合（楽観ロック失敗等）

---

## 認証 API

### POST /api/auth/login

ログイン。JWT トークンを返す。

**Request:**
```json
{
  "email": "tanaka@example.com",
  "password": "password123"
}
```

**Response (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "employee": {
    "id": 1,
    "employeeCode": "EMP001",
    "name": "田中太郎",
    "email": "tanaka@example.com",
    "role": "EMPLOYEE"
  }
}
```

---

## 打刻 API

### POST /api/time-records/clock-in

出勤打刻。

**Response (201):**
```json
{
  "id": 1,
  "employeeId": 1,
  "clockType": "CLOCK_IN",
  "clockTime": "2026-07-14T09:00:00",
  "recordDate": "2026-07-14"
}
```

### POST /api/time-records/clock-out

退勤打刻。

**Response (201):**
```json
{
  "id": 2,
  "employeeId": 1,
  "clockType": "CLOCK_OUT",
  "clockTime": "2026-07-14T18:00:00",
  "recordDate": "2026-07-14"
}
```

### GET /api/time-records?date={date}

指定日の自分の打刻一覧。

**Response (200):**
```json
{
  "recordDate": "2026-07-14",
  "records": [
    { "id": 1, "clockType": "CLOCK_IN", "clockTime": "2026-07-14T09:00:00" },
    { "id": 2, "clockType": "CLOCK_OUT", "clockTime": "2026-07-14T12:00:00" },
    { "id": 3, "clockType": "CLOCK_IN", "clockTime": "2026-07-14T13:00:00" },
    { "id": 4, "clockType": "CLOCK_OUT", "clockTime": "2026-07-14T18:00:00" }
  ]
}
```

### PUT /api/time-records/{id}

打刻修正（本人 or 管理者）。

**Request:**
```json
{
  "clockTime": "2026-07-14T09:05:00",
  "note": "打刻忘れの修正",
  "version": 0
}
```

**Response (200):**
```json
{
  "id": 1,
  "employeeId": 1,
  "clockType": "CLOCK_IN",
  "clockTime": "2026-07-14T09:05:00",
  "recordDate": "2026-07-14",
  "note": "打刻忘れの修正"
}
```

### GET /api/admin/time-records?employeeId={id}&date={date}

管理者: 特定社員の打刻一覧。

---

## 勤務時間 API

### GET /api/working-time?date={date}

指定日の勤務時間。

**Response (200):**
```json
{
  "recordDate": "2026-07-14",
  "totalMinutes": 480,
  "regularMinutes": 480,
  "overtimeMinutes": 0,
  "nightOvertimeMinutes": 0,
  "breakMinutes": 60
}
```

### GET /api/working-time/monthly?year={year}&month={month}

月次の勤務時間集計。

**Response (200):**
```json
{
  "year": 2026,
  "month": 7,
  "days": [
    {
      "date": "2026-07-01",
      "clockIn": "09:00",
      "clockOut": "18:00",
      "totalMinutes": 480,
      "overtimeMinutes": 0,
      "status": "PRESENT"
    },
    {
      "date": "2026-07-02",
      "clockIn": null,
      "clockOut": null,
      "totalMinutes": 0,
      "overtimeMinutes": 0,
      "status": "PAID_FULL"
    }
  ],
  "summary": {
    "totalWorkingDays": 22,
    "presentDays": 20,
    "leaveDays": 2,
    "totalMinutes": 9600,
    "totalOvertimeMinutes": 120,
    "totalNightOvertimeMinutes": 0
  }
}
```

---

## 休暇 API

### POST /api/leave-requests

休暇申請。過去日の遡及申請も可能。

**Request:**
```json
{
  "leaveType": "PAID_FULL",
  "leaveDate": "2026-07-20",
  "reason": "私用のため"
}
```

**Response (201):**
```json
{
  "id": 1,
  "employeeId": 1,
  "leaveType": "PAID_FULL",
  "leaveDate": "2026-07-20",
  "status": "PENDING",
  "reason": "私用のため",
  "createdAt": "2026-07-14T10:00:00"
}
```

### GET /api/leave-requests?year={year}&month={month}

自分の休暇申請一覧。

### GET /api/leave-balances?fiscalYear={year}

自分の休暇残日数。

**Response (200):**
```json
{
  "fiscalYear": 2026,
  "balances": [
    { "leaveType": "PAID_FULL", "totalDays": 20.0, "usedDays": 3.0, "remainingDays": 17.0 },
    { "leaveType": "SPECIAL", "totalDays": 5.0, "usedDays": 1.0, "remainingDays": 4.0 }
  ]
}
```

### PUT /api/admin/leave-requests/{id}/approve

管理者: 休暇申請を承認。

**Response (200):**
```json
{
  "id": 1,
  "status": "APPROVED",
  "approvedBy": 2,
  "approvedAt": "2026-07-14T11:00:00"
}
```

### PUT /api/admin/leave-requests/{id}/reject

管理者: 休暇申請を却下。

**Request:**
```json
{
  "reason": "業務都合により"
}
```

### GET /api/admin/leave-requests?status=PENDING

管理者: 未承認の申請一覧。

---

## CSV 出力 API

### GET /api/admin/reports/attendance?year={year}&month={month}&employeeId={id}

管理者: 月次勤怠 CSV ダウンロード。

- Content-Type: `text/csv`
- employeeId 省略時は全社員

---

## 管理者ダッシュボード API

### GET /api/admin/dashboard/today

本日の全社員出勤状況。

**Response (200):**
```json
{
  "date": "2026-07-14",
  "summary": {
    "total": 50,
    "present": 42,
    "absent": 5,
    "onLeave": 3
  },
  "employees": [
    { "id": 1, "name": "田中太郎", "status": "PRESENT", "clockIn": "09:00" },
    { "id": 2, "name": "鈴木花子", "status": "ON_LEAVE", "leaveType": "PAID_FULL" },
    { "id": 3, "name": "佐藤次郎", "status": "ABSENT" }
  ]
}
```

### GET /api/admin/dashboard/leave-summary?fiscalYear={year}

全社員の休暇取得状況。

**Response (200):**
```json
{
  "fiscalYear": 2026,
  "employees": [
    {
      "id": 1,
      "name": "田中太郎",
      "paidLeave": { "total": 20.0, "used": 5.0, "remaining": 15.0 },
      "specialLeave": { "total": 5.0, "used": 1.0, "remaining": 4.0 }
    }
  ]
}
```

---

## ユーザー管理 API

### POST /api/admin/employees

管理者: 社員新規登録。

**Request:**
```json
{
  "employeeCode": "EMP051",
  "name": "山田花子",
  "email": "yamada@example.com",
  "role": "EMPLOYEE"
}
```

**Response (201):**
```json
{
  "id": 51,
  "employeeCode": "EMP051",
  "name": "山田花子",
  "email": "yamada@example.com",
  "role": "EMPLOYEE",
  "active": true,
  "temporaryPassword": "xK9m2pLq"
}
```

### GET /api/admin/employees?keyword={keyword}&role={role}&active={active}

管理者: 社員一覧（検索・フィルタ付き）。

**Query Parameters:**
- keyword: 氏名で部分一致検索（任意）
- role: ADMIN / EMPLOYEE で絞り込み（任意）
- active: true / false で絞り込み（任意）

**Response (200):**
```json
{
  "employees": [
    {
      "id": 1,
      "employeeCode": "EMP001",
      "name": "田中太郎",
      "email": "tanaka@example.com",
      "role": "ADMIN",
      "active": true
    }
  ],
  "total": 50
}
```

### GET /api/admin/employees/{id}

管理者: 社員詳細取得。

### PUT /api/admin/employees/{id}

管理者: 社員情報編集。

**Request:**
```json
{
  "name": "山田花子",
  "email": "yamada-new@example.com",
  "role": "ADMIN",
  "version": 0
}
```

### PUT /api/admin/employees/{id}/reset-password

管理者: パスワードリセット。

**Response (200):**
```json
{
  "temporaryPassword": "aB3nRt7w"
}
```

### PUT /api/admin/employees/{id}/deactivate

管理者: 社員無効化。最後の管理者の場合は 409 エラー。

**Response (200):**
```json
{
  "id": 51,
  "active": false
}
```

**Error (409):**
```json
{
  "error": "LAST_ADMIN",
  "message": "最後の管理者は無効化できません"
}
```

### PUT /api/profile/password

社員自身: パスワード変更。

パスワードポリシー: 12文字以上、英大文字・英小文字・数字・記号のうち3種類以上。

**Request:**
```json
{
  "currentPassword": "oldPassword123",
  "newPassword": "NewPassword456!"
}
```

**Response (200):**
```json
{
  "message": "パスワードを変更しました"
}
```

**Error (400) — ポリシー違反:**
```json
{
  "error": "PASSWORD_POLICY_VIOLATION",
  "message": "パスワードは12文字以上で、英大文字・英小文字・数字・記号のうち3種類以上を含めてください"
}
```

---

## エンドポイント一覧

| Method | Path | 認証 | ロール | 機能 |
|--------|------|------|--------|------|
| POST | /api/auth/login | 不要 | — | ログイン |
| POST | /api/time-records/clock-in | 必要 | ALL | 出勤打刻 |
| POST | /api/time-records/clock-out | 必要 | ALL | 退勤打刻 |
| GET | /api/time-records | 必要 | ALL | 自分の打刻一覧 |
| PUT | /api/time-records/{id} | 必要 | ALL | 打刻修正(自分) |
| GET | /api/working-time | 必要 | ALL | 日次勤務時間 |
| GET | /api/working-time/monthly | 必要 | ALL | 月次勤務時間 |
| POST | /api/leave-requests | 必要 | ALL | 休暇申請 |
| GET | /api/leave-requests | 必要 | ALL | 自分の申請一覧 |
| GET | /api/leave-balances | 必要 | ALL | 残日数照会 |
| GET | /api/admin/time-records | 必要 | ADMIN | 社員の打刻一覧 |
| PUT | /api/admin/leave-requests/{id}/approve | 必要 | ADMIN | 休暇承認 |
| PUT | /api/admin/leave-requests/{id}/reject | 必要 | ADMIN | 休暇却下 |
| GET | /api/admin/leave-requests | 必要 | ADMIN | 未承認一覧 |
| GET | /api/admin/reports/attendance | 必要 | ADMIN | CSV 出力 |
| GET | /api/admin/dashboard/today | 必要 | ADMIN | 出勤状況 |
| GET | /api/admin/dashboard/leave-summary | 必要 | ADMIN | 休暇取得状況 |
| POST | /api/admin/employees | 必要 | ADMIN | 社員新規登録 |
| GET | /api/admin/employees | 必要 | ADMIN | 社員一覧(検索) |
| GET | /api/admin/employees/{id} | 必要 | ADMIN | 社員詳細 |
| PUT | /api/admin/employees/{id} | 必要 | ADMIN | 社員情報編集 |
| PUT | /api/admin/employees/{id}/reset-password | 必要 | ADMIN | パスワードリセット |
| PUT | /api/admin/employees/{id}/deactivate | 必要 | ADMIN | 社員無効化 |
| PUT | /api/profile/password | 必要 | ALL | パスワード変更(自分) |
