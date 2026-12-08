package solutions.p0237_delete_node_in_a_linked_list;

import common.ListNode;

/**
 * LeetCode 237. Delete Node in a Linked List
 * https://leetcode.com/problems/delete-node-in-a-linked-list/
 */
public class DeleteNodeInALinkedList {
    public void deleteNode(ListNode node) {
        // 僅給定要刪除的節點，無法取得 head；題目保證該節點不是尾節點
        // 跟之前remove node when value == k 不太一樣
        // 1->2->3->4 ,要刪除3
        // 先 replace value , 1->2->4->4
        if (node.next == null) {
            return;
        }
        node.val = node.next.val;
        node.next = node.next.next;
        // cpp 要先get delNode ref , delete delNode
    }
}
