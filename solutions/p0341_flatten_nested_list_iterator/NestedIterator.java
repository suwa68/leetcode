package solutions.p0341_flatten_nested_list_iterator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * LeetCode 341. Flatten Nested List Iterator
 * https://leetcode.com/problems/flatten-nested-list-iterator/
 *
 * 給定巢狀整數串列 nestedList，每個元素可能是整數，也可能是巢狀串列。
 * 實作迭代器，依原本由左至右的順序，逐一回傳攤平後的整數。
 *
 * NestedIterator(nestedList)：初始化迭代器。
 * next()：回傳下一個整數；呼叫前保證仍有下一個整數。
 * hasNext()：判斷是否還有下一個整數；重複呼叫不能跳過整數。
 *
 * 範例（依序呼叫 next() 取得的結果）：
 * nestedList = [[1, 1], 2, [1, 1]] → [1, 1, 2, 1, 1]
 * nestedList = [1, [4, [6]]] → [1, 4, 6]
 */
public class NestedIterator implements Iterator<Integer> {
    // 有兩種方式做到
    // way 1 : eager init 物件初始化時就flatten 完畢
    // way 2 : lazy init 調用方法時才一步一步的解決,透過stack可以persist目前處理到哪裡
    private Deque<NestedInteger> stack;

    public NestedIterator(List<NestedInteger> nestedList) {
        stack = new ArrayDeque<>();
        // stack性質,從list end開始push
        for (int i = nestedList.size() - 1; i >= 0; i--) {
            stack.push(nestedList.get(i));
        }
    }

    @Override
    public Integer next() {
        if (!hasNext()) {
            // throw new NoSuchElementException();
            return null;
        }
        return stack.pop().getInteger();
    }

    // 不能單從Stack is Empty 判斷
    // if stack is not empty 但後續取出的內容都是empty list 也是empty
    // 此function不變量: 不斷展開stack top的元素,一直到1. stack is empty or 2. stack top is
    // integer
    @Override
    public boolean hasNext() {
        if (stack.isEmpty()) {
            return false;
        }
        while (!stack.isEmpty() && !stack.peek().isInteger()) {
            NestedInteger nestedInteger = stack.pop();
            dfsStack(nestedInteger, stack);
        }
        return !stack.isEmpty();
    }

    private void dfsStack(NestedInteger nestedInteger, Deque<NestedInteger> stack) {
        // if (nestedInteger.isInteger()) {
        // stack.push(nestedInteger);
        // } else {
        // while 進入條件已確定 nestedIntger peek is not integer
        for (int i = nestedInteger.getList().size() - 1; i >= 0; i--) {
            // dfsStack(nEle, stack);
            stack.push(nestedInteger.getList().get(i));
        }
        // }
    }

    // 如果只是要flatten那就是一個tree
    private List<Integer> flatten(List<NestedInteger> nestedList) {
        List<Integer> rtnList = new ArrayList<>();
        for (NestedInteger n : nestedList) {
            // flatten不需處理是否為integer
            dfs(n, rtnList);
        }
        return rtnList;
    }

    private void dfs(NestedInteger n, List<Integer> rtnList) {
        if (n.isInteger()) {
            rtnList.add(n.getInteger());
        } else {
            for (NestedInteger nEle : n.getList()) {
                dfs(nEle, rtnList);
            }
        }
    }
}
