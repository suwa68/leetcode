package solutions.p0024_swap_nodes_in_pairs;

import common.ListNode;

/**
 * LeetCode 24. Swap Nodes in Pairs
 * https://leetcode.com/problems/swap-nodes-in-pairs/
 */
// 對next進行操作的相關概念
public class SwapNodesInPairs {
    public ListNode swapPairs(ListNode head) {
        // 兩兩交換相鄰節點，並回傳新的頭節點；不可只交換節點的值。
        // 1->2->3->4
        // 2->1->4->3
        // 等於 head的前一個要改child //所以dummy node是需要的
        // 最初想法上是兩個兩個處裡,while cur->next != null
        // 兩個pointer , pre跟cur可以處理完交換邏輯
        ListNode dummy = new ListNode();
        ListNode pre = dummy;
        ListNode cur = head;
        dummy.next = head;
        while (cur != null && cur.next != null) {
            // cur 最後 == thridNode 可能也為null
            // dummy -> 1 -> 2 -> (重點) 3
            // get 3
            ListNode thirdNode = cur.next.next;
            // dummy -> 2
            pre.next = cur.next;
            // dummy -> 2 -> 1;
            pre.next.next = cur;
            // dummy -> 2 -> 1 -> 3
            cur.next = thirdNode;
            pre = cur;
            cur = thirdNode;
        }
        // 可以簡化成一個reference next and next.next not null
        return dummy.next;
    }
}
