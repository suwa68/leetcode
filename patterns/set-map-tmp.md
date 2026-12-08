# Set / Map

## 1. Pattern 總覽

| Pattern | 核心思想 | 對應題目 |
| --- | --- | --- |
| Lookup | 將搜尋轉換成查詢 | 1、15、219、220、350、454 |
| Frequency Map | 用次數保留重複元素或組合的資訊 | 350、447、454 |
| Sliding Window | 動態維護合法的候選集合 | 219、220 |
| Grouping & Counting | 依共同特徵分組，以計數取代列舉 | 447、454 |
| Canonical Representation | 統一等價答案的表示，再去重 | 15 |

Set / Map 的核心不是 HashSet、HashMap 的 API，而是：

**將原始問題轉換成適合查詢的資訊，並維護這些資訊的正確性。**

Complement Lookup、Ordered Lookup 是 Lookup 的不同形式；Problem Reduction、Meet-in-the-Middle 是拆解問題的方法；State Scope、Loop Invariant 則是設計與驗證狀態的思維。不必將它們都視為獨立的 Set / Map Pattern。

## 2. Lookup — Search to Lookup

從暴力解出發，觀察內層迴圈到底在找什麼。

以 Two Sum 為例：

```text
a + b = target
b = target - a
```

已知 a 之後，b 的值已經確定，沒有必要再逐一比較其他元素。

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

原本內層迴圈的 O(n) 搜尋，變成平均 O(1) 的 Hash Lookup。
代價是額外儲存歷史資訊，而不是讓搜尋工作憑空消失。

### Information Representation

在選擇資料結構之前，先定義 Query 要回答什麼問題。

| Query | 必須保留的資訊 | Data Structure |
| --- | --- | --- |
| x 是否存在？ | value | HashSet |
| x 出現在哪個位置？ | value -> index | HashMap |
| x 出現幾次？ | value -> count | HashMap |
| [L, R] 內是否有候選值？ | 有序的 value | TreeSet |

同樣是 Map，Key 不一定是原始元素，Value 也不一定是 index。

- LC 1：value -> index，因為答案需要位置。
- LC 447：distance² -> count，因為距離相同的點可以互相配對。
- LC 454：pair sum -> count，因為只需要知道有多少組互補 Pair。

如果只需要判斷存在性，可以捨棄 index 和 count；但如果答案需要組合數量，捨棄重複次數就會遺失必要資訊。

### Ordered Lookup（LC 220）

LC 219 查詢的是相等的值；LC 220 查詢的是一段數值範圍。

```text
|x - y| <= valueDiff
x - valueDiff <= y <= x + valueDiff
```

令 L 為下界、R 為上界，透過 TreeSet.ceiling(L) 找到第一個不小於 L 的值。

```text
window = {1, 4, 8, 12}
range  = [5, 7]

1    4    [5 --- 7]    8    12
                     ^
                     ceiling(5)
```

ceiling(5) = 8，已超過 R = 7。因為後面的值只會更大，因此不可能存在合法候選。

```java
long x = nums[right];
Long candidate = window.ceiling(x - valueDiff);

if (candidate != null && candidate <= x + valueDiff) {
    return true;
}
```

此處 window 為 NavigableSet<Long>。找不到候選會回傳 null，必須先判斷 null 再比較，避免 auto-unboxing 造成 NullPointerException。通用模板以 long 進行上下界運算，避免 int 溢位。

## 3. Frequency Map — Count as State

Set 只知道存在性；Frequency Map 保留 multiplicity（重複次數）。

```text
nums = [2, 2, 3]

Set: {2, 3}
Map: {2 -> 2, 3 -> 1}
```

Set 已經無法區分原始資料有一個 2 還是兩個 2。
因此當重複次數影響答案時，不能只使用 Set。

```java
Map<Integer, Integer> counter = new HashMap<>();

for (int num : nums) {
    counter.put(num, counter.getOrDefault(num, 0) + 1);
}
```

真正重要的不是 +1 的寫法，而是 count 的語意：

| 題目 | count 代表什麼？ |
| --- | --- |
| 350 | 剩餘可匹配的元素數量 |
| 447 | 目前中心下，同一距離的點數 |
| 454 | 產生同一 Pair Sum 的組合數 |

LC 350 的 count 是會被消耗的資源。

```text
nums1 = [2, 2]
nums2 = [2, 2, 2]

count(2): 2 -> 1 -> 0
match:    yes  yes  no
```

```java
int count = counter.getOrDefault(num, 0);

if (count > 0) {
    result.add(num);
    counter.put(num, count - 1);
}
```

Invariant：count 永遠代表尚未被匹配的次數。

如果 count = 0 的 Key 仍保留在 Map 中，containsKey(num) 不代表還有可用的元素。

## 4. Sliding Window — Valid Candidate State

LC 219 和 220 都是在查詢歷史資料，但不是所有歷史資料都能當作候選。

### Query Before Update

先理解 LC 1：

```text
nums = [3, 3], target = 6

i = 0:
    query 3 -> not found
    put 3 -> index 0

i = 1:
    query 3 -> found index 0
```

如果在 i = 0 時先 put 再 query，就可能用同一個 index 與自己配對。

因此在候選必須來自先前元素的題目中：

```text
Query -> Process -> Update
```

這不是 Hashing 的固定規則，而是由候選範圍決定的操作順序。
LC 350、454 的候選來自另一組獨立資料，因此可以先建表再查詢。

### Window Invariant

LC 219：兩個 index 的距離最多為 k。

每次查詢 nums[right] 前，window 恰好代表 index 位於 [max(0, right-k), right-1] 的元素。

```text
k = 2, right = 3

index:    0     1     2     3     4
          x   [ a     b ]  c     d
                window    query

index 0 已失效
index 1、2 可以與 index 3 配對
index 3 不可以與自己配對
```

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

為什麼移除 right-k 要在查詢之後？
因為 right 與 right-k 的距離恰好是 k，在當前迴圈仍然合法，但在下一輪就不合法了。

LC 220 沿用相同的視窗邊界，只將 HashSet + contains 改為 TreeSet + Range Query。

原本 219、220 的解法使用 size() > k 縮窗，也成立：遇到相同元素會先回傳 true，所以能繼續執行時視窗內沒有重複值（220 的 valueDiff >= 0）。

但一般情況：

```text
window values = [2, 2, 3]
window length = 3
Set.size() = 2
```

Set.size() 不一定等於視窗長度；移除其中一個 2，也不代表另一個 2 已失效。
允許重複元素的視窗，通常需要以 index 控制邊界，並以 Frequency Map 維護次數。

## 5. Grouping & Counting — Count Instead of Enumerate

如果題目只需要組合數量，先確認能否將具有相同條件的元素分組。

LC 447：固定中心 i，將其他點依距離平方分組。

```text
distance²: 1, 1, 1, 4, 4

distance² = 1 -> count = 3
distance² = 4 -> count = 2

answer = 3 * 2 + 2 * 1 = 8
```

同組內任意兩個不同的點都符合等距條件，因此不必逐一列舉 j、k。

```java
for (int count : counter.values()) {
    ans += count * (count - 1);
}
```

| 情境 | 計數方式 |
| --- | --- |
| 同組，順序重要 | c * (c - 1) |
| 同組，順序不重要 | c * (c - 1) / 2 |
| 跨組，固定方向 | m * n |

### State Scope

447 的距離 Key 是相對於目前中心的距離，而不是所有中心共用的特徵。

```text
A(0,0) -- B(1,0) -- C(2,0)

以 A 為中心: {1 -> 1, 4 -> 1} -> 0
以 B 為中心: {1 -> 2}         -> 2
以 C 為中心: {1 -> 1, 4 -> 1} -> 0

正確答案 = 2

錯誤地合併三個中心:
{1 -> 4, 4 -> 2} -> 14
```

合併後的 count 不再代表同一中心的候選點，計數公式因此失效。

```java
int ans = 0;

for (int i = 0; i < points.length; i++) {
    Map<Integer, Integer> counter = new HashMap<>();
    // Count distances relative to i.

    for (int count : counter.values()) {
        ans += count * (count - 1);
    }
}
```

counter 是 Local State，ans 則跨子問題累積。
LC 15 同樣如此：seen 屬於當前固定元素，uniqueTriplets 則跨所有輪次保留。

### Meet-in-the-Middle（LC 454）

Grouping & Counting 不只適用於同組配對，也可以結合 Complement Lookup。

```text
a + b + c + d = 0
(a + b) = -(c + d)
```

將四個獨立陣列拆成兩組 Pair，把第一組依 Pair Sum 分組，再由第二組查詢互補值。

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

如果第一組有三個 Pair 的 sum 都是 5，第二組某個 Pair 的 sum 是 -5，就會產生三個合法組合，而不是一個。

四個陣列等長時，從 O(n⁴) 列舉轉為平均 O(n²) 時間，代價為 O(n²) 的額外空間。

## 6. Canonical Representation — Define Equality

LC 15 中，固定一個元素後將 3Sum 歸約為 Two Sum，再用 HashSet 查詢互補值。

但找到答案不等於完成去重：

```text
[-1, 0, 1]
[0, 1, -1]
```

兩個 List 在 Java 中並不相等，因為 List 的 equals / hashCode 與元素順序有關。
然而依照 3Sum 的題意，這兩個答案應被視為同一組。

```java
List<Integer> triplet = new ArrayList<>(Arrays.asList(a, b, c));
Collections.sort(triplet);
uniqueTriplets.add(triplet);
```

先排序每個 triplet，將邏輯上等價的答案轉為相同表示，HashSet 才能正確去重。
加入 HashSet 後，不應修改會影響 equals / hashCode 的內容。

LC 15 與 454 的對照：

- 15：相同值組合應去重。
- 454：不同 index 組合，即使 Pair Sum 相同，也必須全部計數。

**先從題意定義什麼叫「相同」，再選擇 Key、表示方式，以及是否去重。**

## Set / Map 思考流程

1. Identify Query：暴力解在反覆找什麼？能否由條件推導出要查詢的 Key？
2. Define Information：需要存在性、index、count 還是有序範圍？哪些資訊可以捨棄？
3. Define State：資料結構中的資訊對哪個子問題、哪些 index 有效？
4. Maintain Invariant：每次查詢前狀態應該是什麼？何時新增、移除或重建？
5. Define Equality / Multiplicity：相同的值是否代表相同答案？重複值應去重、消耗還是累加？
6. Check Trade-off：額外空間換來什麼效率？是否能利用排序、小範圍的 Key 或直接計數？

Linked List：修改 next 前，先確認原本的鏈結是否需要保存。

Set / Map：操作 Set / Map 前，先確認它目前代表什麼，以及操作後是否仍然符合下一次查詢所需的狀態。

## 待學習

- Prefix Sum + HashMap（560）
- Bucket Hashing（220 的替代解法）
- Sliding Window + Frequency Map（76）
- Hash-based Grouping（49）
- Sorting + Two Pointers（15 的替代解法）

## 個別題目深入筆記

詳細推導、複雜度比較、替代解法（例如 350 的 Sorting + Two Pointers / Read-Write Pointers）與變形練習，保留在各題筆記，不重複展開。

- [15. 3Sum](solutions/leetcode-0015-3sum-patterns.md)
- [350. Intersection of Two Arrays II](solutions/leetcode-0350-patterns.md)
- [447. Number of Boomerangs](solutions/leetcode-0447-number-of-boomerangs-patterns.md)
- [454. 4Sum II](solutions/leetcode-0454-4sum-ii-patterns.md)
