INSERT INTO accounts (id, account_number, owner_name, balance, version) VALUES
(1, 'ACC-0001', '山田 太郎', 1000, 0),
(2, 'ACC-0002', '佐藤 花子', 500, 0),
(3, 'ACC-0003', '鈴木 一郎', 0, 0);

INSERT INTO transfers (id, from_account_id, to_account_id, amount, status, executed_at, failure_reason) VALUES
(101, 1, 2,  100, 'COMPLETED', '2026-12-01 09:00:00.000000', NULL),
(102, 2, 1,   50, 'COMPLETED', '2026-12-01 18:30:00.000000', NULL),
(103, 1, 3,  300, 'COMPLETED', '2026-12-02 10:00:00.000000', NULL),
(104, 3, 1,  100, 'FAILED',    '2026-12-02 11:00:00.000000', '残高不足'),
(105, 2, 3,  200, 'COMPLETED', '2026-12-03 12:00:00.000000', NULL),
(106, 1, 2, 1000, 'FAILED',    '2026-12-04 08:00:00.000000', '残高不足'),
(107, 2, 1,   10, 'COMPLETED', '2026-12-05 23:59:59.999999', NULL),
(108, 1, 3,   20, 'COMPLETED', '2026-12-06 00:00:00.000000', NULL),
(109, 3, 2,  100, 'FAILED',    '2026-12-07 15:00:00.000000', '残高不足'),
(110, 2, 1,  500, 'COMPLETED', '2026-12-08 09:00:00.000000', NULL);
