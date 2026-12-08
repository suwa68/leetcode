package solutions.p0002_add_two_numbers;

import java.math.BigDecimal;

import common.ListNode;

/**
 * LeetCode 2. Add Two Numbers
 * https://leetcode.com/problems/add-two-numbers/
 */
public class AddTwoNumbers {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        // get two integer first
        java.math.BigDecimal num1 = new java.math.BigDecimal(0);
        int num1Ten = 0;
        ListNode curListNode1 = l1;

        java.math.BigDecimal num2 = new java.math.BigDecimal(0);
        int num2Ten = 0;
        ListNode curListNode2 = l2;
        while (curListNode1 != null) {
            num1 = num1.add(
                    java.math.BigDecimal.TEN.pow(num1Ten++)
                            .multiply(java.math.BigDecimal.valueOf(curListNode1.val)));
            curListNode1 = curListNode1.next;
        }
        while (curListNode2 != null) {
            num2 = num2.add(
                    java.math.BigDecimal.TEN.pow(num2Ten++)
                            .multiply(java.math.BigDecimal.valueOf(curListNode2.val)));
            curListNode2 = curListNode2.next;
        }
        java.math.BigDecimal ans = num1.add(num2);
        ListNode dummy = new ListNode();
        ListNode tail = dummy;

        do {
            int digit = ans.remainder(java.math.BigDecimal.TEN).intValueExact();

            tail.next = new ListNode(digit);
            tail = tail.next;

            ans = ans.divideToIntegralValue(java.math.BigDecimal.TEN);
        } while (ans.signum() > 0);

        return dummy.next;
        // ListNode ansNode = null;
        // ListNode prevNode = null;
        // // ex ans 807
        // while (ans.signum() > 0) {
        // // create a node with value %10
        // // then current ans / 10
        // int digit = ans.remainder(java.math.BigDecimal.TEN).intValueExact();
        // ListNode curNode = new ListNode(digit);
        // if (ansNode == null) {
        // ansNode = curNode;
        // }
        // if (prevNode != null) {
        // prevNode.next = curNode;
        // }
        // prevNode = curNode; // 7-> null
        // ans = ans.divideToIntegralValue(java.math.BigDecimal.TEN);
        // }
        // if (ansNode == null) {
        // ansNode = new ListNode(0);
        // }
        // return ansNode;
    }
}
