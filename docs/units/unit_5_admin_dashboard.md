# Unit 5: 管理者ダッシュボード

## 概要

全社員の本日の出勤状況一覧、有給・特別休暇の取得状況サマリ。

## Phase

D（Unit 1, 3, 4 の完了後。全データを横断参照する）

## 依存

- Unit 0（認証基盤）
- Unit 1（打刻データ → 出勤状況判定）
- Unit 3（休暇データ → 休暇中の社員、取得状況）
- Unit 4（月次集計）

## スコープ

### ユーザーストーリー

- F6-1: 全社員の本日の出勤状況一覧
- F6-2: 有給・特別休暇の取得状況

### Backend

- Controller: AdminDashboardController
- Service: DashboardService
  - 本日の全社員ステータス集計（PRESENT / ABSENT / ON_LEAVE）
  - 全社員の休暇消化サマリ

### Frontend

- 管理者ダッシュボード画面 (S8): 出勤状況サマリ + 社員別リスト、休暇取得状況テーブル

## API

| Method | Path | 説明 |
|--------|------|------|
| GET | /api/admin/dashboard/today | 本日の出勤状況 |
| GET | /api/admin/dashboard/leave-summary?fiscalYear={y} | 休暇取得状況 |

## テーブル

追加マイグレーションなし（既存テーブルを参照のみ）。

## テスト

- DashboardService: 出勤/未出勤/休暇の判定ロジック
- 休暇取得サマリ: 全社員分の集計が正しいこと
- Controller: MockMvc テスト（ADMIN 権限チェック）
- Frontend: ダッシュボードのコンポーネントテスト

## 完了条件

- [ ] 全社員の出勤状況が一覧表示される
- [ ] 休暇取得状況（消化/残）が社員別に表示される
- [ ] ADMIN 以外はアクセス拒否される
- [ ] テスト全パス
