# Linked List

## 1. Pattern 總覽

| Pattern                   | 核心思想               | 對應題目           |
| ------------------------- | ------------------ | -------------- |
| Reference Manipulation    | 操作物件參考與 next 關係    | 全部             |
| Dummy Node                | 統一 Head 的邊界處理      | 2、203、24、25、19 |
| In-place Reversal         | 原地反轉鏈結方向           | 206、24、25      |
| Sublist Manipulation      | 局部區間操作與邊界重建        | 24、25          |
| Node Removal              | 透過修改鏈結移除節點         | 203、237、19     |
| Two Pointers / Fixed Gap  | 利用指標間距定位節點         | 19             |
| Parallel Traversal        | 同步遍歷多個 Linked List   | 2              |
| Digit-by-digit Processing | 逐位運算與進位傳遞          | 2              |
| Tail Pointer              | 動態建立結果串列            | 2              |

## 2. Reference Manipulation

改Node之間關係
改Ref指向

```bash
# 移動Ref, Linked List 結構不變
curr = curr.next
# 改變結構
curr.next = prev
```

```bash
1->2->3
```

改成

```bash
 ->
1  2
 <-
```

造成

1. cycle
2. 3遺失

## 3. Dummy Node

讓Head不需要特殊處理

```java
ListNode dummy = new ListNode(0, head);
ListNode prev = dummy;

// Manipulate the linked list.

return dummy.next;
```

## 4. In-place Reversal

透過prev curr兩個referecne,逐步改變方向

```java
ListNode prev = null; // up to use case
ListNode curr = head;
while(curr != null){
    // Preserve
    ListNode next = curr.next;
    // Reverse
    curr.next = prev;
    prev = curr;
    curr = next;
}
return prev;
```

## 5. Sublist Manipulation

將Linked List 分成三個區域

- 已處理
- 目前處理
- 未處理

```java
// group
ListNode kth = getKthNode();
ListNode groupPrev = dummy;
ListNode groupNext = kth.next;

// reverse operation
ListNode prev = groupNext;
ListNode curr = groupPrev.next;

while( curr != groupNext){
    ListNode next = curr.next;
    curr.next = prev;
    prev = curr;
    curr = next;
}
// when end
// curr = 4
// prev = 3
// dummy->1 , 3->2->1->4
ListNode oldGroupHead = groupPrev.next;
groupPrev.next = kth;
groupPrev = oldGroupHead;
```

## 6. Node Removal

```java
prev.next = prev.next.next;
```

```java
ListNode dummy = new ListNode(0, head);
ListNode prev = dummy;

while (prev.next != null) {
    if (prev.next.val == val) {
        prev.next = prev.next.next;
    } else {
        prev = prev.next;
    }
}

return dummy.next;
```

```java
node.val = node.next.val;
node.next = node.next.next;
```

## 7. Two Pointers - Fixed Gap

Invariant（不變量）:
過程中
slow and fast 永遠保持n的距離

```java
ListNode dummy = new ListNode( 0 , head);

ListNode slow = dummy;
ListNode fast = dummy;

for(int i = 0 ; i < n ; i++){
    fast = fast.next;
}

while(fast.next != null){
    slow = slow.next;
    fast = fast.next;
}

slow.next = slow.next.next;

return dummy.next;
```

## 8. Parallel Traversal

即使長度不同也可以處理
Array
String
也可以使用此pattern

```java
while (l1 != null || l2 != null) {
    int val1 = l1 == null ? 0 : l1.val;
    int val2 = l2 == null ? 0 : l2.val;

    // Process current values.

    l1 = l1 == null ? null : l1.next;
    l2 = l2 == null ? null : l2.next;
}
```

## 9. Digit-by-digit Processing

不需要還原完整資料
只需要當前局部資訊
保留必要中間狀態

```bash
int sum = val1 + val2 + carry;

int digit = sum % 10;
carry = sum / 10;
```

## 10. Tail Pointer

維護尾端Ref
新增Time Complexity只需要 O(1)

```java
ListNode dummy = new ListNode();
ListNode tail = dummy;

// Append a new node.
tail.next = new ListNode(value);
tail = tail.next;

return dummy.next;
```

## Link List 思考流程

1. 確認Operation
是在: 遍歷、刪除、插入、反轉、交換、建立？

2. 確認是否需要Dummy Node
3. Define Ref
prev , curr , next , slow ,fast , tail
4. 修改 next等Ref前 需要保存哪些Ref
5. Manipulate and Reconnect
6. Edge case
Null , Head , Tail , Cycle , end condition

## 待學習

Fast & Slow Pointers
Cycle Detection
Linked List Merge
Linked List Intersection
Linked List Sorting
