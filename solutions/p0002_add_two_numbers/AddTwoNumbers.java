package solutions.p0002_add_two_numbers;

import common.ListNode;

/**
 * LeetCode 2. Add Two Numbers
 * https://leetcode.com/problems/add-two-numbers/
 */
public class AddTwoNumbers {
    public ListNode addTwoNumbers(ListNode l1, ListNode l2) {
        // 其實就是一般加法
        // Digit-by-digit Processing
        // int sum = x + y + carry;
        // int digit = sum%10
        // carry = sum/10;

        // edge case 1
        // 2->3
        // 3->4->5
        // node == null 時，該串列的當前位數當作 0，仍需保留 carry

        // edge case 2
        // 9->9->9
        // 1
        // 兩條串列都走完且 carry == 0 時才結束
        ListNode dummy = new ListNode();
        ListNode currRtnNode = dummy;
        ListNode currL1 = l1;
        ListNode currL2 = l2;
        int carry = 0;
        while (currL1 != null || currL2 != null || carry != 0) {
            int val1 = currL1 == null ? 0 : currL1.val;
            int val2 = currL2 == null ? 0 : currL2.val;
            int sum = val1 + val2 + carry;
            int digit = sum % 10;
            carry = sum / 10;
            currRtnNode.next = new ListNode(digit);
            currRtnNode = currRtnNode.next;
            currL1 = currL1 == null ? null : currL1.next;
            currL2 = currL2 == null ? null : currL2.next;

        }

        return dummy.next;
    }

    public ListNode addTwoNumbersBigDecimal(ListNode l1, ListNode l2) {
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
