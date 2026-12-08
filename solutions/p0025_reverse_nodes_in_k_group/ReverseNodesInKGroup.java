package solutions.p0025_reverse_nodes_in_k_group;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import common.ListNode;

/**
 * LeetCode 25. Reverse Nodes in k-Group
 * https://leetcode.com/problems/reverse-nodes-in-k-group/
 */
public class ReverseNodesInKGroup {
    public ListNode reverseKGroup(ListNode head, int k) {
        // 1->2->3->4->5->6->7->8
        // 需要獲取3->4的ref == get 3,get 3的next
        // 還可以用來判斷結束
        // reverse前需要preserver 3->4 這段 , 4是groupNext
        // 1->2->3 做reverse,做reverse需要cur and prev
        // prev init 為4 第一次跑完就建立了 1->4這段
        // 之後把3 reverse完
        // preGroup(dummy)再指向3
        ListNode dummy = new ListNode();
        dummy.next = head;
        ListNode groupPrev = dummy;
        while (true) {
            ListNode kthNode = getKthListNode(groupPrev, k);
            if (kthNode == null) {
                break;
            }
            // reverse node here
            ListNode groupNext = kthNode.next;
            ListNode prev = groupNext;
            ListNode curr = groupPrev.next;
            while (curr != groupNext) {
                // 1->2->3都reverse , 到4不reverse
                ListNode currNext = curr.next;
                curr.next = prev;
                prev = curr;
                curr = currNext;
            }
            // when end
            // d->1->2->3->4
            // 3->2->1->4 , done
            // cur == 4
            // prev == 3
            // 還需要調整 groupPrev.next && groupPrev
            // dummy->1
            // 3->2->1->4 , 1要改成preGroupNpde
            ListNode oldGroupHead = groupPrev.next;
            groupPrev.next = kthNode;
            groupPrev = oldGroupHead;
        }

        return dummy.next;
    }

    public ListNode getKthListNode(ListNode currNode, int k) {
        while (currNode != null && k > 0) {
            currNode = currNode.next;
            k--;
        }
        return currNode;
    }

    public ListNode reverseKGroupWithStack(ListNode head, int k) {
        if (k == 1) {
            return head;
        }
        // 1 2 3
        // 3 2 1
        // preReverseNode -> 要是1
        // endNode
        // 用stack
        ListNode dummy = new ListNode();
        ListNode preReverseNode = dummy;
        ListNode endNode = dummy;
        dummy.next = head;

        while (endNode != null && endNode.next != null) {
            int perRoundCount = 0;
            Deque<ListNode> stack = new ArrayDeque<>();

            // Collect k nodes.
            while (perRoundCount < k && endNode.next != null) {
                endNode = endNode.next;
                stack.push(endNode);
                perRoundCount++;
            }

            // Keep the remaining nodes unchanged.
            if (perRoundCount < k) {
                break;
            }

            // Save the next group's starting node before reversing.
            ListNode nextGroupStart = endNode.next;

            ListNode preNode = preReverseNode;

            while (stack.size() > 1) {
                ListNode nextNode = stack.pop();
                preNode.next = nextNode;
                preNode = preNode.next;
            }

            ListNode thisRoundLastNode = stack.pop();
            preNode.next = thisRoundLastNode;

            // Reconnect the reversed group to the remaining list.
            thisRoundLastNode.next = nextGroupStart;

            // Prepare for the next round.
            preReverseNode = thisRoundLastNode;
            endNode = thisRoundLastNode;
        }

        return dummy.next;
    }
}
