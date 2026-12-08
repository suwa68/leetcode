package solutions.p0203_remove_linked_list_elements;

import common.ListNode;

/**
 * LeetCode 203. Remove Linked List Elements
 * https://leetcode.com/problems/remove-linked-list-elements/
 */
public class RemoveLinkedListElements {
    public ListNode removeElements(ListNode head, int val) {
        // 刪除head 有很多問題,只有head,head後還是需要刪除的...
        ListNode dummy = new ListNode();
        dummy.next = head;
        ListNode curNode = dummy;
        while (curNode.next != null) {
            if (curNode.next.val == val) { // remove logic here
                curNode.next = curNode.next.next;
            } else {
                curNode = curNode.next;
            }
        }
        return dummy.next;
    }
}
