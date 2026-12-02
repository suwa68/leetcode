# LeetCode 447. Number of Boomerangs — 解題思維與變形練習

> 重點不是記住 Frequency Map 的寫法，而是從暴力解找出重複工作，將列舉問題轉換成分組計數問題。

- 題目：[447. Number of Boomerangs](https://leetcode.com/problems/number-of-boomerangs/)
- 核心概念：Group by Shared Property、Counting Instead of Enumeration、State Scope、Frequency Map
- 延伸練習：相同餘數配對、總和可被 3 整除的配對

## 1. 理解題意：固定中心點

給定二維座標，計算滿足下列條件的有序三元組 `(i, j, k)` 數量：

- 三個 index 互不相同。
- `distance(i, j) == distance(i, k)`。
- `(i, j, k)` 與 `(i, k, j)` 分別計算。

`i` 是參考中心，`j`、`k` 是等距的候選點；不要求特定形狀，也不在乎 `j` 到 `k` 的距離。

```mermaid
flowchart LR
    J["j: (0,0)"] ---|"距離 = 1"| I["i: (1,0)"]
    I ---|"距離 = 1"| K["k: (2,0)"]
    classDef center fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef match fill:#dcfce7,stroke:#16a34a,color:#14532d
    class I center
    class J,K match
```

以 `points = [[0,0], [1,0], [2,0]]` 為例：

| 中心點 i | 到其他兩點的距離平方 | Boomerangs |
|---|---|---:|
| (0,0) | 1、4 | 0 |
| (1,0) | 1、1 | 2 |
| (2,0) | 4、1 | 0 |
| 合計 | | 2 |

**誰當 i 很重要。** 每個點都必須輪流成為中心，搜尋範圍是除了 i 以外的所有點，而不是只有 i 後方的點（與 3Sum 不同）。

### Squared Distance（距離平方）

只需要判斷距離是否相等，因此不必計算平方根。

```java
private int distanceSquared(int[] a, int[] b) {
    int dx = a[0] - b[0];
    int dy = a[1] - b[1];
    return dx * dx + dy * dy;
}
```

使用整數距離平方，可避免浮點數精度問題；本題座標範圍適合使用 `int`。

## 2. 從暴力解推導最佳化

### Step 1：Brute Force（暴力解）

```java
int ans = 0;
for (int i = 0; i < points.length; i++) {
    for (int j = 0; j < points.length; j++) {
        for (int k = 0; k < points.length; k++) {
            if (i != j && i != k && j != k
                    && distanceSquared(points[i], points[j])
                    == distanceSquared(points[i], points[k])) {
                ans++;
            }
        }
    }
}
```

Time: O(n³)；Auxiliary Space: O(1)。

### Step 2：Identify Redundant Work（找出重複工作）

固定 i 後，暴力解反覆計算距離，也反覆比較具有相同距離的點。

即使預先計算距離，逐一比較 j 和 k 仍然需要 O(n²)（每個中心）。

真正的最佳化是：**相同距離的點已經具有相同特徵，不必再逐一比較。**

### Step 3：Group by Shared Property（依共同特徵分組）

固定某中心 i，假設其他六個點的距離平方分別是 `1, 1, 1, 1, 4, 4`。

```mermaid
flowchart TD
    I["固定中心 i"] --> A["距離² = 1：A、B、C、D"]
    I --> B["距離² = 4：E、F"]
    A --> C["count = 4"]
    B --> D["count = 2"]
    C --> E["4 × 3 = 12"]
    D --> F["2 × 1 = 2"]
    E --> G["此中心共 14 組"]
    F --> G
    classDef group fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef count fill:#dcfce7,stroke:#16a34a,color:#14532d
    class A,B group
    class E,F,G count
```

Frequency Map：

| Key：距離平方 | Value：點的數量 |
|---:|---:|
| 1 | 4 |
| 4 | 2 |

題目只要求數量，因此不需要保留座標或實際配對。

### Step 4：Counting Instead of Enumeration（計數取代列舉）

同一組有 c 個點，選 j 有 c 種可能，選 k 剩下 c - 1 種可能。

$$
P(c,2)=c(c-1)
$$

例如 A、B、C 三點等距：`(A,B)`、`(B,A)`、`(A,C)`、`(C,A)`、`(B,C)`、`(C,B)`，共 6 組。

```mermaid
flowchart LR
    A["等距點 A、B、C"] --> B["選第一個點：3 種"]
    B --> C["選第二個點：2 種"]
    C --> D["3 × 2 = 6"]
    classDef result fill:#dcfce7,stroke:#16a34a,color:#14532d
    class D result
```

**不需要產生所有答案，只要知道每組的數量，就能直接計算答案。**

## 3. 實作時的錯誤：State Scope（狀態作用範圍）

原本將 `counterMap` 宣告在外層迴圈外面，最後才計算排列數，導致不同中心的距離被混合。

以 `[[0,0],[1,0],[2,0]]` 為例：

| 中心 | 正確的局部 Frequency Map | 答案 |
|---|---|---:|
| A | 1 → 1、4 → 1 | 0 |
| B | 1 → 2 | 2 |
| C | 1 → 1、4 → 1 | 0 |
| 錯誤：合併所有中心 | 1 → 4、4 → 2 | 14（錯誤） |

```mermaid
flowchart TD
    A["固定中心 i"] --> B["建立新的 Frequency Map"]
    B --> C["統計其他點的距離平方"]
    C --> D["每組計算 c × (c - 1)"]
    D --> E["累加至全域 ans"]
    E --> F{"還有下一個中心？"}
    F -->|Yes| A
    F -->|No| G["Return ans"]
    classDef local fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef global fill:#dcfce7,stroke:#16a34a,color:#14532d
    class B,C local
    class E,G global
```

- Local State：`counterMap`，只對當前中心有效。
- Global Accumulator：`ans`，累積所有中心的結果（此處「全域」是相對於外層迴圈，不是 Java 全域變數）。
- Loop Invariant：處理目前中心的過程中，Map 的 Count 只代表該中心已處理的其他點中具有該距離的點數。

### Java 核心實作

```java
public int numberOfBoomerangs(int[][] points) {
    int ans = 0;

    for (int i = 0; i < points.length; i++) {
        Map<Integer, Integer> counterMap = new HashMap<>();

        for (int j = 0; j < points.length; j++) {
            if (i == j) {
                continue;
            }

            int d = distanceSquared(points[i], points[j]);
            counterMap.put(d, counterMap.getOrDefault(d, 0) + 1);
        }

        for (int count : counterMap.values()) {
            ans += count * (count - 1);
        }
    }
    return ans;
}
```

此處沿用前面的 `distanceSquared` 方法；使用 `java.util.Map`、`java.util.HashMap`。

Map 遍歷：需要 Key 與 Value 時使用 `entrySet()`；只需要 Count 時使用 `values()`。

| Approach | Time | Auxiliary Space |
|---|---|---|
| Brute Force | O(n³) | O(1) |
| Frequency Map + Counting | 平均 O(n²) | O(n) |

每輪 Map 最多 n - 1 個 Key，同時只需要保留當前中心的 Map。

---

## 4. 變形題一：相同餘數的數字配對

給定：

```java
int[] nums = {1, 4, 7, 2, 5, 8, 3};
```

計算滿足 `i != j` 且 `nums[i] % 3 == nums[j] % 3` 的有序 index 配對數量。交換 i、j 視為不同答案。本例為非負整數。

### 自行推導過程

| 問題 | 推導與修正 |
|---|---|
| 暴力解 | Double for loop，逐一比較餘數 |
| 原本條件的錯誤 | 應比較 `nums[i] % 3`，不是 `i % 3` |
| 重複工作 | 重複取餘數；更重要的是反覆比較相同特徵的元素 |
| 必要資訊 | Key = 餘數，Value = Count |
| 避免列舉 | 每組直接計算有序配對數 `c * (c - 1)`，不是單純 C(c,2) |
| 複雜度 | O(n) 時間、O(1) 空間（原本估計 O(n) 空間，可再縮緊） |

```mermaid
flowchart LR
    A["1、4、7、2、5、8、3"] --> B["依 mod 3 分組"]
    B --> C["餘數 0：3，count = 1"]
    B --> D["餘數 1：1、4、7，count = 3"]
    B --> E["餘數 2：2、5、8，count = 3"]
    C --> F["0"]
    D --> G["6"]
    E --> H["6"]
    F --> I["Total = 12"]
    G --> I
    H --> I
    classDef result fill:#dcfce7,stroke:#16a34a,color:#14532d
    class I result
```

### Bounded Key Space（有限鍵值空間）

餘數只有 0、1、2，Map 最大容量不隨輸入大小 n 增長，因此額外空間為 O(1)。也可直接使用陣列取代 HashMap。

```java
int[] counter = new int[3];
for (int num : nums) {
    counter[num % 3]++;
}

long ans = 0;
for (int count : counter) {
    ans += (long) count * (count - 1);
}
```

若延伸至負整數且題意是數學上的同餘，可使用 `Math.floorMod(num, 3)` 將餘數正規化至 0～2；這與直接比較 Java 的負數 `%` 結果不一定相同。變形題的計數使用 `long`，避免一般較大輸入的乘法溢位。

---

## 5. 變形題二：總和可被 3 整除的數字配對

沿用相同陣列，改為計算滿足 `i != j` 且 `(nums[i] + nums[j]) % 3 == 0` 的有序 index 配對數量。

### Step 1：Complement Lookup（互補值查詢）

暴力解需要 Double for loop，但可以先分析餘數之間的數學關係。

你自行推導出的互補表：

| 第一個餘數 | 第二個餘數 | 餘數相加 |
|---:|---:|---:|
| 0 | 0 | 0 |
| 1 | 2 | 3 |
| 2 | 1 | 3 |

只需要統計各組 Count，不需要再尋找實際元素。

### Step 2：區分同組配對與跨組配對

令 `c0`、`c1`、`c2` 分別為三個餘數的出現次數。

```mermaid
flowchart LR
    A["餘數 0：c0"] -->|"同組：排除自己"| A
    B["餘數 1：c1"] -->|"跨組：c1 × c2"| C["餘數 2：c2"]
    C -->|"反向：c2 × c1"| B
    classDef same fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef cross fill:#dcfce7,stroke:#16a34a,color:#14532d
    class A same
    class B,C cross
```

| 配對方式 | 公式 | 原因 |
|---|---|---|
| 0 → 0 | c0 × (c0 - 1) | 同組，不能選自己 |
| 1 → 2 | c1 × c2 | 跨組，不可能選到自己 |
| 2 → 1 | c2 × c1 | 順序重要，反向也要計算 |

原本嘗試對三組都使用 `c * (c - 1)`，但跨組計數需要乘上兩個不同組的 Count。

```java
long ans = (long) c0 * (c0 - 1) + 2L * c1 * c2;
```

本例 `c0 = 1, c1 = 3, c2 = 3`，所以答案是 `0 + 9 + 9 = 18`。

Time: O(n)；Auxiliary Space: O(1)。

### Combinatorial Counting（組合計數）通用表

| 情境 | 公式 |
|---|---|
| 同組，不考慮順序 | c(c - 1) / 2 |
| 同組，考慮順序 | c(c - 1) |
| 跨組，固定方向 | m × n |
| 跨組，雙向都算 | 2 × m × n |

### 留待下次：On-the-fly Hashing（尚未完成的練習）

是否可以不預先建立完整的 Frequency Map，而是每讀取一個數字，就立即計算它與先前元素的合法配對數量？

```java
for (int num : nums) {
    int remainder = num % 3;

    // TODO 1: Calculate the complementary remainder.
    // TODO 2: Query the count of previous elements.
    // TODO 3: Accumulate the result (consider both directions).
    // TODO 4: Update the frequency counter.
}
```

思考：先查詢、再更新是否能自然避免選到自己？是否還需要分別處理同組與跨組？本筆記保留這個問題，不提前揭露答案。

---

## 6. 真正值得保留的共同思想

```mermaid
flowchart TD
    A["從暴力解開始"] --> B["Identify Redundant Work：找出重複比較"]
    B --> C["Group by Shared Property：找出共同特徵"]
    C --> D["Store Only Necessary Information：保留 Count"]
    D --> E["Counting Instead of Enumeration：直接計數"]
    E --> F["檢查 State Scope、順序與 index 限制"]
    classDef core fill:#dcfce7,stroke:#16a34a,color:#14532d
    class C,D,E core
```

| Pattern | 核心思想 |
|---|---|
| Problem Reduction | 固定參考點或變數，拆解子問題 |
| Group by Shared Property | 依共同特徵分組，消除重複比較 |
| Frequency Map | 統計特徵的出現次數 |
| Counting Instead of Enumeration | 不列舉答案，透過數學公式直接計數 |
| State Scope | 局部狀態不可跨越獨立子問題 |
| Complement Lookup | 由已知特徵推導所需特徵 |
| Bounded Key Space | Key 範圍固定時，空間可能為 O(1) |

### 與之前 LeetCode 的知識連結

| 題目 | 儲存資訊 | 查詢／計數目的 |
|---|---|---|
| LC 350. Intersection II | Element → Count | 剩餘可匹配次數 |
| LC 15. 3Sum | 已遍歷元素 | Complement 是否存在 |
| LC 454. 4Sum II | Pair Sum → Count | 跨組互補配對的數量 |
| LC 447. Boomerangs | Distance² → Count（每個中心） | 同組有序配對數 |
| 變形題一 | Remainder → Count | 同組有序配對數 |
| 變形題二 | Remainder → Count | 同組／跨組互補配對數 |

## 7. 後續刷題自我檢查

1. 先理解題意，能否獨立寫出暴力解？
2. 暴力解在哪裡反覆做相同的工作？
3. 哪些元素具有共同特徵，可以分組？
4. 題目需要實際組合，還是只需要數量？
5. 是否可以直接計數？順序、重複值與 index 限制如何影響公式？
6. 資料結構的狀態作用範圍、Key 的最大種類數是多少？

> 本次學習紀錄：447 的最佳解主要透過提示完成，但在兩道變形題中，已能自行提出 Frequency Map、辨認互補餘數並嘗試直接計數。下一步是加強從暴力解辨認重複比較，以及區分同組、跨組與排列、組合，而非重新背誦 447 的程式。
