# LeetCode 454. 4Sum II — Algorithm Patterns

## 1. Meet-in-the-Middle（折半搜尋）

**核心思想：將多元素組合問題拆成兩組獨立的子問題，再透過查詢合併結果。**

```text
a + b + c + d = 0
(a + b) = -(c + d)
```

```mermaid
flowchart TD
    A["4Sum II"] --> B["nums1 + nums2"]
    A --> C["nums3 + nums4"]
    B --> D["Pair Sum Frequency Map"]
    C --> E["Complement Lookup"]
    D --> E
    E --> F["Accumulate Count"]
    classDef key fill:#dcfce7,stroke:#16a34a,color:#14532d
    class D,E key
```

假設四個陣列長度皆為 `n`：

| 解法 | Time | Auxiliary Space |
|---|---|---|
| Brute Force | O(n⁴) | O(1) |
| Meet-in-the-Middle + HashMap | 平均 O(n²) | O(n²) |

## 2. Frequency Map + Complement Lookup（頻率映射與互補值查詢）

- Key：兩個元素的總和（Pair Sum）。
- Value：產生該總和的 index 組合數量（Count）。

```java
// Build frequency map.
int sum = a + b;
map.put(sum, map.getOrDefault(sum, 0) + 1);

// Count all matching pairs.
int complement = -(c + d);
counter += map.getOrDefault(complement, 0);
```

為什麼是 `counter += count`，而不是 `counter++`？

一組 Pair 可能對應多組符合條件的 Complement Pair，每一組都必須計入答案。

```mermaid
flowchart TD
    A["固定 Pair：1 + (-1) = 0"]
    A --> B["2 + (-2) = 0"]
    A --> C["3 + (-3) = 0"]
    B --> D["合法組合 1"]
    C --> E["合法組合 2"]
    D --> F["map.get(0) = 2"]
    E --> F
    F --> G["counter += 2"]
    classDef key fill:#dcfce7,stroke:#16a34a,color:#14532d
    class F,G key
```

## 3. Store Only Necessary Information（只儲存必要資訊）

先確認題目要求的是存在性、實際組合，還是組合數量，再決定資料結構。

| 需求 | 資料結構 |
|---|---|
| 元素是否存在 | `Set<Integer>` |
| 組合的出現次數 | `Map<Integer, Integer>` |
| 保留所有實際 Pair | `Map<Integer, List<...>>` |

本題只需要計算組合數量，因此不必儲存每一組 Pair。不同 index 產生的相同 Pair Sum 必須累加，而不是去重。

## 4. Loop Invariant（迴圈不變量）

建立 Map 時，每次迭代完成後，`map.get(sum)` 必須等於目前已處理的 Pair 中，該 Sum 的實際出現次數。

```mermaid
flowchart LR
    A["尚未出現：0"] -->|"第一次 +1"| B["Count = 1"]
    B -->|"第二次 +1"| C["Count = 2"]
    C -->|"第三次 +1"| D["Count = 3"]
    classDef key fill:#dcfce7,stroke:#16a34a,color:#14532d
    class B,C,D key
```

```java
map.put(sum, map.getOrDefault(sum, 0) + 1);
```

- `0` 是處理目前 Pair **之前**的預設次數。
- `1` 是第一次處理完成**之後**的次數。
- `+ 1` 必須加在 Value，而不是 Key。

最小反例：四個陣列皆為 `[0]`，正確答案為 `1`。若第一次出現時將 Count 初始化為 `0`，就會少算一組。

## 5. 後續刷題思考框架

| 共同概念 | 思考問題 |
|---|---|
| Meet-in-the-Middle | 能否將組合問題拆成兩半，再合併結果？ |
| Complement Lookup | 能否將搜尋組合轉換成直接查詢？ |
| Frequency Map | 需要知道是否存在，還是存在幾次？ |
| Store Only Necessary Information | 是否只需儲存統計資訊，而非完整組合？ |
| Loop Invariant | 每次更新後，資料結構代表的狀態是否仍然正確？ |

與已完成題目的連結：

| LeetCode | Hash 結構儲存的資訊 |
|---|---|
| 350. Intersection of Two Arrays II | Element → 剩餘次數 |
| 15. 3Sum | 已遍歷的元素（存在性） |
| 454. 4Sum II | Pair Sum → 組合次數 |
