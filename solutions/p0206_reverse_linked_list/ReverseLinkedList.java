package solutions.p0206_reverse_linked_list;

import common.ListNode;

/**
 * LeetCode 206. Reverse Linked List
 * https://leetcode.com/problems/reverse-linked-list/
 */
public class ReverseLinkedList {
    public ListNode reverseList(ListNode head) {
        ListNode pre = null;
        ListNode cur = head;
        while (cur != null) {
            ListNode next = cur.next; // 有current才有next
            cur.next = pre;
            pre = cur;
            cur = next;
        }
        return pre;
    }
}
