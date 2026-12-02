# LeetCode 15. 3Sum — Algorithm Patterns

> 題目：[15. 3Sum](https://leetcode.com/problems/3sum/)  
> 解法：HashSet + Canonical Representation + Deduplication  
> 筆記目的：提取可應用於其他 LeetCode 題目的中心思想，而非記憶完整解法。

本篇專注於已完成的 HashSet 版本，暫不延伸至 Sorting + Two Pointers 解法。

## 1. Problem Reduction（問題歸約）

**核心思想：將未知的複雜問題，轉換成已經知道如何解決的問題。**

原始問題：

$$
a+b+c=0
$$

固定其中一個元素：

$$
b+c=-a
$$

此時，3Sum 就轉換成了 Two Sum。

```mermaid
flowchart TD
    A["3Sum Problem"] --> B["固定一個元素 a"]
    B --> C["Target = -a"]
    C --> D["Two Sum Problem"]
    D --> E["Complement Lookup"]
    E --> F["HashSet"]
    style D fill:#dcfce7,stroke:#16a34a,color:#14532d
```

這種思維的價值在於，不需要為每一道新題目重新發明解法，而是可以利用已經掌握的演算法。

| 原始問題 | 歸約後的問題 |
| --- | --- |
| Two Sum | 尋找一個互補值 |
| 3Sum | 固定一個元素 + Two Sum |
| 4Sum | 固定兩個元素 + Two Sum |
| K Sum | 逐步固定元素，直到 Two Sum |

### 未來刷題時應該思考

- 這道題目是否與之前解過的題目相似？
- 是否可以透過數學轉換簡化問題？
- 是否可以透過固定某個變數，減少未知變數的數量？

---

## 2. Complement Lookup（互補值查詢）

**核心思想：將尋找符合條件的組合，轉換成查詢某個確定的值是否存在。**

假設：

$$
a+b+c=0
$$

當我們知道 a 和 c 時：

$$
b=-(a+c)
$$

此時不再需要搜尋所有可能的 b，只需要確認 b 是否存在。

```java
int complement = -(nums[i] + nums[k]);

if (seen.contains(complement)) {
    // Found a valid combination.
}
```

```mermaid
flowchart LR
    A["Fixed Value<br/>-1"] --> C["-(-1 + -1) = 2"]
    B["Current Value<br/>-1"] --> C
    C -->|"contains(2)"| S2
    subgraph S["HashSet: seen"]
        direction TB
        S0["0"] ~~~ S1["1"] ~~~ S2["2 ✓"]
    end
    S2 --> D["找到互補值<br/>平均 O(1) Lookup"]
    style A fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    style B fill:#fef3c7,stroke:#d97706,color:#78350f
    style S2 fill:#dcfce7,stroke:#16a34a,color:#14532d
    style D fill:#dcfce7,stroke:#16a34a,color:#14532d
```

*已知兩個元素，直接計算第三個元素，再透過 HashSet 查詢其是否存在。*

這個概念與 LeetCode 350 的 Frequency Map 有共同的思想：

| 題目 | 原始問題 | 轉換後 |
| --- | --- | --- |
| 350. Intersection of Two Arrays II | 尋找相同元素 | 查詢元素剩餘次數 |
| 1. Two Sum | 尋找兩個數字 | 查詢互補值 |
| 15. 3Sum | 尋找三個數字 | 固定元素後查詢互補值 |

**將搜尋（Search）轉換成查詢（Lookup）。**

這是 Hashing 類型題目非常重要的共同概念。

---

## 3. On-the-fly Hashing（邊遍歷、邊建立雜湊資訊）

**核心思想：不需要預先建立所有資訊，而是在遍歷過程中，逐步建立後續搜尋所需要的資訊。**

回顧最初的想法，這是本題解題過程中很重要的一次思維轉換。

### 原始思維：Precomputation（預先計算）

```mermaid
flowchart TD
    A["原始陣列"] --> B["計算所有兩兩組合"]
    B --> C["建立 Pair Sum Map"]
    C --> D["開始查詢"]
    style C fill:#fef3c7,stroke:#d97706,color:#78350f
```

需要 O(n²) 空間儲存所有 Pair。

### 改良思維：On-the-fly Hashing

```mermaid
flowchart TD
    A["讀取目前元素"] --> B["查詢已有資訊"]
    B --> C["處理符合條件的結果"]
    C --> D["將目前元素加入 HashSet"]
    D --> E{"還有下一個元素？"}
    E -->|Yes| A
    E -->|No| F["完成本輪搜尋"]
    style D fill:#dcfce7,stroke:#16a34a,color:#14532d
```

每輪搜尋只需要 O(n) 空間儲存已遍歷的元素，不含結果去重空間。

### 通用程式模板

```java
Set<Integer> seen = new HashSet<>();

for (int num : nums) {
    // 1. Query existing information.

    // 2. Process the result.

    // 3. Update information.
    seen.add(num);
}
```

這個概念並不限於 HashSet，也可以使用 HashMap 儲存不同形式的歷史資訊。

| 題目 | 逐步建立的資訊 |
| --- | --- |
| Two Sum | 已遍歷的元素及 index |
| 3Sum | 已遍歷的候選元素 |
| Contains Duplicate | 已出現的元素 |
| Subarray Sum Equals K | 已出現的 Prefix Sum 及其頻率 |

**未來刷題時應該思考：是否真的需要預先計算所有資訊？還是只需要保留遍歷過程中的必要資訊？**

---

## 4. Loop Invariant（迴圈不變量）

**核心思想：定義並維持一個在每次迴圈開始時都成立的條件，藉此確保演算法的正確性。**

```java
Set<Integer> seen = new HashSet<>();

for (int k = i + 1; k < nums.length; k++) {
    int complement = -(nums[i] + nums[k]);

    if (seen.contains(complement)) {
        // Collect triplet.
    }

    seen.add(nums[k]);
}
```

其中存在一個重要的不變量：每次進入內層迴圈時，`seen` 恰好包含 `i` 與 `k` 之間所有已遍歷的元素值。

$$
\mathrm{seen}=\{nums[j]\mid i<j<k\}
$$

```mermaid
flowchart TB
    subgraph ARR["nums（index 0 ~ 5）"]
        direction LR
        N0["0: -1<br/>固定 i"] ~~~ N1["1: 0"] ~~~ N2["2: 1"] ~~~ N3["3: 2"] ~~~ N4["4: -1<br/>目前 k"] ~~~ N5["5: -4<br/>尚未遍歷"]
    end
    N1 --> S["seen = {0, 1, 2}<br/>合法的 j：i &lt; j &lt; k"]
    N2 --> S
    N3 --> S
    classDef fixed fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef visited fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef current fill:#fef3c7,stroke:#d97706,color:#78350f
    class N0 fixed
    class N1,N2,N3,S visited
    class N4 current
```

*透過維持不變量，自然保證三個元素來自不同的 index。*

因此，操作順序不是隨意決定的。

| 操作順序 | 原因 |
| --- | --- |
| 每輪外層迴圈重新建立 seen | 避免混入不合法的候選元素 |
| 先 contains() | 只查詢之前遍歷過的元素 |
| 再 add() | 讓目前元素成為下一輪的候選元素 |

Loop Invariant 也可以用來理解之前 LeetCode 350 的 Read / Write Pointers。

| Pattern | Loop Invariant |
| --- | --- |
| HashSet | seen 包含已遍歷的合法元素 |
| Frequency Map | count 代表尚未消耗的元素次數 |
| Read / Write Pointers | write 前方都是已確認的結果 |
| Binary Search | 尚未排除的答案必須位於搜尋範圍內 |

**Loop Invariant 不是特定的解題技巧，而是一種理解、設計與驗證演算法正確性的思維。**

---

## 5. Canonical Representation + Deduplication（標準化表示與去重）

**核心思想：先將邏輯上等價的資料轉換成統一格式，再利用資料結構消除重複。**

本題的問題在於：

```text
[-1, 0, 1]
[0, 1, -1]
[1, -1, 0]
```

數學上是相同的組合，但程式中是不同的 List（順序不同）。

因此，不能單純依靠 HashSet 去重，必須先定義什麼是「相同的答案」。

```mermaid
flowchart TD
    A["[-1, 0, 1]"] --> D["Sort"]
    B["[0, 1, -1]"] --> D
    C["[1, -1, 0]"] --> D
    D --> E["[-1, 0, 1]<br/>Canonical Form"]
    E --> F["HashSet"]
    F --> G["[-1, 0, 1]<br/>只保留一組結果"]
    style D fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    style E fill:#dcfce7,stroke:#16a34a,color:#14532d
    style F fill:#dcfce7,stroke:#16a34a,color:#14532d
    style G fill:#dcfce7,stroke:#16a34a,color:#14532d
```

### 通用程式模板

```java
Set<List<Integer>> uniqueResults = new HashSet<>();

// Canonical Representation
Collections.sort(result);

// Deduplication
uniqueResults.add(result);
```

注意：`result` 必須是可排序的 List，且加入 HashSet 後不應再修改其內容，以免影響 `equals()` / `hashCode()` 的行為。

標準化表示不一定是排序，也可以根據題目特性使用不同的轉換方式。

| 資料類型 | 標準化方式 |
| --- | --- |
| 不考慮順序的數字組合 | Sorting |
| Anagram 字串 | Sorting / Frequency Array |
| 不考慮方向的邊 | Min / Max |
| 不區分大小寫的字串 | Lowercase（依題目規則） |

例如 Group Anagrams：

```text
eat → aet
tea → aet
ate → aet
```

雖然原始資料不同，但轉換後具有相同的表示方式，因此可以進行分組。

**先定義資料的等價關係，再決定如何表示及比較資料。**

---

## 6. 中心思想總結

```mermaid
flowchart TD
    A["3Sum Problem"] --> B["Problem Reduction"]
    B --> C["Two Sum Problem"]
    C --> D["Complement Lookup"]
    D --> E["On-the-fly Hashing"]
    E --> F["Loop Invariant"]
    F --> G["Valid Triplets"]
    G --> H["Canonical Representation"]
    H --> I["Deduplication"]
    I --> J["Unique Results"]
    classDef strategy fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef correctness fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef result fill:#dcfce7,stroke:#16a34a,color:#14532d
    class B,D,E strategy
    class F correctness
    class H,I result
```

| Concept | 核心思想 | 解決的問題 |
| --- | --- | --- |
| Problem Reduction | 將未知問題轉換成已知問題 | 問題太複雜 |
| Complement Lookup | 將搜尋轉換成查詢 | 重複搜尋 |
| On-the-fly Hashing | 邊遍歷、邊建立必要資訊 | 預先計算成本過高 |
| Loop Invariant | 維持演算法成立的條件 | 正確性 |
| Canonical Representation | 統一等價資料的表示方式 | 資料比較 |
| Deduplication | 消除重複的結果 | 答案唯一性 |

## 7. 後續刷題的通用思考框架

當遇到一道新的 LeetCode 題目時，可以問自己：

1. **Problem Reduction**：能否將這道題目轉換成已經解過的問題？
2. **Complement Lookup**：能否透過數學關係，將組合搜尋轉換成直接查詢？
3. **On-the-fly Hashing**：能否避免預先計算，只記錄必要的歷史資訊？
4. **Loop Invariant**：每次迴圈開始時，哪些條件必須始終成立？
5. **Canonical Representation**：不同的資料是否在邏輯上代表相同的事物？
6. **Deduplication**：如何有效地識別並消除重複？

---

## 8. 與 LeetCode 350 的知識累積

| Algorithm Pattern | LC 350 | LC 15（第一版） |
| --- | :---: | :---: |
| Hashing | ✓ | ✓ |
| Frequency Map | ✓ | |
| Search Space Reduction | ✓ | ✓ |
| Sorting + Two Pointers | ✓ | |
| Read / Write Pointers | ✓ | |
| Problem Reduction | | ✓ |
| Complement Lookup | | ✓ |
| On-the-fly Hashing | | ✓ |
| Loop Invariant | ✓ | ✓ |
| Canonical Representation | | ✓ |
| Deduplication | | ✓ |

### 值得獨立建立筆記的新增概念

- **Problem Reduction**：如何利用已知問題解決未知問題。
- **On-the-fly Hashing**：如何避免不必要的預先計算與儲存。
- **Canonical Representation + Deduplication**：如何定義、識別及消除等價資料。

至於 **Loop Invariant**，可以將它歸類為更底層的演算法設計與正確性驗證知識，而不是單純的 LeetCode Pattern，因為幾乎所有迭代型演算法都可以透過這個概念來理解。
