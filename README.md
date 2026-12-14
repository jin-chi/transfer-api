# transfer-api

口座間の送金と、送金履歴の取得を行う REST API です。

## 使用技術

Java 21 / Spring Boot 4.0.5 / Spring Data JPA / MySQL 8.0 / Docker Compose

## 起動方法

```bash
git clone https://github.com/jin-chi/transfer-api.git
cd transfer-api
cp .env.example .env
docker compose up --build -d
```

`http://localhost:8081` で起動します。起動するたびに、データは初期データ（口座 3 件）に戻ります。

## API

| メソッド | パス | 内容 |
|---|---|---|
| POST | `/transfers` | 送金する |
| GET | `/transfers/{id}` | 送金履歴を取得する |

```bash
# 送金
curl -i -X POST http://localhost:8081/transfers \
  -H "Content-Type: application/json" \
  -d '{"fromAccountId": 1, "toAccountId": 2, "amount": 300}'

# 送金履歴の取得
curl -i http://localhost:8081/transfers/1
```

主なエラー：入力の不備・残高不足は 400、口座や送金履歴が存在しない場合は 404 を返します。

## 設計のポイント

- 口座を ID の昇順で悲観ロックして取得し、同時送金での二重引き落としとデッドロックを防いでいます
- 残高不足の場合も、失敗した送金履歴（`FAILED`）を記録します（`noRollbackFor`）

## 今後の予定

- 送金履歴の検索 API
- 冪等性キーによる二重実行の防止
- 自動テスト
