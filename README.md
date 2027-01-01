# transfer-api

口座間の送金と、送金履歴の取得・検索を行う REST API です。

## 使用技術

Java 21 / Spring Boot 4.0.5 / Spring Data JPA / MySQL 8.0 / Docker Compose

## 起動方法

```bash
git clone https://github.com/jin-chi/transfer-api.git
cd transfer-api
cp .env.example .env
docker compose up --build -d
```

`http://localhost:8081` で起動します。起動するたびに、データは初期データ（口座 3 件・検索用の送金履歴 10 件）に戻ります。

## API

| メソッド | パス | 内容 |
|---|---|---|
| POST | `/transfers` | 送金する |
| GET | `/transfers/{id}` | 送金履歴を取得する |
| GET | `/transfers` | 送金履歴を検索する |

```bash
# 送金
curl -i -X POST http://localhost:8081/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId": 1, "toAccountId": 2, "amount": 300}'

# 送金履歴の取得
curl -i http://localhost:8081/transfers/101

# 送金履歴の検索（条件はすべて任意）
curl -i "http://localhost:8081/transfers?accountId=1&status=COMPLETED&executedFrom=2026-12-01&executedTo=2026-12-05&page=0&size=20"
```

検索の条件：`accountId`（送金元または送金先）、`status`、`executedFrom`・`executedTo`（`yyyy-MM-dd`）、`minAmount`・`maxAmount`。ページングは `page`・`size`（上限 100）・`sort` で、既定は `id` の降順です。

主なエラー：入力の不備・残高不足は 400、口座や送金履歴が存在しない場合は 404 を返します。

## 設計のポイント

- 口座を ID の昇順で悲観ロックして取得し、同時送金での二重引き落としとデッドロックを防いでいます
- 残高不足の場合も、失敗した送金履歴（`FAILED`）を記録します（`noRollbackFor`）
- 検索は Specification で条件を組み立て、`@EntityGraph` で口座をまとめて取得して N+1 を防いでいます
- 検索で 0 件の場合は 200 と空の一覧、存在しない 1 件の取得は 404 と使い分けています
- 日付の終わりは「翌日の 0 時より前」で判定し、その日の最後（マイクロ秒）まで含めています

## 今後の予定

- 冪等性キーによる二重実行の防止
- 自動テスト
- 検索用の複合インデックスと、OR 条件の書き換え（`UNION`）の検討