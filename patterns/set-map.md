# Set / Map

## 1. Pattern 總覽

| Pattern | 核心思想 | 對應題目 |
| --- | --- | --- |
| Lookup | 將搜尋轉換成查詢 | 1、15、219、220、350、454 |
| Frequency Map | 用次數保留重複元素或組合的資訊 | 350、447、454 |
| Sliding Window | 動態維護合法的候選集合 | 219、220 |
| Grouping & Counting | 依共同特徵分組，以計數取代列舉 | 447、454 |
| Canonical Representation | 統一等價答案的表示，再去重 | 15 |

Set and Map 問題核心

將原始問題轉換成可查資訊,維護資訊正確

## 2. Lookup - Search to Lookup

從暴力解觀察 inner loop 在找什麼.

Two Sum:

```text
a + b = target
b = target - a
```

Complement Lookup,已知a,b就確定

```java
// complement , index
Map<Integer,Integer> seen = new HashMap<>();

for( int i = 0 ; i < n ; i ++){
    int complement = target - nums[1];
    
    if(seen.containsKey(complement)){
        return new int[] {seen.get(complement,i)};
    }
    seen.put(nums[i],i);
}
```

### Information Representation

選資料結構前,先定義Query回答什麼問題

| Query | 必須保留的資訊 | Data Structure |
| --- | --- | --- |
| x 是否存在？ | value | HashSet |
| x 出現在哪個位置？ | value -> index | HashMap |
| x 出現幾次？ | value -> count | HashMap |
| [L, R] 內是否有候選值？ | 有序的 value | TreeSet |

Map,Key, Key不一定是原始元素, Value不一定是Index.

- LC 1：value -> index，因為答案需要位置。
- LC 447：distance² -> count，因為距離相同的點可以互相配對。
- LC 454：pair sum -> count，因為只需要知道有多少組互補 Pair。

單純判斷重複就直接Set.

### Ordered Lookup

LC220 查數值範圍
Contains Duplicate III
You are given an integer array nums and two integers indexDiff and valueDiff.

```text
|x - y| <= valueDiff
x - valueDiff <= y <= x + valueDiff
```

令L為下界, 透過TreeSet.ceiling(L) 找第一個不小於L的值

```text
window = {1, 4, 8, 12}
range  = [5, 7]

1    4    [5 --- 7]    8    12
                     ^
                     ceiling(5)
```

ceiling(5) = 8,已超過 R = 7,不符合

```java
long x = nums[right];
// window為NavigableSet
Long candidate = window.ceiling(x - valueDiff);
// NavigableSet找不到會回傳null, Long避免int溢位
if (candidate != null && candidate <= x + valueDiff) {
    return true;
}
```

## 3. Frequency Map — Count as State

