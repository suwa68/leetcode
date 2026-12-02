package solutions.p0454_4sum_ii;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 454. 4Sum II
 * https://leetcode.com/problems/4sum-ii/
 */
public class FourSumII {
    public int fourSumCount(int[] nums1, int[] nums2, int[] nums3, int[] nums4) {
        // Count pair sums instead of storing individual pairs.
        int counter = 0;
        Map<Integer, Integer> sumCounterMap = new HashMap<>();
        for (int i = 0; i < nums1.length; i++) {
            for (int j = 0; j < nums2.length; j++) {
                int sum = nums1[i] + nums2[j];
                sumCounterMap.put(sum, sumCounterMap.getOrDefault(sum, 0) + 1);
            }
        }
        // Count matching pairs from the other two arrays.
        for (int i = 0; i < nums3.length; i++) {
            for (int j = 0; j < nums4.length; j++) {
                int complement = -(nums3[i] + nums4[j]);
                counter += sumCounterMap.getOrDefault(complement, 0);
            }
        }
        return counter;
    }
}
