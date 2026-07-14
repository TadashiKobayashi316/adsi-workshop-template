# Unit 4: 月次集計 + CSV 出力

## 概要

月次の勤怠一覧表示（リスト形式）と、管理者向け CSV エクスポート。

## Phase

C（Unit 1 完了後。Unit 3 と並行実装可能）

## 依存

- Unit 0（認証基盤、Employee Entity）
- Unit 1（TimeRecord, WorkingTimeService を利用）

## スコープ

### ユーザーストーリー

- F3-1: 月次勤怠リスト表示
- F3-2: 月合計勤務時間・残業時間
- F5-1: CSV 出力

### Backend

- Service: 月次集計ロジック（WorkingTimeService を日別にループ）
- Controller: MonthlyAttendanceController, AdminReportController
- CSV 出力: 全社員 or 特定社員の月次データを CSV フォーマットで返却
- 月次集計レスポンスに休暇ステータスを含む（Unit 3 の LeaveRequest 参照）
  - Unit 3 未完了の場合は status を PRESENT 固定で仮実装可

### Frontend

- 月次勤怠一覧画面 (S4): 日付リスト、出勤/退勤/勤務時間/残業/備考
- CSV出力画面 (S9): 管理者用、年月選択 + ダウンロードボタン

## API

| Method | Path | 説明 |
|--------|------|------|
| GET | /api/working-time/monthly?year={y}&month={m} | 月次勤務時間 |
| GET | /api/admin/reports/attendance?year={y}&month={m}&employeeId={id} | CSV出力 |

## テーブル

追加マイグレーションなし（time_records, leave_requests を参照のみ）。

## テスト

- 月次集計: 複数日の勤務時間を正しく合算、休日・休暇日の表示
- CSV 出力: フォーマット検証、全社員/特定社員のフィルタ
- Controller: MockMvc テスト
- Frontend: 月次テーブルのコンポーネントテスト

## 完了条件

- [ ] 月次勤怠一覧がリスト形式で表示される
- [ ] 月合計（勤務時間・残業時間）が正しい
- [ ] CSV ダウンロードが動作する
- [ ] テスト全パス
