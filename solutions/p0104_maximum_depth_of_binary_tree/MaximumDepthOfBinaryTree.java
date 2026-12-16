package solutions.p0104_maximum_depth_of_binary_tree;

import common.TreeNode;

/**
 * LeetCode 104. Maximum Depth of Binary Tree
 * https://leetcode.com/problems/maximum-depth-of-binary-tree/
 *
 * 給定二元樹的根節點 root，回傳這棵樹的最大深度。
 * 最大深度是從根節點到最遠葉節點的路徑上，所包含的節點數量。
 * 輸入範例以層序表示，null 代表該位置沒有節點。
 *
 * 範例：
 * root = [3, 9, 20, null, null, 15, 7] → 3
 * root = [1, null, 2] → 2
 * root = [] → 0
 */
public class MaximumDepthOfBinaryTree {
    public int maxDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }
        return Math.max(maxDepth(root.right), maxDepth(root.left)) + 1;
    }

    // 以下寫法沒有從subtree去思考, function solve question -> 下而上傳遞
    public int maxDepthFromRoot(TreeNode root) {
        int maxDepth = 0;
        return maxDepth(root, maxDepth);
    }

    private int maxDepth(TreeNode node, int depth) {
        if (node == null) {
            return depth;
        }
        depth++;
        // 這邊的 == null 不需要 因為終止條件已經處理
        int leftMaxDepth = node.left == null ? depth : maxDepth(node.left, depth);
        int rightMaxDepth = node.right == null ? depth : maxDepth(node.right, depth);
        return Math.max(leftMaxDepth, rightMaxDepth);
    }
}
