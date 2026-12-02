package solutions.p0350_intersection_of_two_arrays_ii;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LeetCode 350. Intersection of Two Arrays II
 * https://leetcode.com/problems/intersection-of-two-arrays-ii/
 */
public class IntersectionOfTwoArraysII {
    public int[] intersect(int[] nums1, int[] nums2) {
        Map<Integer, Integer> numCounterMap = new HashMap<>();
        for (int i = 0; i < nums1.length; i++) {
            if (numCounterMap.get(nums1[i]) == null) {
                numCounterMap.put(nums1[i], 1);
            } else {
                numCounterMap.put(nums1[i], numCounterMap.get(nums1[i]) + 1);
            }
        }
        List<Integer> rtnList = new ArrayList<>();
        for (int i = 0; i < nums2.length; i++) {
            Integer count = numCounterMap.get(nums2[i]);
            if (count == null || count == 0) {
                continue;
            }
            // do not continue + else
            numCounterMap.put((nums2[i]), count - 1);
            rtnList.add(nums2[i]);
        }

        return rtnList.stream().mapToInt(Integer::intValue).toArray();
    }

    // n and m are the lengths of nums1 and nums2.
    // u is the number of distinct values in nums1.
    // k is the length of the result.
    // Average time complexity: O(n + m).
    // Auxiliary space complexity: O(u + k), excluding the returned array.
    public int[] intersectMap(int[] nums1, int[] nums2) {
        Map<Integer, Integer> numCounterMap = new HashMap<>();
        for (int i = 0; i < nums1.length; i++) {
            // numCounterMap.put( nums1[i],numCounterMap.getOrDefault(nums1[i], 0) + 1);
            if (numCounterMap.get(nums1[i]) == null) {
                numCounterMap.put(nums1[i], 1);
            } else {
                numCounterMap.put(nums1[i], numCounterMap.get(nums1[i]) + 1);
            }
        }
        List<Integer> rtnList = new ArrayList<>();
        for (int i = 0; i < nums2.length; i++) {
            Integer count = numCounterMap.get(nums2[i]);
            if (count == null || count == 0) {
                continue;
            }
            // do not continue + else
            numCounterMap.put((nums2[i]), count - 1);
            rtnList.add(nums2[i]);
        }

        return rtnList.stream().mapToInt(Integer::intValue).toArray();
    }

    // Reuse nums1 to avoid the O(k) temporary list space.
    public int[] intersectMapReplace(int[] nums1, int[] nums2) {
        Map<Integer, Integer> numCounterMap = new HashMap<>();
        for (int i = 0; i < nums1.length; i++) {
            // numCounterMap.put( nums1[i],numCounterMap.getOrDefault(nums1[i], 0) + 1);
            if (numCounterMap.get(nums1[i]) == null) {
                numCounterMap.put(nums1[i], 1);
            } else {
                numCounterMap.put(nums1[i], numCounterMap.get(nums1[i]) + 1);
            }
        }
        // index is next write position in nums1 and the nubmer of matched elements
        int index = 0;
        for (int i = 0; i < nums2.length; i++) {
            Integer count = numCounterMap.get(nums2[i]);
            if (count == null || count == 0) {
                continue;
            }
            // do not continue + else
            numCounterMap.put((nums2[i]), count - 1);
            nums1[index++] = nums2[i];
        }

        int[] intersectArr = new int[index];
        for (int i = 0; i < index; i++) {
            intersectArr[i] = nums1[i];
        }
        return intersectArr;
    }

    public int[] intersectMapSortedReplace(int[] nums1, int[] nums2) {
        Arrays.sort(nums1);
        Arrays.sort(nums2);
        int nums1Index = 0;
        int nums2Index = 0;
        int replaceIndex = 0;
        while (nums1Index < nums1.length && nums2Index < nums2.length) {
            if (nums1[nums1Index] < nums2[nums2Index]) {
                nums1Index++;
            } else if (nums1[nums1Index] > nums2[nums2Index]) {
                nums2Index++;
            } else {
                nums1[replaceIndex++] = nums1[nums1Index];
                nums1Index++;
                nums2Index++;
            }
        }
        int[] matchedArray = new int[replaceIndex];
        for (int i = 0; i < replaceIndex; i++) {
            matchedArray[i] = nums1[i];
        }
        return matchedArray;
    }
}
