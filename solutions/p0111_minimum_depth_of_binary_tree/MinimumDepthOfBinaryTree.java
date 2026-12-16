package solutions.p0111_minimum_depth_of_binary_tree;

import common.TreeNode;

/**
 * LeetCode 111. Minimum Depth of Binary Tree
 * https://leetcode.com/problems/minimum-depth-of-binary-tree/
 *
 * 給定二元樹的根節點 root，回傳這棵樹的最小深度。
 * 最小深度是從根節點到最近葉節點的路徑上，所包含的節點數量。
 * 葉節點是沒有左、右子節點的節點。
 * 輸入範例以層序表示，null 代表該位置沒有節點。
 *
 * 範例：
 * root = [3, 9, 20, null, null, 15, 7] → 2
 * root = [2, null, 3, null, 4, null, 5, null, 6] → 5
 * root = [] → 0
 */
public class MinimumDepthOfBinaryTree {
    public int minDepth(TreeNode root) {
        if (root == null) {
            return 0;
        }

        int leftDepth = minDepth(root.left);
        int rightDpeth = minDepth(root.right);
        // 透過觀察數字 right or left == 0
        // 甚至包含 right both null == null
        if (leftDepth == 0 || rightDpeth == 0) {
            return leftDepth + rightDpeth + 1;
        }

        return Math.min(leftDepth, rightDpeth) + 1;
    }

    // find min 但還是要 find to leaf
    // leaf: left child and right child is null
    // 方向上這題還是可以由下往上
    // 不可以直接取min 因為leaf要算到底
    public int minDepthAllCondition(TreeNode root) {
        if (root == null) {
            return 0;
        }
        // both null : end condition
        // 可以拿掉
        // 後面兩個if完整包含此condition
        // if left == null , when right == null return 0 left還會是 0 + 1
        if (root.left == null && root.right == null) {
            return 1;
        }
        int curDpeth;
        if (root.left == null) {
            curDpeth = minDepthAllCondition(root.right) + 1;
        } else if (root.right == null) {
            curDpeth = minDepthAllCondition(root.left) + 1;
        } else {
            curDpeth = Math.min(minDepthAllCondition(root.left), minDepthAllCondition(root.right)) + 1;
        }

        return curDpeth;
    }
}
