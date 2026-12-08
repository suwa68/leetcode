# Set / Map

## 1. Pattern 總覽

| Pattern | 核心思想 | 對應題目 |
| --- | --- | --- |
| Hashing / Lookup | 將重複搜尋轉換成查詢 | 1、15、219、350、447、454 |
| Store Only Necessary Information | 根據答案需求決定 Key / Value | 全部 |
| Complement Lookup | 由已知條件推導需要查詢的值 | 1、15、454 |
| Frequency Map | 統計出現次數、剩餘次數或組合數 | 350、447、454 |
| On-the-fly Hashing | 邊遍歷、邊查詢、邊更新狀態 | 1、15、219、220 |
| State Scope / Loop Invariant | 定義資料結構代表的有效範圍與狀態 | 全部，尤其 15、219、220、447 |
| Sliding Window | 只維護符合 index 限制的歷史元素 | 219、220 |
| Ordered Lookup / Range Query | 利用有序結構尋找上下界 | 220 |
| Canonical Representation / Deduplication | 將等價答案轉為統一表示再去重 | 15 |
| Problem Reduction | 固定變數，將問題轉為較簡單的子問題 | 15、447 |
| Group by Shared Property / Counting | 依共同特徵分組，以計數取代列舉 | 447、454 |
| Meet-in-the-Middle | 將組合拆成兩組，再查詢互補結果 | 454 |
| Sorting + Two Pointers / Read-Write | 利用有序性排除候選、重用輸入空間 | 350（替代解法） |

## 2. Hashing / Store Only Necessary Information

先思考暴力解在哪裡反覆搜尋或比較，再決定能否將 Search 轉換成 Lookup。

HashSet 儲存存在性；HashMap 儲存 Key 對應的資訊；TreeSet 額外保留 Key 的順序。

| 題目需求 | Data Structure | 儲存資訊 |
| --- | --- | --- |
| 是否存在 | HashSet | value |
| 取得原本的 index | HashMap | value -> index |
| 出現幾次 / 還剩幾次 | HashMap | value -> count |
| 有多少組合符合條件 | HashMap | derived key -> count |
| 是否存在於某個數值範圍 | TreeSet | 有序的候選值 |
| 答案不可重複 | HashSet | canonical answer |

| 題目 | State |
| --- | --- |
| 1 | value -> index |
| 15 | seen values；另有 unique triplets |
| 219 | window values |
| 220 | ordered window values |
| 350 | value -> remaining count |
| 447 | distance² -> count（每個中心） |
| 454 | pair sum -> count |

**Key 不一定是原始元素，可以是由原始資料推導的特徵，例如距離平方、兩數總和、餘數。**

如果只需要 Count，就不必儲存所有 index 或實際組合。

## 3. Complement Lookup

將「找出符合條件的元素」轉換成「計算目標值，再查詢」。

```text
Two Sum:  a + b = target  ->  b = target - a
3Sum:     a + b + c = 0   ->  b = -(a + c)
4Sum II:  a + b + c + d = 0  ->  a + b = -(c + d)
```

```java
Map<Integer, Integer> seen = new HashMap<>();

for (int i = 0; i < nums.length; i++) {
    int complement = target - nums[i];
    if (seen.containsKey(complement)) {
        return new int[] {seen.get(complement), i};
    }
    seen.put(nums[i], i);
}
```

LC 1 需要回傳 index，因此不能只使用 Set。

## 4. Frequency Map

```java
Map<Integer, Integer> counter = new HashMap<>();
for (int num : nums) {
    counter.put(num, counter.getOrDefault(num, 0) + 1);
}
```

第一次出現之前是 0 次，處理之後是 1 次。

Count 的語意取決於題目：

- LC 350：剩餘可使用次數（消耗資源）。
- LC 447：目前中心下具有相同距離的點數。
- LC 454：產生相同 Pair Sum 的 index 組合數。

LC 350 — Consumption：

```java
for (int num : nums2) {
    int count = counter.getOrDefault(num, 0);
    if (count > 0) {
        result.add(num);
        counter.put(num, count - 1);
    }
}
```

例如 nums1 = [2, 2]、nums2 = [2, 2, 2]，count 依序 2 -> 1 -> 0，第三個 2 不可再匹配。

只要次數重要，就不能單純用 Set 去重。若保留 count = 0 的 Key，containsKey 不代表仍可使用。

## 5. On-the-fly Hashing / Loop Invariant

不一定需要先建立完整資料結構。當合法候選來自已遍歷區域，可採用 Query -> Process -> Update。

```java
Set<Integer> seen = new HashSet<>();

for (int num : nums) {
    if (seen.contains(num)) {
        return true;
    }
    seen.add(num);
}
```

Invariant（迴圈不變量）：每次查詢之前，seen 恰好代表目前元素之前的合法候選值。

例如 Two Sum: nums = [3, 3], target = 6。

| 當前 index | Query 前的 Map | 結果 |
| --- | --- | --- |
| 0 | empty | 查不到 3，加入 3 -> 0 |
| 1 | 3 -> 0 | 查到 3，回傳 [0, 1] |

先插入再查詢可能讓自己與自己配對。

**不是所有 Hashing 題目都必須先查再加。** 當兩組資料獨立（350、454），可先完整建表再查詢；447 的分組計數也可先統計再計算。

## 6. State Scope

在宣告 Set / Map 之前，先確認它代表哪個子問題。

LC 15：每固定一個 i，就建立新的 seen；uniqueTriplets 則跨所有 i 保留。

```java
Set<List<Integer>> uniqueTriplets = new HashSet<>();

for (int i = 0; i < nums.length - 2; i++) {
    Set<Integer> seen = new HashSet<>();
    // Solve Two Sum for this fixed i.
}
```

LC 447：每換一個中心，距離的意義就改變，因此 counter 必須重新建立；ans 則累積所有中心的答案。

```java
int ans = 0;
for (int i = 0; i < points.length; i++) {
    Map<Integer, Integer> counter = new HashMap<>();
    // Count distances relative to this center.
    for (int count : counter.values()) {
        ans += count * (count - 1);
    }
}
```

例：三點 (0,0)、(1,0)、(2,0)，各中心的距離平方為 [1,4]、[1,1]、[4,1]。
正確答案為 0 + 2 + 0 = 2；若把三個中心的 Map 混在一起，則會得到錯誤的 14。

**Local State 與 Global Accumulator 的生命週期不一定相同。**

## 7. Sliding Window + Set

LC 219：nums[i] == nums[j] 且 |i - j| <= k。

Invariant：每次查詢 nums[right] 前，Set 代表 index 位於 [max(0, right-k), right-1] 的元素值。

```java
Set<Integer> window = new HashSet<>();

for (int right = 0; right < nums.length; right++) {
    if (window.contains(nums[right])) {
        return true;
    }

    window.add(nums[right]);

    if (right >= k) {
        window.remove(nums[right - k]);
    }
}
return false;
```

例如 nums = [1, 2, 3, 1], k = 2：

| right | 查詢前 window | 查詢 / 更新後 window |
| --- | --- | --- |
| 0 | {} | {1} |
| 1 | {1} | {1, 2} |
| 2 | {1, 2} | {2, 3} |
| 3 | {2, 3} | {3, 1} |

right = 3 時，index 0 已不在合法範圍內，因此回傳 false。

注意邊界：right-k 在當前查詢時仍然合法，必須在這次查詢之後移除。

目前 219、220 的解法使用 size > k 縮窗，也成立：若有相同值會先回傳 true，因此未回傳時 window 內元素互異。

但一般 Sliding Window 可能含重複值，Set.size() 代表不同值的數量，不一定等於視窗長度；此時應以 index 控制邊界，並視需求使用 Frequency Map 維護重複元素。

## 8. Ordered Lookup / Range Query

LC 220 在 219 的基礎上，將相等條件放寬成：

```text
|i - j| <= indexDiff
|nums[i] - nums[j]| <= valueDiff

令 x = nums[right], y = candidate
x - valueDiff <= y <= x + valueDiff
```

HashSet 適合 Exact Match；TreeSet 適合 Ordered Lookup。

| NavigableSet API | 語意 |
| --- | --- |
| ceiling(x) | 最小的 >= x 的元素 |
| higher(x) | 最小的 > x 的元素 |
| floor(x) | 最大的 <= x 的元素 |
| lower(x) | 最大的 < x 的元素 |

```text
window = {1, 4, 8, 12}
x = 6, valueDiff = 2
valid range = [4, 8]
ceiling(4) = 4  ->  4 <= 8  ->  found
```

只需要查詢一次 ceiling(lowerBound)：它是所有不小於下界的候選中最小的值。若它已超過上界，後面的值也不可能符合。

```java
NavigableSet<Long> window = new TreeSet<>();

for (int right = 0; right < nums.length; right++) {
    long x = nums[right];
    Long candidate = window.ceiling(x - valueDiff);

    if (candidate != null && candidate <= x + valueDiff) {
        return true;
    }

    window.add(x);

    if (right >= indexDiff) {
        window.remove((long) nums[right - indexDiff]);
    }
}
return false;
```

兩個容易出錯的地方：

1. ceiling / floor 找不到候選時回傳 null。若直接與 int 或 long 比較，Java 會嘗試 auto-unboxing，導致 NullPointerException。先判斷 candidate != null，再利用 && short-circuit 比較。
2. 通用模板使用 long，避免 int 的 x +/- valueDiff 溢位；要在運算前提升型別，而不是運算後才 cast。原始 LC 220 程式仍使用 Integer，本筆記採較健壯的通用版本，未修改解答檔。

## 9. Problem Reduction / Canonical Representation

LC 15：固定一個元素，將 3Sum 轉換成 Two Sum。

```text
a + b + c = 0
fixed a -> b + c = -a
```

找到答案後，[-1,0,1] 與 [1,-1,0] 在本題是同一組答案。
先轉成 Canonical Representation（統一表示），再利用 Set 去重。

```java
List<Integer> triplet = new ArrayList<>(Arrays.asList(a, b, c));
Collections.sort(triplet);
uniqueTriplets.add(triplet);
```

Java List 的 equals / hashCode 與內容及順序有關。
加入 HashSet 後，不要修改會影響 hashCode / equals 的內容；每個答案使用新的 List。

注意「重複」的定義來自題意：15 要去除相同值組合；454 不同 index 組合即使總和相同，也必須計數。

## 10. Group by Shared Property / Counting Instead of Enumeration

LC 447：固定中心後，將所有其他點依距離平方分組。

```text
distance²: 1, 1, 1, 4, 4
map: 1 -> 3, 4 -> 2
answer: 3 * 2 + 2 * 1 = 8
```

不需要逐一產生 j、k，因為同組內任何兩個不同的點都符合條件。

| 情境 | Formula |
| --- | --- |
| 同組、順序不重要 | c * (c - 1) / 2 |
| 同組、順序重要 | c * (c - 1) |
| 跨組、固定方向 | m * n |
| 跨組、雙向皆算 | 2 * m * n |

若數量可能很大，使用 long 計數，並在乘法前轉型。

若 Key 的可能值範圍固定且很小（例如餘數 0、1、2），也可用陣列取代 Map，額外空間不隨 n 成長。

## 11. Meet-in-the-Middle

LC 454：四層迴圈 O(n⁴) -> 將四個元素拆成兩組 Pair。

```text
a + b + c + d = 0
a + b = -(c + d)
```

```java
Map<Integer, Integer> counter = new HashMap<>();

for (int a : nums1) {
    for (int b : nums2) {
        int sum = a + b;
        counter.put(sum, counter.getOrDefault(sum, 0) + 1);
    }
}

int ans = 0;
for (int c : nums3) {
    for (int d : nums4) {
        ans += counter.getOrDefault(-(c + d), 0);
    }
}
```

為什麼是 ans += count，而非 ans++？
因為一個 (c,d) 可能對應多個 (a,b) index 組合。

與 LC 15 的差異：15 是同一陣列的不同 index，且答案依值去重；454 是四個獨立陣列，計算所有 index 組合數。

## 12. Sorting + Two Pointers / Read-Write Pointers

LC 350 的替代解法：兩個陣列排序後，較小值不可能匹配另一側目前或後續更大的值，可以直接移動較小的一側。

```java
Arrays.sort(nums1);
Arrays.sort(nums2);

int i = 0, j = 0, write = 0;
while (i < nums1.length && j < nums2.length) {
    if (nums1[i] < nums2[j]) {
        i++;
    } else if (nums1[i] > nums2[j]) {
        j++;
    } else {
        nums1[write++] = nums1[i++];
        j++;
    }
}
return Arrays.copyOf(nums1, write);
```

Invariant：write <= i，write 前方是已確認的結果，因此不會覆蓋尚未讀取的資料。

HashMap 版本也可在完成 nums1 頻率統計後重用 nums1（兩個輸入為獨立陣列時），避免中間 List。排序及重用都會修改輸入，須確認題目允許。

## 13. Time / Space Complexity

以下 Hash 操作採平均 O(1)，TreeSet 單次查詢與更新為 O(log window size)，不含輸入及回傳結果本身，但包含額外暫存。

| 題目 / Approach | Time | Auxiliary Space |
| --- | --- | --- |
| 1 / HashMap | O(n) | O(n) |
| 15 / HashSet | O(n²) | O(n + r) |
| 219 / HashSet Window | O(n) | O(min(n, k)) |
| 220 / TreeSet Window | O(n log(min(n, k) + 1)) | O(min(n, k)) |
| 350 / Frequency Map + List | O(n + m) | O(u + r) |
| 350 / Frequency Map + Array Reuse | O(n + m) | O(u) |
| 350 / Sort + Two Pointers | O(n log n + m log m) | 掃描 O(1)，另計排序空間 |
| 447 / Group by Distance | O(n²) | O(n) |
| 454 / Meet-in-the-Middle | O(n²) | O(n²) |

n、m 為輸入長度，k 為 window 的 index 距離上限，u 為建立 Frequency Map 的不同 Key 數，r 為答案數量；454 假設四陣列等長。15 的 r 是用於去重的結果集合額外空間（不重複計入已回傳的 triplet 內容）。219 的 k = 0 時可直接回傳 false；表格空間界省略常數暫存。

## Set / Map 思考流程

1. Confirm Requirement：需要存在性、index、次數、實際組合，還是組合數量？
2. Identify Redundant Work：暴力解反覆搜尋、比較或計算了什麼？
3. Define Key / Value：能否從題目條件推導需要查詢的特徵與必要資訊？
4. Choose Data Structure：Exact Match 用 Hash；有序範圍用 Tree；小且固定的 Key Space 考慮 Array。
5. Define State Scope：資料代表整個輸入、目前子問題、已遍歷區域，還是目前 Window？
6. Define Invariant：每次 Query 前，資料結構必須包含哪些資訊？哪些絕對不可以存在？
7. Query / Update / Remove / Reset：確認操作順序及邊界，避免使用自己或已失效的候選。
8. Edge Case：重複值、不同 index、缺少 Key、null、count = 0、視窗邊界、整數溢位與可變 Key。
9. Time / Space Trade-off：是否只需儲存 Count？是否能利用排序、折半或重用空間？

**Linked List 的核心是定義並維護 Node 之間的關係；Set / Map 的核心是定義並維護資料結構所代表的資訊。**

## 待學習

- Prefix Sum + HashMap（560）：查詢過去的 Prefix Sum 與次數。
- Bucket Hashing（220 的替代解法）：將範圍查詢轉成 Bucket 查詢。
- Sliding Window + Frequency Map（3、76）：允許重複值的視窗與狀態維護。
- Hash-based Grouping（49）：設計 canonical key。
- Sorting + Two Pointers（15 的替代解法）：排序後搜尋及去重。

## 個別題目深入筆記

- [15. 3Sum](solutions/leetcode-0015-3sum-patterns.md)
- [350. Intersection of Two Arrays II](solutions/leetcode-0350-patterns.md)
- [447. Number of Boomerangs](solutions/leetcode-0447-number-of-boomerangs-patterns.md)
- [454. 4Sum II](solutions/leetcode-0454-4sum-ii-patterns.md)
