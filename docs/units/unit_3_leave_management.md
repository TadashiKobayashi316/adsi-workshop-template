# Unit 3: 休暇管理

## 概要

休暇申請・承認ワークフロー、残日数管理、有給繰り越し、代休自動付与。

## Phase

C（Unit 1 完了後。Unit 4 と並行実装可能）

## 依存

- Unit 0（認証基盤、Employee Entity）
- Unit 1（休日出勤検知 → 代休自動付与のトリガー）

## スコープ

### ユーザーストーリー

- F4-1: 休暇申請（遡及申請可能）
- F4-2: 休暇承認/却下
- F4-3: 有給残日数確認

### Backend

- Flyway: V3__create_leave_requests.sql, V4__create_leave_balances.sql
- Entity: LeaveRequest, LeaveBalance
- Repository: LeaveRequestRepository, LeaveBalanceRepository
- Service interface + impl: LeaveService
- Controller: LeaveRequestController, AdminLeaveController
- ビジネスルール:
  - 休暇種別: PAID_FULL(1日), PAID_AM(0.5日), PAID_PM(0.5日), SPECIAL(1日), COMPENSATORY(1日)
  - 残日数不足時は申請エラー
  - 承認時に used_days を加算
  - 遡及申請: 過去日の申請を許可
  - 有給繰り越し: 年度末に未消化分を最大5日翌年度に繰越
  - 代休自動付与: 休日出勤検知時に COMPENSATORY の balance に +1日
  - 代休未取得分は年度末に消滅（時間外勤務扱い）

### Frontend

- 休暇申請画面 (S5): 種別選択、日付、理由入力、残日数表示、申請履歴
- 休暇残日数画面 (S6): 種別ごとの付与/消化/残を表示
- 休暇承認画面 (S7): 管理者用、申請一覧 + 承認/却下ボタン

## API

| Method | Path | 説明 |
|--------|------|------|
| POST | /api/leave-requests | 休暇申請 |
| GET | /api/leave-requests?year={y}&month={m} | 自分の申請一覧 |
| GET | /api/leave-balances?fiscalYear={y} | 残日数照会 |
| PUT | /api/admin/leave-requests/{id}/approve | 承認 |
| PUT | /api/admin/leave-requests/{id}/reject | 却下 |
| GET | /api/admin/leave-requests?status=PENDING | 未承認一覧 |

## テーブル

| テーブル | マイグレーション |
|---------|----------------|
| leave_requests | V3__create_leave_requests.sql |
| leave_balances | V4__create_leave_balances.sql |

## テスト

- LeaveService: 申請（正常系、残日数不足、遡及）、承認/却下、残日数計算
- 代休自動付与: 休日出勤 → balance 加算
- 有給繰越: 年度更新ロジック（繰越5日上限、特別休暇は消滅）
- LeaveRequestController: MockMvc テスト
- Repository: @DataJpaTest
- Frontend: 休暇申請フォームのコンポーネントテスト

## 完了条件

- [ ] 休暇申請→承認→残日数反映が動作する
- [ ] 残日数不足で申請エラーになる
- [ ] 過去日の遡及申請ができる
- [ ] 休日出勤時に代休が自動付与される
- [ ] 年度更新で有給が最大5日繰り越される
- [ ] テスト全パス
