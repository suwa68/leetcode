package solutions.p0015_3sum;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collector;

/**
 * LeetCode 15. 3Sum
 * https://leetcode.com/problems/3sum/
 */
public class ThreeSum {
    public List<List<Integer>> threeSum(int[] nums) {
        Set<List<Integer>> uniqueTriplets = new HashSet<>();

        // Reduce 3Sum to Two Sum.
        // nums[j] = -(nums[i] + nums[k])
        // where i < j < k.
        for (int i = 0; i < nums.length - 2; i++) {
            int fixedValue = nums[i];

            Set<Integer> seen = new HashSet<>();

            for (int k = i + 1; k < nums.length; k++) {
                int complement = -(fixedValue + nums[k]);

                if (seen.contains(complement)) {
                    List<Integer> triplet = new ArrayList<>();

                    triplet.add(fixedValue);
                    triplet.add(complement);
                    triplet.add(nums[k]);

                    // Canonical representation.
                    Collections.sort(triplet);

                    // Deduplication.
                    uniqueTriplets.add(triplet);
                }

                // Check before insertion to avoid
                // reusing the same index.
                seen.add(nums[k]);
            }
        }

        return new ArrayList<>(uniqueTriplets);
    }
}
