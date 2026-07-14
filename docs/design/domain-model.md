# ドメインモデル設計

## ドメイン概要図

```
┌─────────────────────────────────────────────────────────┐
│                   勤怠管理ドメイン                         │
├─────────────┬──────────────┬──────────────┬─────────────┤
│  社員管理    │   打刻管理    │  勤務時間計算  │  休暇管理    │
│             │              │              │             │
│ Employee    │ TimeRecord   │ WorkingTime  │ LeaveRequest│
│ (Entity)   │ (Entity)     │ (VO)         │ (Entity)    │
│             │              │              │             │
│             │ ClockType    │ OvertimeCalc │ LeaveType   │
│             │ (Enum)       │ (Service)    │ (Enum)      │
│             │              │              │             │
│             │              │              │ LeaveBalance│
│             │              │              │ (Entity)    │
└─────────────┴──────────────┴──────────────┴─────────────┘
```

## Entity

### Employee（社員）

| フィールド | 型 | 説明 |
|-----------|---|------|
| id | Long | PK、自動採番 |
| employeeCode | String | 社員コード（一意） |
| name | String | 氏名 |
| email | String | メールアドレス（ログインID） |
| password | String | ハッシュ化パスワード |
| role | Role (Enum) | ADMIN / EMPLOYEE |
| active | boolean | 有効フラグ |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック用 |

### TimeRecord（打刻記録）

| フィールド | 型 | 説明 |
|-----------|---|------|
| id | Long | PK、自動採番 |
| employeeId | Long | FK → Employee |
| clockType | ClockType (Enum) | CLOCK_IN / CLOCK_OUT |
| clockTime | LocalDateTime | 打刻日時 |
| recordDate | LocalDate | 勤務日（日付変更線: 05:00） |
| note | String | 修正理由等（任意） |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック用 |

- 1日に複数ペア（中抜け対応）
- clockType の出勤/退勤は交互に記録される想定

### LeaveRequest（休暇申請）

| フィールド | 型 | 説明 |
|-----------|---|------|
| id | Long | PK、自動採番 |
| employeeId | Long | FK → Employee |
| leaveType | LeaveType (Enum) | 休暇種別 |
| leaveDate | LocalDate | 休暇日 |
| status | LeaveStatus (Enum) | PENDING / APPROVED / REJECTED |
| approvedBy | Long | FK → Employee（承認者） |
| approvedAt | LocalDateTime | 承認日時 |
| reason | String | 申請理由 |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック用 |

### LeaveBalance（休暇残日数）

| フィールド | 型 | 説明 |
|-----------|---|------|
| id | Long | PK、自動採番 |
| employeeId | Long | FK → Employee |
| leaveType | LeaveType (Enum) | 対象休暇種別 |
| fiscalYear | int | 年度（例: 2026） |
| totalDays | BigDecimal | 付与日数（繰越分含む） |
| usedDays | BigDecimal | 消化日数 |
| carriedOverDays | BigDecimal | 前年度からの繰越日数（有給のみ、最大5日） |
| createdAt | LocalDateTime | 作成日時 |
| updatedAt | LocalDateTime | 更新日時 |
| version | Long | 楽観ロック用 |

## Value Object

### WorkingTime（勤務時間）

| フィールド | 型 | 説明 |
|-----------|---|------|
| totalMinutes | int | 総勤務時間（分） |
| regularMinutes | int | 所定内勤務時間（分） |
| overtimeMinutes | int | 残業時間（分） |
| nightOvertimeMinutes | int | 深夜残業時間（分） |
| breakMinutes | int | 休憩時間（分） |

計算ロジック:
- 実労働時間 = 出勤〜退勤の合計 − 休憩（12:00-13:00 に重なる分）
- 残業 = 実労働時間 − 所定労働時間(480分)
- 深夜残業 = 22:00〜05:00 に含まれる勤務時間（割増 125%）
- 休日出勤 = 土日祝の勤務。代休が自動付与される。代休未取得の場合は時間外勤務扱い

## Enum

### Role
- `ADMIN` — 管理者
- `EMPLOYEE` — 一般社員

### ClockType
- `CLOCK_IN` — 出勤
- `CLOCK_OUT` — 退勤

### LeaveType
- `PAID_FULL` — 有給（全休）
- `PAID_AM` — 有給（午前半休）
- `PAID_PM` — 有給（午後半休）
- `SPECIAL` — 特別休暇
- `COMPENSATORY` — 代休

### LeaveStatus
- `PENDING` — 申請中
- `APPROVED` — 承認済み
- `REJECTED` — 却下

## Repository（interface）

| Repository | 主なメソッド |
|-----------|------------|
| EmployeeRepository | findByEmail, findById, findAll |
| TimeRecordRepository | findByEmployeeIdAndRecordDate, findByEmployeeIdAndRecordDateBetween |
| LeaveRequestRepository | findByEmployeeId, findByStatus, findByEmployeeIdAndLeaveDateBetween |
| LeaveBalanceRepository | findByEmployeeIdAndFiscalYear, findByEmployeeIdAndLeaveTypeAndFiscalYear |

## ビジネスルール

### パスワードポリシー
- 12文字以上
- 英大文字・英小文字・数字・記号のうち3種類以上を含む
- 仮パスワード（新規登録・リセット時）はポリシーを満たすランダム文字列を生成し、画面表示のみで伝達

### 管理者保護
- 有効な管理者が1名のみの場合、その管理者の無効化（deactivate）を禁止する
- ロール変更で最後の管理者を EMPLOYEE に降格することも禁止する

### 有給繰り越し
- 年度末（3月末）時点の未消化有給を、最大5日まで翌年度に繰り越す
- 繰り越し分は翌年度の totalDays に加算（例: 新規付与20日 + 繰越5日 = 25日）
- 特別休暇は繰り越し不可（年度末に消滅）

### 代休
- 休日（土日祝）に出勤打刻があった場合、代休が自動付与される（LeaveBalance に +1日）
- 代休の取得は任意。取得しない場合は時間外勤務扱いとし、残業代が発生する
- 代休の有効期限: 発生から同年度末まで

### 休暇申請
- 過去日の休暇申請（遡及申請）は可能

## Service

| Service | 責務 |
|---------|------|
| AuthService | ログイン認証、トークン発行、パスワードポリシー検証 |
| TimeRecordService | 打刻の記録・修正・取得 |
| WorkingTimeService | 勤務時間の計算（日次・月次）、休日出勤検知 |
| LeaveService | 休暇申請・承認・残日数管理・繰越計算・代休自動付与 |
| EmployeeService | 社員の CRUD・管理者保護チェック |

## 依存方向

```
Controller → Service (interface) → Repository (interface) → Entity
                                 → Value Object (計算結果)
```
