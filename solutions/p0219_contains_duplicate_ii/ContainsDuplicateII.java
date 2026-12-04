package solutions.p0219_contains_duplicate_ii;

import java.util.HashSet;
import java.util.Set;

/**
 * LeetCode 219. Contains Duplicate II
 * https://leetcode.com/problems/contains-duplicate-ii/
 */
public class ContainsDuplicateII {
    public boolean containsNearbyDuplicate(int[] nums, int k) {

        Set<Integer> thisLegSet = new HashSet<>();
        for (int right = 0; right < nums.length; right++) {
            if (thisLegSet.contains(nums[right])) {
                return true;
            }
            thisLegSet.add(nums[right]);
            if (thisLegSet.size() > k) { // shrink logic
                // if k == 1
                // 0 1 need to remove 0
                thisLegSet.remove(nums[right - k]);
            }
        }
        return false;
    }

    public boolean containsNearbyDuplicateSlidingWindow(int[] nums, int k) {
        int right = 0;
        int left = 0;
        Set<Integer> thisLegSet = new HashSet<>();
        for (; right < nums.length; right++) {
            if (thisLegSet.contains(nums[right])) {
                return true;
            }
            thisLegSet.add(nums[right]);
            if (right - left == k) { // shrink logic
                thisLegSet.remove(nums[left++]);
            }
        }
        return false;
    }
}
