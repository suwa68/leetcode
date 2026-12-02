package solutions.p0001_two_sum;

import java.util.HashMap;
import java.util.Map;

/**
 * LeetCode 1. Two Sum
 * https://leetcode.com/problems/two-sum/
 */
public class TwoSum {
    public int[] twoSum(int[] nums, int target) {
        // return array index pair
        // exactly one solution
        // we need index info
        // target - nums[i] -> check if seen or not // if seen return
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            if (seen.containsKey(target - nums[i])) {
                return new int[] { seen.get(target - nums[i]), i };
            }
            seen.put(nums[i], i);
        }
        return null;
    }
}
