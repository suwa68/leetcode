package solutions.p0226_invert_binary_tree;

import common.TreeNode;

/**
 * LeetCode 226. Invert Binary Tree
 * https://leetcode.com/problems/invert-binary-tree/
 *
 * 給定二元樹的根節點 root，將這棵樹翻轉，並回傳翻轉後的根節點。
 * 翻轉是指交換每個節點的左、右子樹，讓整棵樹呈現鏡像。
 * 輸入與輸出範例以層序表示，null 代表該位置沒有節點。
 *
 * 範例：
 * root = [4, 2, 7, 1, 3, 6, 9] → [4, 7, 2, 9, 6, 3, 1]
 * root = [2, 1, 3] → [2, 3, 1]
 * root = [] → []
 */
public class InvertBinaryTree {
    public TreeNode invertTree(TreeNode root) {
        invertTreeBFS(root);
        return root;
    }

    public void invertTreeBFS(TreeNode root) {
        if (root == null) {
            return;
        }
        TreeNode tmpNode = root.left;
        root.left = root.right;
        root.right = tmpNode;
        invertTreeBFS(root.left);
        invertTreeBFS(root.right);
    }
}
