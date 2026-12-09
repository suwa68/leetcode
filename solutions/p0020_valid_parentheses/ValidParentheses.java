package solutions.p0020_valid_parentheses;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LeetCode 20. Valid Parentheses
 * https://leetcode.com/problems/valid-parentheses/
 *
 * 給定只包含 '(', ')', '{', '}', '[' 和 ']' 的字串 s，判斷括號是否有效。
 * 每個左括號都必須由相同類型的右括號，以正確的順序閉合。
 * 每個右括號也都必須有對應的左括號。
 *
 * 範例：
 * s = "()" → true
 * s = "()[]{}" → true
 * s = "(]" → false
 * s = "([])" → true
 */
public class ValidParentheses {
    // stack top 元素,反應嵌套關係中,最近的元素
    public boolean isValid(String s) {
        // java string at index s.charAt
        Deque<Character> parenthesesCharStack = new ArrayDeque<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ('(' == c) {
                parenthesesCharStack.push(')');
            } else if ('{' == c) {
                parenthesesCharStack.push('}');
            } else if ('[' == c) {
                parenthesesCharStack.push(']');
            } else {
                if (parenthesesCharStack.isEmpty() || parenthesesCharStack.pop() != c) {
                    return false;
                }
            }
        }
        return parenthesesCharStack.isEmpty();
    }
    // 可以用array模擬stack
}
