package solutions.p0447_number_of_boomerangs;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

/**
 * LeetCode 447. Number of Boomerangs
 * https://leetcode.com/problems/number-of-boomerangs/
 */
public class NumberOfBoomerangs {
    public int numberOfBoomerangs(int[][] points) {
        // 反正重點是 i距離j 跟 i距離k 是一樣的
        // 然後就輪流當i,輪流取非i點,算兩點距離
        // 然後看兩點距離有幾條 組合取2
        int ans = 0;
        for (int i = 0; i < points.length; i++) {
            // 必須在for loop 內
            Map<Integer, Integer> counterMap = new HashMap<>();
            for (int j = 0; j < points.length; j++) {
                if (i == j) {
                    continue;
                }
                int distance = distance(points[i], points[j]);
                if (counterMap.containsKey(distance)) {
                    counterMap.put(distance, counterMap.get(distance) + 1);
                } else {
                    counterMap.put(distance, 1);
                }
            }
            for (int count : counterMap.values()) {
                ans += count * (count - 1);
            }
        }

        // int ans = 0;
        // Iterator<Entry<Integer, Integer>> iterator =
        // counterMap.entrySet().iterator();
        // while (iterator.hasNext()) {
        // Entry<Integer, Integer> next = iterator.next();
        // ans += next.getValue() * (next.getValue() - 1);

        // }
        return ans;
    }

    private int distance(int[] pointA, int[] pointB) {
        return (pointA[0] - pointB[0]) * (pointA[0] - pointB[0]) + (pointA[1] - pointB[1]) * (pointA[1] - pointB[1]);
    }
}
