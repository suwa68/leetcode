package solutions.p0019_remove_nth_node_from_end_of_list;

import common.ListNode;

/**
 * LeetCode 19. Remove Nth Node From End of List
 * https://leetcode.com/problems/remove-nth-node-from-end-of-list/
 */
public class RemoveNthNodeFromEndOfList {
    // 1 n == 1
    // 確認事項
    // 1. n從0還是1計算 // 從leetcode看是從1
    // 2. n illegal該如何處理,大於list長度也算非法
    public ListNode removeNthFromEnd(ListNode head, int n) {
        // 刪除->從dummy開始,找到end
        // 直覺上想是固定長度的滑動窗口
        ListNode dummy = new ListNode();
        // start and end 距離固定
        ListNode preStartNode = dummy;
        ListNode endNode = head;
        // 畫圖可很明顯的看出
        // 要找的兩個node 距離是 n + 1
        int distance = 0;
        dummy.next = head;
        // init , let distance == n
        do {
            endNode = endNode.next;
            distance++;
        } while (n > distance && endNode != null);

        // start and end finished it's init
        // when now end node is null -> means the process is done now
        // delete head and finished
        if (endNode == null) {
            dummy.next = head.next;
            return dummy.next;
        }
        while (endNode != null) {
            endNode = endNode.next;
            preStartNode = preStartNode.next;
        }
        ListNode delNode = preStartNode.next;
        preStartNode.next = delNode.next;

        return dummy.next;
    }

    public ListNode removeNthFromEndNIsLegal(ListNode head, int n) {
        if (head == null)
            return null;
        ListNode dummy = new ListNode(-1, head);
        ListNode fast = dummy;
        ListNode slow = dummy;
        for (int i = 0; i <= n; i++) {
            fast = fast.next;
        }
        while (fast != null) {
            fast = fast.next;
            slow = slow.next;
        }
        slow.next = slow.next.next;
        return dummy.next;
    }
}
