# Android 记账 APP 数据库设计

## 1. 设计目标

这份设计只服务第一版 MVP，目标是：

1. 支持快速新增、编辑、删除记账
2. 支持按月统计收入和支出
3. 支持按分类统计
4. 支持月预算提醒
5. 保持后续可扩展，但不为暂时不用的功能预埋过多复杂度

数据库建议使用 Room，底层为 SQLite。

## 2. 设计原则

### 金额统一用整数保存

不要用 `Float` 或 `Double` 保存金额。

建议使用：

- `amountInCents: Long`

例如：

- 12.34 元保存为 `1234`
- 100 元保存为 `10000`

这样可以避免浮点精度问题。

### 时间统一存时间戳

建议使用：

- `occurredAt: Long`，记录记账发生时间，单位为毫秒
- `createdAt: Long`
- `updatedAt: Long`

统计月度数据时，再由代码层根据时间戳计算年月。

### 类型字段用固定枚举值

建议约定：

- `INCOME`
- `EXPENSE`

不要直接写中文到数据库，避免后续枚举映射麻烦。

## 3. 表结构概览

MVP 建议只建 3 张核心表：

1. `transactions`：记账流水
2. `categories`：分类
3. `budgets`：月预算

## 4. transactions 表

用途：保存每一笔收入或支出。

### 字段定义

| 字段名 | 类型 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | Long | 是 | 主键，自增 |
| type | String | 是 | `INCOME` 或 `EXPENSE` |
| amount_in_cents | Long | 是 | 金额，单位分 |
| category_id | Long | 是 | 关联分类 ID |
| note | String | 否 | 备注 |
| occurred_at | Long | 是 | 记账发生时间 |
| created_at | Long | 是 | 创建时间 |
| updated_at | Long | 是 | 更新时间 |
| is_deleted | Int | 是 | 软删除标记，0 否，1 是 |

### 约束建议

1. `amount_in_cents > 0`
2. `type` 只能是 `INCOME` 或 `EXPENSE`
3. `category_id` 必须关联有效分类

### 索引建议

1. `occurred_at`
2. `category_id`
3. `type`
4. 组合索引：`occurred_at, type`

### 为什么保留 is_deleted

虽然 MVP 可以直接物理删除，但建议一开始就保留 `is_deleted`：

1. 后续支持回收站更容易
2. 出问题时更容易排查
3. 对数据恢复更友好

如果你想把第一版做得更轻，也可以先不加这个字段，直接物理删除。

## 5. categories 表

用途：保存收入和支出的分类信息。

### 字段定义

| 字段名 | 类型 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | Long | 是 | 主键，自增 |
| name | String | 是 | 分类名称 |
| type | String | 是 | `INCOME` 或 `EXPENSE` |
| icon | String | 否 | 图标标识，例如 `food`, `salary` |
| color | String | 否 | 分类颜色，例如 `#FF7849` |
| sort_order | Int | 是 | 排序值 |
| is_default | Int | 是 | 是否系统默认分类 |
| is_deleted | Int | 是 | 是否删除 |
| created_at | Long | 是 | 创建时间 |
| updated_at | Long | 是 | 更新时间 |

### 约束建议

1. 同类型下分类名称尽量唯一
2. 默认分类不允许直接删除，可以只允许隐藏或替换

### 索引建议

1. `type`
2. 组合索引：`type, sort_order`
3. 组合唯一索引：`name, type, is_deleted`

### 默认分类建议

支出分类可以预置：

- 餐饮
- 交通
- 购物
- 日用
- 娱乐
- 医疗
- 住房
- 其他

收入分类可以预置：

- 工资
- 奖金
- 兼职
- 理财
- 其他

## 6. budgets 表

用途：保存月预算。

### 字段定义

| 字段名 | 类型 | 是否必填 | 说明 |
| --- | --- | --- | --- |
| id | Long | 是 | 主键，自增 |
| month_key | String | 是 | 预算所属月份，例如 `2026-03` |
| amount_in_cents | Long | 是 | 预算金额，单位分 |
| warning_threshold_percent | Int | 是 | 预警阈值，例如 `80` |
| created_at | Long | 是 | 创建时间 |
| updated_at | Long | 是 | 更新时间 |

### 约束建议

1. `amount_in_cents > 0`
2. `warning_threshold_percent` 范围建议在 `1` 到 `100`
3. `month_key` 唯一

### 索引建议

1. 唯一索引：`month_key`

## 7. 表关系

关系非常简单：

1. 一个 `Category` 可以对应多条 `Transaction`
2. 一个自然月最多对应一条 `Budget`

可以理解为：

- `categories 1 -> n transactions`
- `budgets` 独立存在，通过 `month_key` 与统计逻辑关联

## 8. MVP 阶段推荐的 Room Entity 设计

### TransactionEntity

建议字段：

```kotlin
id: Long
type: String
amountInCents: Long
categoryId: Long
note: String?
occurredAt: Long
createdAt: Long
updatedAt: Long
isDeleted: Boolean
```

### CategoryEntity

建议字段：

```kotlin
id: Long
name: String
type: String
icon: String?
color: String?
sortOrder: Int
isDefault: Boolean
isDeleted: Boolean
createdAt: Long
updatedAt: Long
```

### BudgetEntity

建议字段：

```kotlin
id: Long
monthKey: String
amountInCents: Long
warningThresholdPercent: Int
createdAt: Long
updatedAt: Long
```

## 9. 关键查询设计

Room/SQL 层至少要支持以下查询：

### 记账相关

1. 新增一笔记账
2. 更新一笔记账
3. 删除一笔记账
4. 按时间倒序获取最近记账列表
5. 获取某月全部记账

### 首页相关

1. 获取今日总支出
2. 获取本月总支出
3. 获取本月总收入
4. 获取最近几笔记账

### 统计页相关

1. 按分类汇总本月支出
2. 按天汇总本月支出
3. 按月汇总最近 6 个月支出

### 预算相关

1. 获取当月预算
2. 保存当月预算
3. 计算本月预算使用比例

## 10. 推荐 DAO 划分

建议至少拆成这 3 个 DAO：

1. `TransactionDao`
2. `CategoryDao`
3. `BudgetDao`

这样模块边界清晰，后续也方便你和朋友分工。

## 11. 推荐目录结构

如果后面你按 `data / domain / ui` 三层来写，数据库相关代码建议先这样放：

```text
app/src/main/java/.../
  data/
    local/
      db/
        AppDatabase.kt
        entity/
          TransactionEntity.kt
          CategoryEntity.kt
          BudgetEntity.kt
        dao/
          TransactionDao.kt
          CategoryDao.kt
          BudgetDao.kt
```

## 12. MVP 阶段不建议现在加入的表

下面这些表暂时不要建：

1. 用户表
2. 账本表
3. 多设备同步表
4. 消息通知历史表
5. 操作日志表

原因很直接：

现在的产品边界还不需要它们，先做会拖慢进度。

## 13. 一个更稳的实现决定

关于预算，建议第一版只做“整月总预算”，不要做“分类预算”。

原因：

1. 统计逻辑明显更简单
2. UI 更容易讲清楚
3. 对小范围用户已经足够

## 14. 开发时的两个硬规则

1. 金额统一使用“分”为单位保存
2. 数据库枚举值和 UI 展示文本分离

这两个决定可以避免后面反复返工。

## 15. 下一步建议

数据库设计定下来之后，下一步就可以做：

1. 创建 Android 项目骨架
2. 按这份文档定义 Room Entity 和 Dao
3. 先打通“新增记账 -> 首页显示 -> 月统计”这条主链路