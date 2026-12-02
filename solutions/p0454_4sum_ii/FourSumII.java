package solutions.p0454_4sum_ii;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 454. 4Sum II
 * https://leetcode.com/problems/4sum-ii/
 */
public class FourSumII {
    public int fourSumCount(int[] nums1, int[] nums2, int[] nums3, int[] nums4) {
        // according to explaination
        // max of n is 500
        // acceptable time complexity may be O(n^2)
        // the answer is how many // so just use map(i+j,count);
        int counter = 0;
        Map<Integer, Integer> sumCounterMap = new HashMap<>();
        for (int i = 0; i < nums1.length; i++) {
            for (int j = 0; j < nums2.length; j++) {
                if (sumCounterMap.containsKey(nums1[i] + nums2[j])) {
                    sumCounterMap.put(nums1[i] + nums2[j], sumCounterMap.get(nums1[i] + nums2[j] + 1));
                } else {
                    sumCounterMap.put(nums1[i] + nums2[j], sumCounterMap.get(0));
                }
            }
        }
        for (int i = 0; i < nums1.length; i++) {
            for (int j = 0; j < nums2.length; j++) {
                if (sumCounterMap.containsKey(-nums3[i] - nums4[j])) {
                    counter += sumCounterMap.get(-nums3[i] - nums4[j]);
                }
            }
        }
        return counter;
    }
}
