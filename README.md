# Online Slot Game Backend System

# 線上拉霸遊戲後端系統

## 1. 專案介紹

本專案是一個使用 Java Spring Boot 開發的線上 Slot Game 後端系統，模擬線上拉霸遊戲伺服器的核心功能。

系統包含玩家註冊、登入、錢包系統、儲值、下注、Spin 遊戲邏輯、RNG 加權隨機機制、中獎結算、Wallet 交易紀錄、Jackpot Pool 獎池模組，以及 Bonus / Free Game 免費遊戲模組。

本作品主要用來展示遊戲後端開發中常見的核心功能，例如：

* 遊戲伺服器 API 設計
* 玩家帳號管理
* 錢包與帳務系統
* Spin / RNG 遊戲邏輯
* 遊戲結算流程
* Jackpot Pool 獎池累積
* Bonus / Free Game 機制
* MySQL 資料持久化

---

## 2. 使用技術

| 類別      | 技術                          |
| ------- | --------------------------- |
| 後端框架    | Java Spring Boot            |
| 資料庫     | MySQL                       |
| ORM     | Spring Data JPA / Hibernate |
| 安全性     | Spring Security / BCrypt    |
| API 架構  | RESTful API                 |
| 測試工具    | Postman                     |
| 建置工具    | Maven                       |
| Java 版本 | Java 21                     |

---

## 3. 系統功能

### 3.1 使用者功能

* 玩家註冊
* 玩家登入
* BCrypt 密碼加密
* Email 檢查是否重複
* 註冊時自動建立錢包

### 3.2 Wallet 錢包功能

* 查詢玩家餘額
* 儲值
* 下注扣款
* 中獎派彩
* Wallet 交易紀錄查詢

### 3.3 Slot Game 遊戲功能

* 玩家下注 Spin
* 加權 RNG 產生遊戲符號
* 判斷中獎結果
* 計算中獎倍率
* 更新玩家錢包餘額
* 儲存每局遊戲紀錄

### 3.4 Jackpot Pool 獎池功能

* 每次 Spin 下注時，自動抽 2% 進 Jackpot Pool
* 查詢目前 Jackpot Pool 金額

### 3.5 Bonus / Free Game 功能

* Spin 出現 3 個 SCATTER 時，觸發 Free Game
* 觸發後獲得 5 次免費遊戲
* Free Game 不扣除玩家餘額
* Free Game 中獎時仍可派彩
* 可查詢目前剩餘 Free Game 次數

---

## 4. 系統架構

```text
Client / Postman
      |
      | RESTful API
      v
Spring Boot Game Server
      |
      |-- Auth Module
      |-- Wallet Module
      |-- Slot Game Module
      |-- Jackpot Module
      |-- Free Game Module
      |
      v
MySQL Database
```

---

## 5. 資料庫設計

### 5.1 users

儲存玩家帳號資料。

| 欄位         | 說明          |
| ---------- | ----------- |
| id         | 使用者 ID      |
| email      | 登入 Email    |
| name       | 玩家名稱        |
| password   | BCrypt 加密密碼 |
| role       | 使用者角色       |
| created_at | 建立時間        |

---

### 5.2 wallets

儲存玩家錢包餘額。

| 欄位         | 說明     |
| ---------- | ------ |
| id         | 錢包 ID  |
| user_id    | 使用者 ID |
| balance    | 玩家餘額   |
| updated_at | 更新時間   |

---

### 5.3 wallet_transactions

儲存每一次錢包金額變動紀錄。

| 欄位             | 說明     |
| -------------- | ------ |
| id             | 交易 ID  |
| user_id        | 使用者 ID |
| type           | 交易類型   |
| amount         | 交易金額   |
| balance_before | 交易前餘額  |
| balance_after  | 交易後餘額  |
| created_at     | 建立時間   |

交易類型包含：

```text
DEPOSIT
BET
WIN
FREE_GAME_WIN
```

---

### 5.4 game_rounds

儲存每一局遊戲紀錄。

| 欄位             | 說明      |
| -------------- | ------- |
| id             | 遊戲局 ID  |
| user_id        | 使用者 ID  |
| bet_amount     | 下注金額    |
| win_amount     | 中獎金額    |
| symbols        | Spin 結果 |
| balance_before | 遊戲前餘額   |
| balance_after  | 遊戲後餘額   |
| created_at     | 建立時間    |

---

### 5.5 jackpot_pools

儲存 Jackpot Pool 獎池金額。

| 欄位          | 說明     |
| ----------- | ------ |
| id          | 獎池 ID  |
| pool_amount | 目前獎池金額 |
| updated_at  | 更新時間   |

---

### 5.6 free_game_sessions

儲存玩家 Free Game 狀態。

| 欄位              | 說明                   |
| --------------- | -------------------- |
| id              | Free Game Session ID |
| user_id         | 使用者 ID               |
| remaining_spins | 剩餘免費遊戲次數             |
| status          | ACTIVE / FINISHED    |
| created_at      | 建立時間                 |
| updated_at      | 更新時間                 |

---

## 6. API 文件

### 6.1 測試伺服器

```http
GET /test
```

範例：

```http
GET http://localhost:8080/test
```

回傳：

```text
Slot Game Server is running!
```

---

### 6.2 使用者註冊

```http
POST /auth/register
```

範例：

```http
POST http://localhost:8080/auth/register
```

Request Body：

```json
{
  "email": "player2@example.com",
  "name": "Player Two",
  "password": "123456"
}
```

Response：

```json
{
  "success": true,
  "message": "註冊成功，錢包已建立"
}
```

---

### 6.3 使用者登入

```http
POST /auth/login
```

範例：

```http
POST http://localhost:8080/auth/login
```

Request Body：

```json
{
  "email": "player2@example.com",
  "password": "123456"
}
```

Response：

```json
{
  "success": true,
  "message": "登入成功"
}
```

---

### 6.4 儲值

```http
POST /wallet/deposit
```

範例：

```http
POST http://localhost:8080/wallet/deposit
```

Request Body：

```json
{
  "email": "player2@example.com",
  "amount": 1000
}
```

Response：

```json
{
  "success": true,
  "message": "儲值成功",
  "balance": 1000.00
}
```

---

### 6.5 查詢餘額

```http
GET /wallet/balance
```

範例：

```http
GET http://localhost:8080/wallet/balance?email=player2@example.com
```

Response：

```json
{
  "success": true,
  "message": "查詢成功",
  "balance": 1000.00
}
```

---

### 6.6 查詢 Wallet 交易紀錄

```http
GET /wallet/transactions
```

範例：

```http
GET http://localhost:8080/wallet/transactions?email=player2@example.com
```

Response：

```json
[
  {
    "id": 1,
    "type": "DEPOSIT",
    "amount": 1000.00,
    "balanceBefore": 0.00,
    "balanceAfter": 1000.00,
    "createdAt": "2026-06-12T02:30:10"
  },
  {
    "id": 2,
    "type": "BET",
    "amount": 100.00,
    "balanceBefore": 1000.00,
    "balanceAfter": 900.00,
    "createdAt": "2026-06-12T02:31:20"
  }
]
```

---

### 6.7 Spin 拉霸遊戲

```http
POST /game/spin
```

範例：

```http
POST http://localhost:8080/game/spin
```

Request Body：

```json
{
  "email": "player2@example.com",
  "betAmount": 100
}
```

Response 範例：

```json
{
  "success": true,
  "message": "沒有中獎",
  "symbols": [
    "CHERRY",
    "LEMON",
    "SEVEN"
  ],
  "betAmount": 100,
  "winAmount": 0,
  "balance": 900,
  "freeGameTriggered": false,
  "remainingFreeSpins": 0
}
```

中獎 Response 範例：

```json
{
  "success": true,
  "message": "恭喜中獎",
  "symbols": [
    "CHERRY",
    "CHERRY",
    "CHERRY"
  ],
  "betAmount": 100,
  "winAmount": 300,
  "balance": 1200,
  "freeGameTriggered": false,
  "remainingFreeSpins": 0
}
```

---

### 6.8 查詢遊戲紀錄

```http
GET /game/history
```

範例：

```http
GET http://localhost:8080/game/history?email=player2@example.com
```

Response：

```json
[
  {
    "roundId": 1,
    "betAmount": 100.00,
    "winAmount": 0.00,
    "symbols": "CHERRY,LEMON,SEVEN",
    "balanceBefore": 1000.00,
    "balanceAfter": 900.00,
    "createdAt": "2026-06-12T02:31:20"
  }
]
```

---

### 6.9 查詢 Jackpot Pool

```http
GET /jackpot/pool
```

範例：

```http
GET http://localhost:8080/jackpot/pool
```

Response：

```json
{
  "success": true,
  "message": "查詢成功",
  "poolAmount": 2.00
}
```

---

### 6.10 查詢 Free Game 狀態

```http
GET /game/free-game/status
```

範例：

```http
GET http://localhost:8080/game/free-game/status?email=player2@example.com
```

Response：

```json
{
  "success": true,
  "message": "查詢成功",
  "remainingSpins": 5,
  "status": "ACTIVE"
}
```

---

### 6.11 執行 Free Spin

```http
POST /game/free-spin
```

範例：

```http
POST http://localhost:8080/game/free-spin
```

Request Body：

```json
{
  "email": "player2@example.com"
}
```

Response：

```json
{
  "success": true,
  "message": "Free Game 沒有中獎",
  "symbols": [
    "CHERRY",
    "LEMON",
    "BELL"
  ],
  "betAmount": 0,
  "winAmount": 0,
  "balance": 900,
  "freeGameTriggered": false,
  "remainingFreeSpins": 4
}
```

---

## 7. Spin / RNG 規則

本系統使用加權 RNG 產生 Slot Game 的遊戲符號。

目前符號包含：

```text
CHERRY
LEMON
WATERMELON
BELL
SEVEN
SCATTER
```

RNG 機率設計如下：

| 符號         | 機率  |
| ---------- | --- |
| CHERRY     | 32% |
| LEMON      | 24% |
| WATERMELON | 20% |
| BELL       | 12% |
| SEVEN      | 8%  |
| SCATTER    | 4%  |

每次 Spin 會產生 3 個符號，例如：

```text
CHERRY,LEMON,SEVEN
```

---

## 8. 中獎倍率規則

當 3 個符號相同時，玩家獲得獎金。

| 結果                                 | 倍率           |
| ---------------------------------- | ------------ |
| CHERRY, CHERRY, CHERRY             | 下注金額 x 3     |
| LEMON, LEMON, LEMON                | 下注金額 x 4     |
| WATERMELON, WATERMELON, WATERMELON | 下注金額 x 5     |
| BELL, BELL, BELL                   | 下注金額 x 8     |
| SEVEN, SEVEN, SEVEN                | 下注金額 x 20    |
| SCATTER, SCATTER, SCATTER          | 觸發 Free Game |

---

## 9. Jackpot Pool 規則

每次玩家執行 Spin 時，系統會從下注金額中計算 2% 累積到 Jackpot Pool。

範例：

```text
玩家下注：100
Jackpot Pool 增加：100 x 2% = 2
```

目前版本已實作 Jackpot Pool 累積與查詢功能。

---

## 10. Bonus / Free Game 規則

當玩家普通 Spin 出現：

```text
SCATTER, SCATTER, SCATTER
```

系統會觸發 Free Game，並給玩家：

```text
5 次免費遊戲
```

Free Game 規則：

* Free Game 不扣除玩家餘額
* Free Game 中獎仍會派彩
* 每玩一次 Free Game，剩餘次數減 1
* Free Game 也可能再次觸發額外 Free Game

---

## 11. 如何啟動專案

### 11.1 建立 MySQL 資料庫

請先建立資料庫：

```sql
CREATE DATABASE slot_game_db;
```

---

### 11.2 修改 application.properties

位置：

```text
src/main/resources/application.properties
```

設定 MySQL 帳號密碼：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/slot_game_db?useSSL=false&serverTimezone=Asia/Taipei&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

如果你的 MySQL 密碼不是 `root`，請自行修改。

---

### 11.3 啟動 Spring Boot

使用 IntelliJ IDEA 開啟專案，執行：

```text
SlotGameServerApplication.java
```

或使用 Maven：

```bash
./mvnw spring-boot:run
```

Windows PowerShell：

```powershell
.\mvnw.cmd spring-boot:run
```

---

## 12. 專案亮點

本專案不是單純 CRUD 系統，而是模擬遊戲後端常見的核心流程：

* 帳號系統
* 錢包系統
* 下注扣款
* RNG 遊戲結果產生
* 中獎派彩
* 遊戲紀錄保存
* 錢包交易紀錄
* Jackpot Pool 獎池
* Bonus / Free Game 機制

此專案可作為遊戲後端工程師作品集，展示 Java Spring Boot、MySQL、RESTful API、遊戲邏輯與帳務結算能力。

---

## 13. 未來可擴充功能

未來可以繼續加入：

* JWT 登入驗證
* Redis 快取玩家餘額與排行榜
* WebSocket 即時推送 Spin 結果
* Docker Compose 部署
* Admin 後台管理
* RTP 統計報表
* Jackpot 派發機制
* 高併發下注鎖定機制
* 單元測試與整合測試
