# Unit 2: ユーザー管理

## 概要

管理者による社員の CRUD（登録・編集・無効化・パスワードリセット）と、
社員自身のパスワード変更機能。

## Phase

B（Unit 0 完了後、Unit 1 と並行実装可能）

## 依存

- Unit 0（Employee Entity, 認証基盤, パスワードポリシー）

## スコープ

### ユーザーストーリー

- F7-1: 社員新規登録
- F7-2: 社員情報編集
- F7-3: パスワードリセット（画面表示）
- F7-4: 社員無効化（最後の管理者保護）
- F7-5: 社員一覧（検索・フィルタ）
- F7-6: 自分のパスワード変更

### Backend

- Service interface + impl: EmployeeService
- Controller: AdminEmployeeController, ProfileController
- ビジネスルール:
  - 仮パスワード生成（ポリシー準拠のランダム文字列）
  - 最後の管理者は無効化・降格不可（409 LAST_ADMIN）
  - パスワードポリシー: 12文字以上、3種類以上
  - 無効化された社員はログイン不可（AuthService 連携）

### Frontend

- 社員管理画面 (S10): 一覧テーブル、検索/フィルタ、新規登録モーダル、編集
- パスワード変更画面 (S11): 現在→新パスワード入力

## API

| Method | Path | 説明 |
|--------|------|------|
| POST | /api/admin/employees | 社員新規登録 |
| GET | /api/admin/employees | 社員一覧（検索） |
| GET | /api/admin/employees/{id} | 社員詳細 |
| PUT | /api/admin/employees/{id} | 社員情報編集 |
| PUT | /api/admin/employees/{id}/reset-password | パスワードリセット |
| PUT | /api/admin/employees/{id}/deactivate | 社員無効化 |
| PUT | /api/profile/password | パスワード変更（自分） |

## テーブル

employees テーブルは Unit 0 で作成済み。追加マイグレーションなし。

## テスト

- EmployeeService: 新規登録、編集、無効化（正常系 + 最後の管理者ガード）
- パスワードリセット: 仮パスワードがポリシーを満たすこと
- パスワード変更: 現在パスワード不一致エラー、ポリシー違反エラー
- AdminEmployeeController: MockMvc テスト（権限チェック含む）
- Frontend: 社員一覧テーブルのコンポーネントテスト

## 完了条件

- [ ] 社員の登録・編集・無効化が動作する
- [ ] 最後の管理者を無効化しようとすると 409 エラー
- [ ] 仮パスワードが画面に表示される
- [ ] パスワード変更がポリシーを検証する
- [ ] 無効化された社員がログインできない
- [ ] テスト全パス
