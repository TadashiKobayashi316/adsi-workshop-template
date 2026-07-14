# Unit 1: 打刻 + 勤務時間計算

## 概要

出退勤打刻の記録・修正・取得、および日次の勤務時間計算（残業・深夜割増含む）。
MVP の中核機能。

## Phase

B（Unit 0 完了後、Unit 2 と並行実装可能）

## 依存

- Unit 0（Employee Entity, 認証基盤, テスト基盤）

## スコープ

### ユーザーストーリー

- F1-1: 出勤打刻
- F1-2: 退勤打刻
- F1-3: 中抜け（複数ペア）
- F1-4: 本人による打刻修正
- F1-5: 管理者による打刻修正
- F2-1: 日次勤務時間表示
- F2-2: 残業時間表示

### Backend

- Flyway: V2__create_time_records.sql
- Entity: TimeRecord
- Repository: TimeRecordRepository
- Service interface + impl: TimeRecordService, WorkingTimeService
- Controller: TimeRecordController, WorkingTimeController
- ビジネスルール:
  - 出勤中に出勤 → エラー（ALREADY_CLOCKED_IN）
  - 未出勤で退勤 → エラー（NOT_CLOCKED_IN）
  - 休憩控除: 12:00-13:00 固定
  - 残業: 実労働 > 480分 の超過分
  - 深夜割増: 22:00-05:00 は 125%
  - 日付変更線: 05:00
  - 打刻修正: 本人のみ（管理者は admin エンドポイント経由）

### Frontend

- 打刻画面 (S2): 出勤/退勤ボタン、本日の打刻履歴、勤務時間表示
- 日次勤怠画面 (S3): 打刻一覧、修正機能、勤務時間サマリ

## API

| Method | Path | 説明 |
|--------|------|------|
| POST | /api/time-records/clock-in | 出勤打刻 |
| POST | /api/time-records/clock-out | 退勤打刻 |
| GET | /api/time-records?date={date} | 自分の打刻一覧 |
| PUT | /api/time-records/{id} | 打刻修正（本人） |
| GET | /api/working-time?date={date} | 日次勤務時間 |
| GET | /api/admin/time-records?employeeId={id}&date={date} | 管理者: 打刻一覧 |

## テーブル

| テーブル | マイグレーション |
|---------|----------------|
| time_records | V2__create_time_records.sql |

## テスト

- TimeRecordService: 打刻記録（正常系、二重打刻エラー、未出勤退勤エラー）
- WorkingTimeService: 勤務時間計算（通常、中抜け、深夜跨ぎ、休憩控除）
- TimeRecordController: MockMvc テスト
- Repository: @DataJpaTest
- Frontend: 打刻ボタンのコンポーネントテスト

## 完了条件

- [ ] 出勤・退勤が記録される
- [ ] 中抜け（複数ペア）が正しく計算される
- [ ] 深夜勤務の割増が 125% で計算される
- [ ] 打刻修正ができる（本人 + 管理者）
- [ ] テスト全パス
