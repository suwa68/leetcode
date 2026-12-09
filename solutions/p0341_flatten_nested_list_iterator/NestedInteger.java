package solutions.p0341_flatten_nested_list_iterator;

import java.util.List;

/**
 * LeetCode 341 提供的介面；提交時不需要自行實作。
 * 每個 NestedInteger 儲存一個整數，或一個巢狀串列。
 */
public interface NestedInteger {
    // 若儲存的是單一整數，回傳 true；若是串列，回傳 false。
    boolean isInteger();

    // 回傳單一整數；若儲存的是串列，回傳 null。
    Integer getInteger();

    // 回傳巢狀串列；若儲存的是單一整數，回傳 null。
    List<NestedInteger> getList();
}
