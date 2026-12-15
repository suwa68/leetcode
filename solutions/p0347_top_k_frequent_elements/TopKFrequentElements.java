package solutions.p0347_top_k_frequent_elements;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * LeetCode 347. Top K Frequent Elements
 * https://leetcode.com/problems/top-k-frequent-elements/
 *
 * 給定整數陣列 nums 與整數 k，回傳出現頻率最高的 k 個不同元素。
 * 回傳順序不限，題目保證答案唯一。
 *
 * 範例：
 * nums = [1, 1, 1, 2, 2, 3], k = 2 → [1, 2]
 * nums = [1], k = 1 → [1]
 *
 * 限制：
 * 1 <= nums.length <= 100000。
 * -10000 <= nums[i] <= 10000。
 * 1 <= k <= nums 中不同元素的個數。
 *
 * 進階：時間複雜度需優於 O(n log n)，其中 n 是 nums 的長度。
 */
public class TopKFrequentElements {

    // n: length of nums
    // m: number of unique elements
    // k: number of candidates to retain
    //
    // Pattern: Bounded Min Heap / Eviction Boundary
    //
    // Time Complexity:
    // Frequency counting: O(n) average
    // Maintain Min Heap: O(m log(k + 1))
    // Extract k elements: O(k log(k + 1))
    // Total: O(n + m log(k + 1))
    //
    // Space Complexity:
    // HashMap: O(m)
    // Min Heap: O(k)
    // Total auxiliary space: O(m)
    // why k + 1? 事實上pq裡面放 k + 1 個元素
    public int[] topKFrequentEvictionBoundary(int[] nums, int k) {
        Map<Integer, Integer> frequencyCounterMap = new HashMap<>();
        for (int n : nums) {
            frequencyCounterMap.put(n, frequencyCounterMap.getOrDefault(n, 0) + 1);
        }
        // key: number
        // value: counter
        PriorityQueue<Map.Entry<Integer, Integer>> minHeap = new PriorityQueue<>(
                (a, b) -> Integer.compare(a.getValue(), b.getValue()));
        for (Map.Entry<Integer, Integer> entry : frequencyCounterMap.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }
        int[] rtnArr = new int[k];
        for (int i = 0; i < k; i++) {
            rtnArr[i] = minHeap.poll().getKey();
        }
        return rtnArr;
    }

    public int[] topKFrequentComplement(int[] nums, int k) {
        Map<Integer, Integer> frequencyCounterMap = new HashMap<>();
        for (int n : nums) {
            frequencyCounterMap.put(n, frequencyCounterMap.getOrDefault(n, 0) + 1);
        }
        // 當 k 和 nums.length 接近
        // 維護 complement \(O(n+m\log(m-k+1))\)
        // key: number
        // value: counter
        int excludedSize = frequencyCounterMap.size() - k;
        // max heap 保留的是頻率最低的 m - k個元素
        PriorityQueue<Map.Entry<Integer, Integer>> maxHeap = new PriorityQueue<>(
                (a, b) -> Integer.compare(b.getValue(), a.getValue()));
        for (Map.Entry<Integer, Integer> entry : frequencyCounterMap.entrySet()) {
            maxHeap.offer(entry);
            if (maxHeap.size() > excludedSize) {
                maxHeap.poll();
            }
        }
        Set<Integer> excluded = new HashSet<>();
        while (!maxHeap.isEmpty()) {
            excluded.add(maxHeap.poll().getKey());
        }
        int[] rtnArr = new int[k];
        int index = 0;
        for (int num : frequencyCounterMap.keySet()) {
            if (!excluded.contains(num)) {
                rtnArr[index++] = num;
            }
        }
        return rtnArr;
    }

    // n 是 nums arr長度
    // m 是不同數字的數量
    // HashMap time complexity : O(n)
    // add m element to Max Heap time complexity : O(m logm)
    // poll k times O(k logm)
    // 總時間 O (n + mlogm)
    // hashMap 空間 O(m)
    // pq 空間 O(m)
    public int[] topKFrequentMaxHeap(int[] nums, int k) {
        // pq frquency number
        Map<Integer, Integer> frequencyCounterMap = new HashMap<>();
        PriorityQueue<Map.Entry<Integer, Integer>> queue = new PriorityQueue<>(
                (a, b) -> Integer.compare(b.getKey(), a.getKey()));
        int[] rtnArr = new int[k];
        for (int n : nums) {
            frequencyCounterMap.put(n, frequencyCounterMap.getOrDefault(n, 0) + 1);
        }
        for (Map.Entry<Integer, Integer> entry : frequencyCounterMap.entrySet()) {
            // 這邊完全可以改前面queue的comparator而不需要new 一個entry
            Map.Entry<Integer, Integer> reverserEntry = Map.entry(entry.getValue(), entry.getKey());
            queue.offer(reverserEntry);
        }
        for (int i = 0; i < k; i++) {
            Map.Entry<Integer, Integer> entry = queue.poll();
            rtnArr[i] = entry.getValue();
        }
        return rtnArr;
    }
}
