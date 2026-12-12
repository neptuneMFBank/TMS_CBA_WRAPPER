# API updates: POS reports (CBA wrapper) and the TMS backend

Two sets of changes for the frontend:

1. **CBA wrapper:** the POS reports now include each account's **balance as at the report's end date**, **last deposit date** and **last withdrawal date**.
2. **TMS backend (`tms-wrapper`):** new role endpoints, a dispute endpoint, and fixes to endpoints that were failing. Some response fields changed (see [Changed response fields](#changed-response-fields)).

---

## Part 1: CBA wrapper reports

Base path: `/api/v1/reports` on the CBA wrapper.

Both reports take the same date parameters:

| Parameter | Values |
|---|---|
| `period` | `today` (default), `last7days`, `last30days`, `custom` |
| `startDate`, `endDate` | `yyyy-MM-dd`, both required when `period=custom`; inclusive |

The three new values come from core banking's `pos_transaction_summary` RPC (`transactionReport.proto`, `PosTransactionSummary` fields 7 to 9) for each terminal's virtual account:

| Field | Meaning |
|---|---|
| `balanceAsAt` | Book balance at the close of `endDate` (every posting up to and including that day). |
| `lastDepositDate` | `yyyy-MM-dd` of the latest credit on or before `endDate`. `null` if the account has none. |
| `lastWithdrawalDate` | `yyyy-MM-dd` of the latest debit on or before `endDate`. `null` if the account has none. |

They are "as at `endDate`", not limited to the report's period: a deposit made before `startDate` still shows as the last deposit.

### RSM summary: `GET /api/v1/reports/rsm-summary`

One row per terminal.

| Parameter | Required | Notes |
|---|---|---|
| `period`, `startDate`, `endDate` | see above | |
| `rsm` | no | Only terminals of this RSM. |

```
GET /api/v1/reports/rsm-summary?period=custom&startDate=2026-11-01&endDate=2026-11-30
```

```json
{
  "status": 200,
  "message": "report generated successfully",
  "data": {
    "startDate": "2026-11-01",
    "endDate": "2026-11-30",
    "totals": {
      "terminals": 2,
      "totalCardTransaction": 45000.0,
      "cardCharges": 225.0,
      "totalTransfer": 120000.0,
      "transferCharges": 500.0,
      "balanceAsAt": 1700.5
    },
    "rows": [
      {
        "dateTime": "2026-11-01 to 2026-11-30",
        "customerName": "Acme Shop_Till 1",
        "terminalId": "2NEP0001",
        "accountNumber": "6000000001",
        "location": "12 Allen Avenue, Ikeja",
        "terminalStatus": "ACTIVE",
        "cardTransactionCount": 3,
        "totalCardTransaction": 45000.0,
        "cardCharges": 225.0,
        "transferCount": 2,
        "totalTransfer": 120000.0,
        "transferCharges": 500.0,
        "rsm": "RSM-01",
        "balanceAsAt": 1500.5,
        "lastDepositDate": "2026-11-29",
        "lastWithdrawalDate": "2026-11-20"
      }
    ]
  },
  "uri": "",
  "timeStamp": "2026-12-01T10:30:00+01:00",
  "enc": false
}
```

**New:** `rows[].balanceAsAt`, `rows[].lastDepositDate`, `rows[].lastWithdrawalDate` and `totals.balanceAsAt`.

- `totals.balanceAsAt` sums each account's balance **once**, even when several terminals settle into the same account.
- If core banking returns nothing for an account, that row shows `balanceAsAt: 0` and `null` dates, as the other core-banking figures already do.

### Detailed report: `GET /api/v1/reports/detailed`

One row per withdrawal or transfer. The rows are unchanged; the new values are in `totals`.

| Parameter | Required | Notes |
|---|---|---|
| `period`, `startDate`, `endDate` | see above | |
| `terminalId` | no | One terminal. |
| `rsm` | no | Only terminals of this RSM. |
| `transactionType` | no | `WITHDRAWAL` or `TRANSFER`. |

```
GET /api/v1/reports/detailed?period=custom&startDate=2026-11-01&endDate=2026-11-30&terminalId=2NEP0001
```

```json
{
  "status": 200,
  "message": "report generated successfully",
  "data": {
    "startDate": "2026-11-01",
    "endDate": "2026-11-30",
    "totals": {
      "transactions": 5,
      "totalAmount": 165000.0,
      "byStatus": { "SUCCESSFUL": 4, "FAILED": 1 },
      "coreCardTransactionCount": 3,
      "coreTotalCardTransaction": 45000.0,
      "coreCardCharges": 225.0,
      "coreTransferCharges": 500.0,
      "coreBalanceAsAt": 1500.5,
      "coreLastDepositDate": "2026-11-29",
      "coreLastWithdrawalDate": "2026-11-20"
    },
    "rows": [
      {
        "sn": 1,
        "customerName": "Acme Shop_Till 1",
        "terminalId": "2NEP0001",
        "amount": 20000.0,
        "date": "2026-11-29 14:02:11",
        "reference": "2NEP00011790092717100",
        "narration": "POS withdrawal",
        "transactionType": "WITHDRAWAL",
        "transactionStatus": "SUCCESSFUL",
        "rsm": "RSM-01"
      }
    ]
  },
  "uri": "",
  "timeStamp": "2026-12-01T10:30:00+01:00",
  "enc": false
}
```

**New in `totals`:** `coreBalanceAsAt` (sum over the report's accounts), `coreLastDepositDate` and `coreLastWithdrawalDate` (the latest across the report's accounts, or `null`). The `core*` totals only appear when core banking answered.

### Errors (both reports)

| Status | `message` |
|---|---|
| 400 | `startDate and endDate are required for a custom period`, `dates must be in yyyy-MM-dd format`, `endDate cannot be before startDate`, `period must be one of today, last7days, last30days, custom` |
| 500 | `unable to fetch transaction summary from core` (RSM summary only), or the error text |

---

## Part 2: TMS backend (`tms-wrapper`)

Base URL locally: `http://localhost:8083`.

Unless a section says otherwise:
- **Login:** send `Authorization: Bearer <token>` from `POST /authentication` with `{"email": "...", "password": "..."}`.
- **Success replies** are wrapped as `{"responseCode": "200", "responseMessage": "...", "data": ...}`.
- **Error replies** are `{"status": <code>, "message": "..."}`.

### What changed for the frontend

| Endpoint | Before | Now |
|---|---|---|
| Any request with invalid JSON, a missing or wrongly typed query parameter, or a failed field check | 500 "An unexpected error occurred" | **400** with the reason |
| Unknown path / wrong HTTP method | 500 | **404** / **405** |
| `POST /client/create-client` | 500 if `savingsProductId` (or `officeId`) was left out; failed saving the client's TIN row | Works; `officeId` defaults to the head office. **See the one-merchant limit below.** |
| `GET /client/merchant/list` | `totalFilteredRecords` = rows on this page | = total across all pages |
| `GET /staff/all-staff` | `id` was a UUID (null for some staff), unusable with `/staff/by-id`; `role` always null | `id` is the numeric staff ID for `/staff/by-id`; `uuid` added; `role` filled |
| `GET /staff/by-id` | 500 for a staff member without a login; 400 when not found | Works; **404** when not found |
| `POST /staff/update-password` | 500 on a wrong old password; also failed on a successful change | 400 on a wrong old password; changes work |
| `POST /terminals/create-terminal` | 500 when `menuId`/`entityId` missing or the serial number already exists; replied `success: false` | 400 with the reason; `success: true` |
| `POST /terminals/update` | **Overwrote the terminal's wallet ID** with its terminal ID | Wallet is left alone |
| `POST /terminals/create-menu` | Checked the wrong IDs | Rejects unknown payment-type IDs (400); `menuName`, `creatorId`, `menuList` required |
| `POST /terminals/add-menu-list` | Did nothing | Adds one menu item |
| `POST /transactions/business/disputes` | Did nothing | Logs a dispute |
| `GET /transactions/disputes/list` | 500 once any dispute existed | Works; adds `id`, `transactionId`, `terminalId`, `otherReason` |
| Several write endpoints | `success: false` on success | `success: true` |

### Changed response fields

- **`GET /staff/all-staff` and `GET /staff/by-id`:** `id` is now the numeric staff ID as a string (e.g. `"12"`) and is what `/staff/by-id?id=` takes. The previous `id` value is now `uuid`.
- **`GET /transactions/disputes/list`:** new fields `id`, `transactionId`, `terminalId`, `otherReason`. `assignedTo` is `null` until someone is assigned.

### Roles and permissions (new)

These follow the portal's existing request format: every call is a `POST`, and the token can go in the body (`"authorization"`) instead of the header. `tenantId` is ignored. Responses are **not** wrapped in `responseCode/data`; they use fineract's shapes.

| Endpoint | Who | Body `data` | Response |
|---|---|---|---|
| `POST /roles/info` | any logged-in user | none | `[{"id": 1, "name": "Super user", "description": "...", "disabled": false}]` |
| `POST /roles` | admin | `{"name": "Supervisor", "description": "Can approve terminals"}` | `{"resourceId": 2}` |
| `POST /roles/{id}/permissions/info` | any logged-in user | none | role with `permissionUsageData` (below) |
| `POST /roles/{id}/permissions` | admin | `{"permissions": {"CREATE_CLIENT": true, "DELETE_CLIENT": false}}` | `{"resourceId": 2, "changes": {"permissions": {"CREATE_CLIENT": true}}}` |

```json
// POST /roles/2/permissions/info
{ "tenantId": "default", "authorization": "<token>" }

// response
{
  "id": 2, "name": "Supervisor", "description": "Can approve terminals", "disabled": false,
  "permissionUsageData": [
    { "grouping": "portfolio", "code": "CREATE_CLIENT", "entityName": "CLIENT", "actionName": "CREATE", "selected": true }
  ]
}
```

Rules:
- Name and description are required; a duplicate name returns 403.
- An unknown permission code returns 404 and nothing is saved.
- Sending every code with `true`/`false` is fine; only real changes are saved and listed in `changes`.
- Without a token: 403.

### Clients

**`POST /client/create-client`** creates a merchant, agent or business. It starts **pending**.

```json
{
  "legalFormId": 38,
  "fullname": "Acme Shop Ikeja",
  "externalId": "2",
  "officeId": 1,
  "mobileNo": "08030000000",
  "emailAddress": "ikeja@acme.ng",
  "tin": "12345678-0001",
  "incorporationNumber": "RC123456",
  "settlementAcct": "0123456789",
  "settlementBankCode": "090329"
}
```

| Field | Notes |
|---|---|
| `legalFormId` | `2` business, `4` agent, `38` merchant |
| `externalId` | The parent business's client ID; required for merchants and agents |
| `officeId` | Optional; head office when left out |
| `tin` | Needed for the client to be created on core banking |
| `settlementAcct`, `settlementBankCode` | Required for merchants: 10-digit account and the bank's 6-digit NIP code |
| `mobileNo`, `emailAddress` | Must not belong to another client |

Response `data`: `{"data": "<client id>", "message": "Client created successfully", "success": true}`.

**`POST /client/{clientId}/activate`** activates the client and opens its default savings account, after which the CBA wrapper creates it on core banking. The body is optional:

```json
{ "activationDate": "2026-12-01", "tin": "12345678-0001", "savingsProductId": 1, "officeId": 1 }
```

Response `data`: `{"data": "<savings account id>", "message": "Client activated; ...", "success": true}`. For a merchant without a settlement account, the message also asks for one.

**`PUT /client/{clientId}/settlement-account`** adds or changes a merchant's settlement account:

```json
{ "settlementAcct": "0123456789", "settlementBankCode": "090329" }
```

### Terminals

**`POST /terminals/create-terminal`**

```json
{
  "name": "Acme Ikeja Till 1",
  "switchTerminalId": "2NEP0001",
  "serialNo": "PB0123456789",
  "entityId": 6,
  "menuId": 1,
  "staffId": "12",
  "merchantCode": "2NEP0425SL00001",
  "latitude": 6.6018,
  "longitude": 3.3515
}
```

`switchTerminalId`, `serialNo`, `entityId` (the merchant or agent client ID), `menuId` and `staffId` are required. The serial number and terminal ID must be unused.

**`POST /terminals/update`** looks the terminal up by `switchTerminalId` and changes `name`, `latitude`, `longitude`, `merchantCode` or `supervisorsPin`. It no longer touches the wallet.

**`POST /terminals/reassign`** moves a terminal to another merchant or agent. That owner must already be on core banking (activated and synced).

```json
{ "terminalId": "2NEP0001", "serialNo": "PB0123456789", "newEntityId": 9, "terminalName": "Optional new name" }
```

### Menus

| Endpoint | Body |
|---|---|
| `POST /terminals/create-menu-list` | `{"lists": [{"name": "Transfer", "description": "...", "isCashPayment": false, "position": 3}]}` |
| `POST /terminals/add-menu-list` | `{"name": "Airtime", "description": "...", "isCashPayment": false, "position": 4}` (response `data.data` is the new item's ID) |
| `POST /terminals/create-menu` | `{"menuName": "Main menu", "description": "...", "creatorId": 8, "menuList": [1, 3]}`, where `menuList` holds menu item IDs |

### Disputes

**`POST /transactions/business/disputes`**

```json
{ "transactionId": "3", "terminalId": "2NEP0001", "disputeReason": "Customer debited, no value", "otherReason": "" }
```

- `transactionId` and `disputeReason` are required.
- `terminalId` can be the terminal ID or its record ID.
- A second dispute on the same transaction returns 403.
- `note` is accepted but not stored yet.

Response `data`: `{"resourceId": <dispute id>}`.

**`GET /transactions/disputes/list`**

```json
[{ "id": 1, "transactionId": 3, "terminalId": 5, "otherReason": null, "createdDate": "2026-12-01T10:00:34.736461+01:00",
   "code": "100", "assignedTo": null, "disputeReason": "Customer debited, no value" }]
```

`code` is the status: 100 pending, 200 in progress, 300 completed, 400 blocked.

### Staff

| Endpoint | Notes |
|---|---|
| `GET /staff/all-staff?page=0&size=20` | `[{"id": "12", "uuid": null, "firstName": "...", "lastName": "...", "email": "...", "mobileNo": "...", "role": "ADMIN", "joiningDate": "2026-10-14", "active": true, "externalId": null}]` |
| `GET /staff/by-id?id=12` | One staff member; 404 if not found |
| `POST /staff/update-password` | `{"email": "...", "oldPassword": "...", "newPassword": "..."}`; 400 if the old password is wrong |

### Known limits

- **One merchant or agent per business on the current database.** Merchants and agents store the parent business's ID in `m_client.external_id`, and this database still has a unique index on that column. A second merchant or agent under the same business fails with a duplicate error (400 from `create-client`, 403 from `POST /clients`). Fineract dropped this index in its changelog `0018`, and the entity no longer declares it, but the database index must be dropped once by someone with database access:

  ```sql
  ALTER TABLE m_client DROP INDEX UKmu633lu9b6wpcqvkyc57untuw;
  ```

- **The permissions page is empty on the current database:** `m_permission` has no rows. Load fineract's permission list into it to have permissions to assign.
- **Roles don't restrict anything yet:** the TMS backend only checks its ADMIN/STAFF flag. Users can't be given a role from `m_role` yet, and the backend has no `POST /users`.
