# LeetCode 350 - Intersection of Two Arrays II

## Core Idea

利用資料結構或資料的有序性, 避免重複搜尋與無效比較.

暴力解法可能需要逐一比對兩個陣列中的元素, 時間複雜度為 O(n × m). 可以透過 HashMap 或 Sorting + Two Pointers 改善搜尋效率, 並透過 Read / Write Pointers 減少額外空間.

## 1. Frequency Map (頻率映射)

**核心思想: 以空間換取時間, 將重複搜尋轉換成直接查詢.**

- HashSet: 記錄元素是否存在.
- HashMap: 記錄元素與其對應資訊.
- Frequency Map: 記錄元素的出現次數或剩餘可使用次數.
- 當題目需要處理重複元素時, 僅知道元素是否存在是不夠的, 因此可以使用 Frequency Map.
- 每成功匹配一次, 就扣除一次剩餘次數, 避免重複使用同一個元素.

```java
Map<Integer, Integer> frequencyMap = new HashMap<>();

for (int num : nums1) {
    frequencyMap.put(num, frequencyMap.getOrDefault(num, 0) + 1);
}

for (int num : nums2) {
    int count = frequencyMap.getOrDefault(num, 0);
    if (count > 0) {
        // Process matched element
        frequencyMap.put(num, count - 1);
    }
}
```

**題目識別特徵:** 元素存在性, 出現頻率, 重複元素, 元素配對, 剩餘使用次數.

**相關題目:** 1. Two Sum (HashMap), 242. Valid Anagram (Frequency Map), 349. Intersection of Two Arrays (HashSet), 387. First Unique Character in a String (Frequency Map).

## 2. Sorting + Two Pointers (排序搭配雙指標)

**核心思想: 利用排序後的有序性, 排除不可能的候選元素, 避免無效比較.**

排序的價值不只是重新排列元素, 而是讓元素之間具備可推論的大小關係.

以兩個遞增排序的陣列尋找交集為例:

- `nums1[i] < nums2[j]`: nums2 後續元素皆不小於 nums2[j], 所以 nums1[i] 不可能再被匹配, 移動 i.
- `nums1[i] > nums2[j]`: 同理, 移動 j.
- `nums1[i] == nums2[j]`: 找到一組匹配, 兩個指標同時前進.

```java
Arrays.sort(nums1);
Arrays.sort(nums2);

int i = 0, j = 0;
while (i < nums1.length && j < nums2.length) {
    if (nums1[i] < nums2[j]) {
        i++;
    } else if (nums1[i] > nums2[j]) {
        j++;
    } else {
        // Process matched elements
        i++;
        j++;
    }
}
```

**關鍵問題: 為什麼移動某個指標, 不會遺漏任何可能的答案?**

**題目識別特徵:** 有序陣列, 元素配對, 陣列交集, 合併陣列, 尋找符合條件的組合.

**相關題目:** 88. Merge Sorted Array, 167. Two Sum II, 15. 3Sum.

## 3. Read / Write Pointers (讀寫指標)

**核心思想: 分離讀取與寫入位置, 重複利用原有陣列, 減少額外空間.**

- `read`: 目前讀取的位置.
- `write`: 下一個寫入的位置, 同時代表已收集的元素數量.
- 同一陣列由左至右篩選時, 維持 `write <= read`, 即可避免覆蓋尚未讀取的資料.
- 使用前必須確認題目允許修改原始陣列.

```java
int write = 0;

for (int read = 0; read < nums.length; read++) {
    if (condition) { // Replace with the actual condition
        nums[write++] = nums[read];
    }
}

return Arrays.copyOf(nums, write);
```

本題的 Sorting + Two Pointers 解法中, `replaceIndex <= nums1Index`, 因此可以安全地將匹配結果寫回 nums1. HashMap 解法則因為已經將 nums1 的頻率資訊記錄完成, 後續不需要再讀取原始 nums1, 因此也可以重複利用其空間.

**題目識別特徵:** In-place, 移除元素, 移除重複元素, 移動元素, 減少額外空間.

**相關題目:** 26. Remove Duplicates from Sorted Array, 27. Remove Element, 283. Move Zeroes.

## 4. Avoid Unnecessary Work (避免不必要的工作)

**核心思想: 利用已知資訊, 避免不必要的搜尋, 計算與空間配置.**

| Pattern | 核心思想 |
| --- | --- |
| Hashing | 預先儲存資訊, 將搜尋轉換成平均 O(1) 的查詢 |
| Sorting + Two Pointers | 利用有序性排除不可能的候選元素 |
| Binary Search | 利用單調性, 每次排除一半的搜尋範圍 |
| Sliding Window | 重複利用上一個視窗的資訊, 避免重複計算 |
| Read / Write Pointers | 重複利用原有空間, 避免建立額外的暫存容器 |

嚴格來說, Hashing 是改善查詢效率, Sliding Window 是避免重複計算, Read / Write Pointers 是空間最佳化. 它們並非全都是搜尋空間縮減, 而是共同體現避免不必要工作的思維.

## 5. Time / Space Complexity

- n, m: 兩個陣列的長度.
- u: nums1 中不同元素的數量.
- k: 交集結果的長度.
- Auxiliary Space 不包含回傳的結果陣列.

| Approach | Time | Auxiliary Space |
| --- | --- | --- |
| Frequency Map + List | 平均 O(n + m) | O(u + k) |
| Frequency Map + Array Reuse | 平均 O(n + m) | O(u) |
| Sorting + Two Pointers + Array Reuse | O(n log n + m log m) | 掃描階段 O(1), 另計排序所需空間 |
| Two Pointers + Array Reuse (Already Sorted) | O(n + m) | O(1) |

如果兩個陣列原本就已經排序, 可以直接使用 Two Pointers. 如果未排序, HashMap 通常具有較好的平均時間複雜度. 也可以選擇較短的陣列建立 Frequency Map, 以限制額外空間的上界. 排序與原陣列重用都會修改輸入, 需依題目限制決定是否採用.

## 6. Problem-Solving Checklist

往後解題時, 優先思考:

1. 是否存在重複搜尋或重複計算?
2. 是否可以預先儲存資訊, 將搜尋轉換成查詢? (Hashing)
3. 排序後, 是否能利用資料的有序性? (Sorting)
4. 是否能安全排除不可能的候選元素? (Two Pointers / Binary Search)
5. 是否能重複利用已經計算過的資訊? (Sliding Window)
6. 是否能重複利用原有陣列, 減少額外空間? (Read / Write Pointers)

**Takeaway: 不要記憶特定題目的答案, 而是理解題目特徵, 解法成立的原因, 以及 Time / Space Trade-off.**
