package solutions.p0144_binary_tree_preorder_traversal;

import common.TreeNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * LeetCode 144. Binary Tree Preorder Traversal
 * https://leetcode.com/problems/binary-tree-preorder-traversal/
 *
 * 給定二元樹的根節點 root，回傳節點值的前序走訪結果。
 * 前序走訪順序：根節點 → 左子樹 → 右子樹。
 * 輸入範例以層序表示，null 代表該位置沒有節點。
 *
 * 範例：
 * root = [1, null, 2, 3] → [1, 2, 3]
 * root = [] → []
 * root = [1] → [1]
 *
 * 進階：嘗試使用迭代方式完成走訪。
 */
public class BinaryTreePreorderTraversal {
    private static class Command {
        final String action; // go：展開走訪；print：將節點值加入結果。
        final TreeNode node;

        Command(String action, TreeNode node) {
            this.action = action;
            this.node = node;
        }
    }

    public List<Integer> preorderTraversal(TreeNode root) {
        List<Integer> result = new ArrayList<>();
        if (root == null) {
            return result;
        }
        Deque<Command> stack = new ArrayDeque<>();
        stack.push(new Command("go", root));
        while (!stack.isEmpty()) {
            Command command = stack.pop();
            if ("print".equals(command.action)) {
                result.add(command.node.val);
            } else {
                // command == go
                // stack 先進後出 , 要先執行的要後放
                // 這邊要assert command == go
                if (command.node.right != null) {
                    stack.push(new Command("go", command.node.right));
                }
                if (command.node.left != null) {
                    stack.push(new Command("go", command.node.left));
                }
                stack.push(new Command("print", command.node));
            }
        }
        return result;
    }
}
