package de.tuberlin.dima.dbt.exercises.bplustree;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of a B+ tree.
 * <p>
 * The capacity of the tree is given by the capacity argument to the
 * constructor. Each node has at least {capacity/2} and at most {capacity} many
 * keys. The values are strings and are stored at the leaves of the tree.
 * <p>
 * For each inner node, the following conditions hold:
 * <p>
 * {pre}
 * Integer[] keys = innerNode.getKeys();
 * Node[] children = innerNode.getChildren();
 * {pre}
 * <p>
 * - All keys in {children[i].getKeys()} are smaller than {keys[i]}.
 * - All keys in {children[j].getKeys()} are greater or equal than {keys[i]}
 * if j > i.
 */
public class BPlusTree {

    ///// Implement these methods

    private LeafNode findLeafNode(Integer key, Node node,
                                  Deque<InnerNode> parents) {
        if (node instanceof LeafNode) {
            return (LeafNode) node;
        } else {
            InnerNode innerNode = (InnerNode) node;
            if (parents != null) {
                parents.push(innerNode);
            }
            // traverse inner nodes to find leaf node
            // START
            for (int i = 0; i < this.capacity; i++) {
                if (innerNode.getKeys()[i] == null || key < innerNode.getKeys()[i]) {
                    return findLeafNode(key, innerNode.getChildren()[i], parents);
                }
            }
            return findLeafNode(key, innerNode.getChildren()[this.capacity], parents);
            // STOP
        }
    }

    private String lookupInLeafNode(Integer key, LeafNode node) {
        // lookup value in leaf node
        // START
        for (int i = 0; i < this.capacity; i++) {
            if (node.getKeys()[i] == null) {
                break;
            }
            if (key.equals(node.getKeys()[i])) {
                return node.getValues()[i];
            }
        }
        // STOP
        return null;
    }

    private void insertIntoLeafNode(Integer key, String value,
                                    LeafNode node, Deque<InnerNode> parents) {
        // insert value into leaf node (and propagate changes up)
        // START
        boolean isLeafFull = node.getKeys()[this.capacity - 1] != null;
        if (!isLeafFull) {
            insertIntoLeafWithSpace(key, value, node);
        } else {
            LeafNode rightNewLeaf = insertIntoLeafWithoutSpace(key, value, node);
            insertToParent(rightNewLeaf.getKeys()[0], rightNewLeaf, parents);
        }
        // STOP
    }

    private String deleteFromLeafNode(Integer key, LeafNode node,
                                      Deque<InnerNode> parents) {
        // delete value from leaf node (and propagate changes up)
        // START
        if (node == null) {
            return null;
        }
        int keyIdx = findKeysIndexInLeaf(key, node);
        if (keyIdx == -1) {
            return null;
        } else {
            String value = node.getValues()[keyIdx];
            cleanKeysValuesAfterDeletion(keyIdx, node);
            // if necessary - steal or merge
            if (!parents.isEmpty() && node.getKeys()[this.capacity/2 - 1] == null) {
                InnerNode parent = parents.pop();
                if (
                        !tryStealingFromLeftSibling(node, parent) &&
                        !tryStealingFromRightSibling(node, parent) &&
                        !tryMergingWithRightSibling(node, parent) &&
                        !tryMergingWithLeftSibling(node,parent)
                ) {
                    throw new RuntimeException("Failed to correct the tree after delete!");
                }
            }
            return value;
        }
        // STOP
    }

    // START
    private void updateKeyInParentAfterStealingFromLeft(LeafNode leftSibling, LeafNode node, InnerNode parent, Integer newKey) {
        for (int i = 0; i < this.capacity; i++) {
            if (leftSibling.equals(parent.getChildren()[i]) &&
                    node.equals(parent.getChildren()[i + 1])) {
                Integer[] parentKeys = parent.getKeys();
                parentKeys[i] = newKey;
                parent.setKeys(parentKeys);
                break;
            }
        }
    }

    private void updateKeyInParentAfterStealingFromRight(LeafNode node, LeafNode rightSibling, InnerNode parent, Integer movedKey) {
        for (int i = 0; i < this.capacity; i++) {
            if (node.equals(parent.getChildren()[i]) &&
                    rightSibling.equals(parent.getChildren()[i + 1])) {
                Integer[] parentKeys = parent.getKeys();
                if (parentKeys[i] <= movedKey) {
                    parentKeys[i] = rightSibling.getKeys()[0];
                    parent.setKeys(parentKeys);
                }
                break;
            }
        }
    }

    private boolean tryStealingFromLeftSibling(LeafNode node, InnerNode parent) {
        LeafNode leftSibling = findLeftSibling(node, parent);
        if (leftSibling == null || leftSibling.getKeys()[this.capacity/2] == null) {
            return false;
        }
        Integer stolenKey = null;
        String stolenValue = null;
        for (int i = this.capacity - 1; i >= this.capacity / 2; i--) {
            if (leftSibling.getKeys()[i] != null) {
                Integer[] siblingKeys = leftSibling.getKeys();
                String[] siblingValues = leftSibling.getValues();
                stolenKey = siblingKeys[i];
                stolenValue = siblingValues[i];
                siblingKeys[i] = null;
                siblingValues[i] = null;
                leftSibling.setKeys(siblingKeys);
                leftSibling.setValues(siblingValues);
                break;
            }
        }
        Integer[] updatedKeys = new Integer[this.capacity];
        String[] updatedValues = new String[this.capacity];
        updatedKeys[0] = stolenKey;
        updatedValues[0] = stolenValue;
        for (int i = 1; i < this.capacity; i++) {
            updatedKeys[i] = node.getKeys()[i - 1];
            updatedValues[i] = node.getValues()[i - 1];
        }
        node.setKeys(updatedKeys);
        node.setValues(updatedValues);
        updateKeyInParentAfterStealingFromLeft(leftSibling, node, parent, stolenKey);
        return true;
    }

    private boolean tryStealingFromRightSibling(LeafNode node, InnerNode parent) {
        LeafNode rightSibling = findRightSibling(node, parent);
        if (rightSibling == null || rightSibling.getKeys()[this.capacity/2] == null) {
            return false;
        }
        Integer[] siblingKeys = rightSibling.getKeys();
        String[] siblingValues = rightSibling.getValues();
        Integer stolenKey = siblingKeys[0];
        String stolenValue = siblingValues[0];
        for (int i = 0; i < this.capacity - 1; i++) {
            siblingKeys[i] = siblingKeys[i + 1];
            siblingValues[i] = siblingValues[i + 1];
        }
        siblingKeys[this.capacity - 1] = null;
        siblingValues[this.capacity - 1] = null;
        rightSibling.setKeys(siblingKeys);
        rightSibling.setValues(siblingValues);

        Integer[] nodeKeys = node.getKeys();
        String[] nodeValues = node.getValues();
        nodeKeys[this.capacity/2 - 1] = stolenKey;
        nodeValues[this.capacity/2 - 1] = stolenValue;
        node.setKeys(nodeKeys);
        node.setValues(nodeValues);
        updateKeyInParentAfterStealingFromRight(node, rightSibling, parent, stolenKey);
        return true;
    }

    private boolean tryMergingWithRightSibling(LeafNode node, InnerNode parent) {
        LeafNode rightSibling = findRightSibling(node, parent);
        if (rightSibling == null || rightSibling.getKeys()[this.capacity/2] != null) {
            return false;
        }
        Integer[] mergedKeys = node.getKeys();
        String[] mergedValues = node.getValues();
        int j = 0;
        for (int i = 0; i < this.capacity; i++) {
            if (mergedKeys[i] == null) {
                mergedKeys[i] = rightSibling.getKeys()[j];
                mergedValues[i] = rightSibling.getValues()[j];
                j++;
            }
        }
        rightSibling.setKeys(mergedKeys);
        rightSibling.setValues(mergedValues);
        updateParentAfterMergingWithRight(node, parent);
        return true;
    }

    private boolean tryMergingWithLeftSibling(LeafNode node, InnerNode parent) {
        LeafNode leftSibling = findLeftSibling(node, parent);
        if (leftSibling == null || leftSibling.getKeys()[this.capacity/2] != null) {
            return false;
        }
        Integer[] mergedKeys = leftSibling.getKeys();
        String[] mergedValues = leftSibling.getValues();
        int j = 0;
        for (int i = 0; i < this.capacity; i++) {
            if (mergedKeys[i] == null) {
                mergedKeys[i] = node.getKeys()[j];
                mergedValues[i] = node.getValues()[j];
                j++;
            }
        }
        leftSibling.setKeys(mergedKeys);
        leftSibling.setValues(mergedValues);
        updateParentAfterMergingWithLeft(node, parent);
        return true;
    }

    private void updateParentAfterMergingWithRight(LeafNode node, InnerNode parent) {
        int nodeIdx = findLeafsIndexInParent(node, parent);
        Integer[] parentKeys = parent.getKeys();
        Node[] parentNodes = parent.getChildren();
        parentKeys[nodeIdx] = null;
        parentNodes[nodeIdx] = null;
//        if (nodeIdx > 0) {
//            parentKeys[nodeIdx - 1] = parentNodes[nodeIdx + 1].getKeys()[0];
//        }
        for (int i = nodeIdx; i < this.capacity; i++) {
            if (i < this.capacity - 1) {
                parentKeys[i] = parentKeys[i + 1];
            } else {
                parentKeys[i] = null;
            }
            parentNodes[i] = parentNodes[i + 1];
        }
        parentNodes[this.capacity] = null;
        if (parentKeys[0] == null) {
            this.root = parentNodes[0];
        } else {
            parent.setKeys(parentKeys);
            parent.setChildren(parentNodes);
        }
    }

    private void updateParentAfterMergingWithLeft(LeafNode node, InnerNode parent) {
        int nodeIdx = findLeafsIndexInParent(node, parent);
        Integer[] parentKeys = parent.getKeys();
        Node[] parentNodes = parent.getChildren();
        parentKeys[nodeIdx - 1] = null;
        parentNodes[nodeIdx] = null;
        if (parentKeys[0] == null) {
            this.root = parentNodes[nodeIdx - 1];
        } else {
            parent.setKeys(parentKeys);
            parent.setChildren(parentNodes);
        }
    }

    private LeafNode findLeftSibling(LeafNode node, InnerNode parent) {
        int nodeIndex = findLeafsIndexInParent(node, parent);
        if (nodeIndex == -1 || nodeIndex == 0) {
            return null;
        } else {
            return (LeafNode) parent.getChildren()[nodeIndex - 1];
        }
    }

    private LeafNode findRightSibling(LeafNode node, InnerNode parent) {
        int nodeIndex = findLeafsIndexInParent(node, parent);
        if (nodeIndex == -1 || nodeIndex == this.capacity) {
            return null;
        } else {
            return (LeafNode) parent.getChildren()[nodeIndex + 1];
        }
    }

    private int findLeafsIndexInParent(LeafNode node, InnerNode parent) {
        for (int i = 0; i < this.capacity + 1; i++) {
            if (node.equals(parent.getChildren()[i])) {
                return i;
            }
        }
        return -1;
    }

    private int findKeysIndexInLeaf(Integer key, LeafNode node) {
        for (int i = 0; i < this.capacity; i++) {
            if (node.getKeys()[i] != null && node.getKeys()[i].equals(key)) {
                return i;
            }
        }
        return -1;
    }

    private void cleanKeysValuesAfterDeletion(int keyIdx, LeafNode node) {
        Integer[] updatedKeys = node.getKeys();
        String[] updatedValues = node.getValues();
        for (int i = keyIdx; i < this.capacity - 1; i++) {
            updatedKeys[i] = updatedKeys[i + 1];
            updatedValues[i] = updatedValues[i + 1];
        }
        updatedKeys[this.capacity - 1] = null;
        updatedValues[this.capacity - 1] = null;
        node.setKeys(updatedKeys);
        node.setValues(updatedValues);
    }

    private void insertToParent(Integer key, Node createdChild, Deque<InnerNode> parents) {
        if (!parents.isEmpty()) {
            InnerNode node = parents.pop();
            boolean isNodeFull = node.getKeys()[this.capacity - 1] != null;
            if (!isNodeFull) {
                insertIntoInnerNodeWithSpace(key, createdChild, node);
            } else {
                InnerNode rightNewNode = insertIntoInnerNodeWithoutSpace(key, createdChild, node);
                Integer keyToParent = rightNewNode.getKeys()[0];
                Integer[] keysWithoutKeyToParent = new Integer[this.capacity];
                for (int i = 0; i < this.capacity - 1; i++) {
                    keysWithoutKeyToParent[i] = rightNewNode.getKeys()[i + 1];
                }
                rightNewNode.setKeys(keysWithoutKeyToParent);
                insertToParent(keyToParent, rightNewNode, parents);
            }
        } else {
            Integer[] keys = new Integer[this.capacity];
            keys[0] = key;
            Node[] children = new Node[this.capacity + 1];
            children[0] = this.root;
            children[1] = createdChild;
            this.root = new InnerNode(keys, children, this.capacity);
        }
    }

    private InnerNode insertIntoInnerNodeWithoutSpace(Integer key, Node child, InnerNode node) {
        List<Integer> keys = new ArrayList<>(Arrays.asList(node.getKeys()));
        keys.add(key);
        List<Integer> sortedKeys = keys.stream()
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());

        List<Node> nodes = new ArrayList<>(Arrays.asList(node.getChildren()));
        nodes.add(child);
        List<Node> sortedNodes = nodes.stream()
                .filter(Objects::nonNull)
                .sorted((n, m) -> n.getKeys()[0] < m.getKeys()[0] ? -1 : 1)
                .collect(Collectors.toList());

        Integer[] keysLeft = new Integer[this.capacity], keysRight = new Integer[this.capacity];
        Node[] childrenLeft = new Node[this.capacity + 1], childrenRight = new Node[this.capacity + 1];

        for (int i = 0; i < this.capacity/2; i++) {
            keysLeft[i] = sortedKeys.get(i);
            childrenLeft[i] = sortedNodes.get(i);
        }
        childrenLeft[this.capacity/2] = sortedNodes.get(this.capacity / 2);

        for (int i = this.capacity/2; i < sortedKeys.size(); i++) {
            keysRight[i - this.capacity/2] = sortedKeys.get(i);
            childrenRight[i - this.capacity/2] = sortedNodes.get(i + 1);
        }

        node.setKeys(keysLeft);
        node.setChildren(childrenLeft);
        return new InnerNode(keysRight, childrenRight, this.capacity);
    }

    private void insertIntoInnerNodeWithSpace(Integer key, Node child, InnerNode node) {
        Integer[] updatedKeys = new Integer[this.capacity];
        Node[] updatedChildren = new Node[this.capacity + 1];

        List<Integer> keys = new ArrayList<>(Arrays.asList(node.getKeys()));
        keys.add(key);
        List<Integer> sortedKeys = keys.stream()
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());

        List<Node> nodes = new ArrayList<>(Arrays.asList(node.getChildren()));
        nodes.add(child);
        List<Node> sortedNodes = nodes.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(n -> n.getKeys()[0]))
                .collect(Collectors.toList());;

        sortedKeys.toArray(updatedKeys);
        sortedNodes.toArray(updatedChildren);
        node.setKeys(updatedKeys);
        node.setChildren(updatedChildren);
    }

    private LeafNode insertIntoLeafWithoutSpace(Integer key, String value, LeafNode node) {
        List<Map.Entry<Integer, String>> sorted = getSortedListOfEntries(key, value, node);
        Integer[] keysLeft = new Integer[this.capacity], keysRight = new Integer[this.capacity];
        String[] valuesLeft = new String[this.capacity], valuesRight = new String[this.capacity];
        for (int i = 0; i < sorted.size(); i++) {
            if (i < this.capacity / 2) {
                keysLeft[i] = sorted.get(i).getKey();
                valuesLeft[i] = sorted.get(i).getValue();
            } else {
                int index = i - this.capacity / 2;
                keysRight[index] = sorted.get(i).getKey();
                valuesRight[index] = sorted.get(i).getValue();
            }
        }
        node.setKeys(keysLeft);
        node.setValues(valuesLeft);
        return new LeafNode(keysRight, valuesRight, this.capacity);
    }

    private void insertIntoLeafWithSpace(Integer key, String value, LeafNode node) {
        Integer[] updatedKeys = new Integer[this.capacity];
        String[] updatedValues = new String[this.capacity];
        List<Map.Entry<Integer, String>> sorted = getSortedListOfEntries(key, value, node);
        for (int i = 0; i < sorted.size(); i++) {
            updatedKeys[i] = sorted.get(i).getKey();
            updatedValues[i] = sorted.get(i).getValue();
        }
        node.setKeys(updatedKeys);
        node.setValues(updatedValues);
    }


    private <T> List<Map.Entry<Integer, T>> getSortedListOfEntries(Integer key, T value, Node node) {
        HashMap<Integer, T> map = new HashMap<>();
        for (int i = 0; i < this.capacity; i++) {
            if (node.getKeys()[i] != null) {
                map.put(node.getKeys()[i], (T) node.getPayload()[i]);
            }
        }
        map.put(key, value);
        Comparator<Map.Entry<Integer, T>> comparator = (a, b) -> a.getKey() < b.getKey() ? -1 : 1;
        return map.entrySet().stream().sorted(comparator).collect(Collectors.toList());
    }
    // STOP

    ///// Public API
    ///// These can be left unchanged

    /**
     * Lookup the value stored under the given key.
     * @return The stored value, or {null} if the key does not exist.
     */
    public String lookup(Integer key) {
        LeafNode leafNode = findLeafNode(key, root);
        return lookupInLeafNode(key, leafNode);
    }

    /**
     * Insert the key/value pair into the B+ tree.
     */
    public void insert(int key, String value) {
        Deque<InnerNode> parents = new LinkedList<>();
        LeafNode leafNode = findLeafNode(key, root, parents);
        insertIntoLeafNode(key, value, leafNode, parents);
    }

    /**
     * Delete the key/value pair from the B+ tree.
     * @return The original value, or {null} if the key does not exist.
     */
    public String delete(Integer key) {
        Deque<InnerNode> parents = new LinkedList<>();
        LeafNode leafNode = findLeafNode(key, root, parents);
        return deleteFromLeafNode(key, leafNode, parents);
    }

    ///// Leave these methods unchanged

    private int capacity = 0;

    private Node root;

    public BPlusTree(int capacity) {
        this(new LeafNode(capacity), capacity);
    }

    public BPlusTree(Node root, int capacity) {
        assert capacity % 2 == 0;
        this.capacity = capacity;
        this.root = root;
    }

    public Node rootNode() {
        return root;
    }

    public String toString() {
        return new BPlusTreePrinter(this).toString();
    }

    private LeafNode findLeafNode(Integer key, Node node) {
        return findLeafNode(key, node, null);
    }

}
