package solutions.p0102_binary_tree_level_order_traversal;

import common.TreeNode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * LeetCode 102. Binary Tree Level Order Traversal
 * https://leetcode.com/problems/binary-tree-level-order-traversal/
 *
 * 給定二元樹的根節點 root，回傳節點值的層序走訪結果。
 * 由上到下逐層走訪，每層由左至右，並將每一層的結果存成獨立串列。
 * 輸入範例以層序表示，null 代表該位置沒有節點。
 *
 * 範例：
 * root = [3, 9, 20, null, null, 15, 7] → [[3], [9, 20], [15, 7]]
 * root = [1] → [[1]]
 * root = [] → []
 */
public class BinaryTreeLevelOrderTraversal {
    // 通常做level order會需要queue
    // java queue ArrayDeque , offer and poll
    public List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> treeLevelList = new ArrayList<>();
        // treeNode and level
        Queue<Map.Entry<TreeNode, Integer>> queue = new ArrayDeque<>();
        if (root == null) {
            return treeLevelList;
        }
        queue.offer(Map.entry(root, 0)); // 0 for 後面與array size做判斷
        while (!queue.isEmpty()) {
            Map.Entry<TreeNode, Integer> nodeInfo = queue.poll();
            if (treeLevelList.size() == nodeInfo.getValue()) {
                List<Integer> newLevelList = new ArrayList<>();
                newLevelList.add(nodeInfo.getKey().val);
                treeLevelList.add(newLevelList);
            } else {
                treeLevelList.get(nodeInfo.getValue()).add(nodeInfo.getKey().val);
            }
            if (nodeInfo.getKey().left != null) {
                queue.offer(Map.entry(nodeInfo.getKey().left, nodeInfo.getValue() + 1));
            }
            if (nodeInfo.getKey().right != null) {
                queue.offer(Map.entry(nodeInfo.getKey().right, nodeInfo.getValue() + 1));
            }
        }
        return treeLevelList;
    }

    public List<List<Integer>> levelOrderWithoutLevel(TreeNode root) {
        List<List<Integer>> ans = new ArrayList<>();
        Queue<TreeNode> queue = new ArrayDeque<>();
        if (root == null) {
            return ans;
        }
        queue.offer(root);
        while (!queue.isEmpty()) {
            List<Integer> thisLevel = new ArrayList<>();
            int thisLevelSize = queue.size();
            for (int i = 0; i < thisLevelSize; i++) {
                TreeNode node = queue.poll();
                thisLevel.add(node.val);
                if (node.left != null) {
                    queue.offer(node.left);
                }
                if (node.right != null) {
                    queue.offer(node.right);
                }
            }
            ans.add(thisLevel);
        }
        return ans;
    }
}
