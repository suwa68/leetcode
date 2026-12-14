package solutions.p0279_perfect_squares;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * LeetCode 279. Perfect Squares
 * https://leetcode.com/problems/perfect-squares/
 *
 * 給定正整數 n，回傳總和為 n 所需的最少完全平方數個數。
 * 完全平方數是整數的平方，例如 1、4、9、16；同一個數可以重複使用。
 *
 * 範例：
 * n = 12 → 3，因為 12 = 4 + 4 + 4。
 * n = 13 → 2，因為 13 = 4 + 9。
 *
 * 限制：1 <= n <= 10000。
 */
public class PerfectSquares {
    public int numSquares(int n) {
        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[n + 1];
        queue.offer(n);
        visited[n] = true;
        int step = 0;
        while (!queue.isEmpty()) {
            int thisLevelSize = queue.size();
            for (int i = 0; i < thisLevelSize; i++) {
                Integer num = queue.poll();
                for (int j = 1; j * j <= num; j++) {
                    int complement = num - j * j;
                    if (complement == 0) {
                        return step + 1;
                    }
                    if (visited[complement] == false) {
                        queue.offer(complement);
                        visited[complement] = true;
                    }
                }
            }
            step++;
        }
        return -1;
    }

    public int numSquaresWithPairs(int n) {
        // edge case: 沒有解? -> 1 是完全平方數 必有解
        // greedy? 先找最大完全平方
        // 12 = 9 + 1 + 1 + 1
        // 但可以找到12 = 4 + 4 + 4
        // 將問題轉為 graph
        // 兩個數字之間相差一個 完全平方數 為一個edge
        // 找路徑最少的
        Queue<int[]> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[n + 1];
        queue.offer(new int[] { n, 0 });
        visited[n] = true;
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int num = curr[0];
            int step = curr[1];
            if (num == 0) {
                return step;
            }
            for (int i = 1; i * i <= num; i++) {
                int next = num - i * i;
                if (!visited[next]) {
                    queue.offer(new int[] { next, step + 1 });
                    visited[next] = true;
                }
            }
        }
        return -1;
    }
}
