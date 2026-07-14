# DB 設計

## ER 図

```
┌──────────────────┐       ┌──────────────────────┐
│    employees     │       │    time_records      │
├──────────────────┤       ├──────────────────────┤
│ id (PK)          │──┐    │ id (PK)              │
│ employee_code    │  │    │ employee_id (FK)     │──┐
│ name             │  │    │ clock_type           │  │
│ email (UNIQUE)   │  │    │ clock_time           │  │
│ password         │  │    │ record_date          │  │
│ role             │  │    │ note                 │  │
│ active           │  │    │ created_at           │  │
│ created_at       │  │    │ updated_at           │  │
│ updated_at       │  │    │ version              │  │
│ version          │  │    └──────────────────────┘  │
└──────────────────┘  │                              │
         │            │    ┌──────────────────────┐  │
         │            │    │   leave_requests     │  │
         │            │    ├──────────────────────┤  │
         │            ├───→│ id (PK)              │  │
         │            │    │ employee_id (FK)     │──┘
         │            │    │ leave_type           │
         │            │    │ leave_date           │
         │            │    │ status               │
         │            │    │ approved_by (FK)     │──→ employees.id
         │            │    │ approved_at          │
         │            │    │ reason               │
         │            │    │ created_at           │
         │            │    │ updated_at           │
         │            │    │ version              │
         │            │    └──────────────────────┘
         │            │
         │            │    ┌──────────────────────┐
         │            │    │   leave_balances     │
         │            │    ├──────────────────────┤
         │            └───→│ id (PK)              │
         │                 │ employee_id (FK)     │
         │                 │ leave_type           │
         │                 │ fiscal_year          │
         │                 │ total_days           │
         │                 │ used_days            │
         │                 │ created_at           │
         │                 │ updated_at           │
         │                 │ version              │
         │                 └──────────────────────┘
         │
         └─── 1:N の関連
```

## テーブル定義

### employees

| カラム | 型 | 制約 | 説明 |
|--------|---|------|------|
| id | BIGSERIAL | PK | |
| employee_code | VARCHAR(20) | NOT NULL, UNIQUE | 社員コード |
| name | VARCHAR(100) | NOT NULL | 氏名 |
| email | VARCHAR(255) | NOT NULL, UNIQUE | メール（ログインID） |
| password | VARCHAR(255) | NOT NULL | BCrypt ハッシュ |
| role | VARCHAR(20) | NOT NULL | ADMIN / EMPLOYEE |
| active | BOOLEAN | NOT NULL, DEFAULT true | 有効フラグ |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

インデックス:
- `idx_employees_email` ON email
- `idx_employees_employee_code` ON employee_code

### time_records

| カラム | 型 | 制約 | 説明 |
|--------|---|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| clock_type | VARCHAR(20) | NOT NULL | CLOCK_IN / CLOCK_OUT |
| clock_time | TIMESTAMP | NOT NULL | 打刻日時 |
| record_date | DATE | NOT NULL | 勤務日 |
| note | VARCHAR(500) | | 修正理由等 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

インデックス:
- `idx_time_records_employee_date` ON (employee_id, record_date)
- `idx_time_records_record_date` ON record_date

### leave_requests

| カラム | 型 | 制約 | 説明 |
|--------|---|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| leave_type | VARCHAR(20) | NOT NULL | PAID_FULL / PAID_AM / PAID_PM / SPECIAL / COMPENSATORY |
| leave_date | DATE | NOT NULL | 休暇日 |
| status | VARCHAR(20) | NOT NULL, DEFAULT 'PENDING' | PENDING / APPROVED / REJECTED |
| approved_by | BIGINT | FK → employees(id) | 承認者 |
| approved_at | TIMESTAMP | | 承認日時 |
| reason | VARCHAR(500) | | 申請理由 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

インデックス:
- `idx_leave_requests_employee_date` ON (employee_id, leave_date)
- `idx_leave_requests_status` ON status

制約:
- UNIQUE (employee_id, leave_date) — 同日に複数申請を防止

### leave_balances

| カラム | 型 | 制約 | 説明 |
|--------|---|------|------|
| id | BIGSERIAL | PK | |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | |
| leave_type | VARCHAR(20) | NOT NULL | PAID_FULL / SPECIAL |
| fiscal_year | INTEGER | NOT NULL | 年度 |
| total_days | DECIMAL(4,1) | NOT NULL | 付与日数（繰越分含む） |
| used_days | DECIMAL(4,1) | NOT NULL, DEFAULT 0 | 消化日数 |
| carried_over_days | DECIMAL(4,1) | NOT NULL, DEFAULT 0 | 前年度からの繰越日数（最大5.0） |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |

インデックス:
- `idx_leave_balances_employee_year` ON (employee_id, fiscal_year)

制約:
- UNIQUE (employee_id, leave_type, fiscal_year)
- CHECK (used_days <= total_days)
- CHECK (carried_over_days <= 5.0)

## 初期データ

毎年4月に管理者またはバッチで以下を付与:
- 有給: 20.0 日 + 前年度繰越（最大5日） (leave_type = 'PAID_FULL')
- 特別休暇: 5.0 日（繰越なし） (leave_type = 'SPECIAL')

## 年度更新ロジック（毎年4月実行）

1. 前年度の有給残日数を計算: remaining = total_days - used_days
2. 繰越日数を決定: carried_over = MIN(remaining, 5.0)
3. 新年度レコード作成: total_days = 20.0 + carried_over, carried_over_days = carried_over
4. 特別休暇は繰越なし: total_days = 5.0, carried_over_days = 0

## 代休自動付与ロジック

- 土日祝に time_records の CLOCK_IN が記録された場合:
  - leave_balances の COMPENSATORY に +1.0 日を加算
  - 代休は年度末に未取得分が消滅（残業代として処理）

## Flyway マイグレーション計画

| ファイル | 内容 |
|---------|------|
| V1__create_employees.sql | employees テーブル |
| V2__create_time_records.sql | time_records テーブル |
| V3__create_leave_requests.sql | leave_requests テーブル |
| V4__create_leave_balances.sql | leave_balances テーブル |
| V5__insert_initial_data.sql | 管理者ユーザー等の初期データ |
