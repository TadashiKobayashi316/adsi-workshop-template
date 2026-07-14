# Unit 0: 共通基盤

## 概要

プロジェクト骨格の構築。Spring Boot / Next.js プロジェクトの初期化、認証基盤、
共通 Entity・Enum の定義、テスト実行環境の構築を行う。
全 Unit がこの基盤の上に乗る。

## Phase

A（先行実装・他の全 Unit の前提）

## 依存

なし

## スコープ

### Backend

- Spring Boot プロジェクト初期化（Gradle / Maven）
- PostgreSQL 接続設定（application.yml, docker-compose.yml）
- Flyway 設定 + V1: employees テーブル
- Entity: Employee
- Enum: Role, ClockType, LeaveType, LeaveStatus
- Spring Security + JWT 認証基盤（SecurityFilterChain, JwtUtil, AuthController）
- ログイン API: `POST /api/auth/login`
- パスワードポリシー検証ユーティリティ（12文字以上、3種類以上）
- 共通エラーハンドリング（@RestControllerAdvice）
- テスト基盤: JUnit 5 + MockMvc + Testcontainers (PostgreSQL)

### Frontend

- Next.js プロジェクト初期化（TypeScript, Tailwind CSS）
- 共通レイアウト（Navbar, 認証ガード）
- API クライアント（fetch ラッパー + withBasePath + JWT 付与）
- ログイン画面 (S1)
- 共通型定義（types.ts）

### インフラ

- docker-compose.yml（PostgreSQL, 開発用）
- 開発環境セットアップ手順

## API

| Method | Path | 説明 |
|--------|------|------|
| POST | /api/auth/login | ログイン（JWT発行） |

## テーブル

| テーブル | マイグレーション |
|---------|----------------|
| employees | V1__create_employees.sql |

## テスト

- AuthController のユニットテスト（ログイン成功/失敗）
- パスワードポリシー検証のユニットテスト
- JWT トークン生成・検証のユニットテスト
- Testcontainers で DB 接続確認
- Frontend: ログイン画面のコンポーネントテスト

## 完了条件

- [ ] `./gradlew test`（or `mvn test`）が通る
- [ ] `npm run test` が通る
- [ ] docker-compose up で PostgreSQL 起動、アプリ接続可能
- [ ] ログイン API が動作する（正常系・異常系）
- [ ] 認証ガードが未ログイン時にリダイレクトする
