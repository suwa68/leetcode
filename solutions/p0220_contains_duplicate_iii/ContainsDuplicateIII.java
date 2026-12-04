package solutions.p0220_contains_duplicate_iii;

import java.util.HashSet;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * LeetCode 220. Contains Duplicate III
 * https://leetcode.com/problems/contains-duplicate-iii/
 */
public class ContainsDuplicateIII {
    public boolean containsNearbyAlmostDuplicate(int[] nums, int indexDiff, int valueDiff) {
        NavigableSet<Integer> thisLegSet = new TreeSet<>();
        // nums[i] - valueDiff <= nums[i] <= nums[i] + valueDiff
        for (int right = 0; right < nums.length; right++) {
            // java ceiling not found -> return null
            Integer candidate = thisLegSet.ceiling(nums[right] - valueDiff);
            // 下界往上取ceil如果還在範位內就符合
            if (candidate != null && candidate <= nums[right] + valueDiff) {
                return true;
            }

            thisLegSet.add(nums[right]);
            if (thisLegSet.size() > indexDiff) { // shrink logic
                // if k == 1
                // 0 1 need to remove 0
                thisLegSet.remove(nums[right - indexDiff]);
            }
        }
        return false;
    }
}
