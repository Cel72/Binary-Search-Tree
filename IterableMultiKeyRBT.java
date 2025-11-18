
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import java.util.Collections;


import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Stack;
public class IterableMultiKeyRBT<T extends Comparable<T>> extends RedBlackTree<KeyListInterface<T>>
        implements IterableMultiKeySortedCollectionInterface<T> {
    // declare starting point
    private Comparable<T> iterationStartPoint;
    // declare a num of keys stored in the tree
    private int numberOfKeys = 0;
    // declare constructor
    public IterableMultiKeyRBT() {
        super();
        this.iterationStartPoint = null;
        this.numberOfKeys = 0;
    }

    /**
     * Inserts value into tree that can store multiple objects per key by keeping
     * lists of objects in each node of the tree.
     * @param key object to insert
     * @return true if a new node was inserted, false if the key was added into an existing node
     */
    public boolean insertSingleKey(T key) {

        // Check if there is a keyList with current key

        Node<KeyListInterface<T>> existingNode = this.findNode(new KeyList<>(key));

        // If the node with the key exists
        if (existingNode != null) {
            // Add the key to the existing KeyList
            existingNode.data.addKey(key);
            numberOfKeys++;
            // no new node was created, but key is inserted
            return false;
        } else {
            // Create a new KeyList and insert it into the tree.
            KeyList<T> newKeyList = new KeyList<>(key);
            // newKeyList.addKey(key);
            this.insert(newKeyList);
            numberOfKeys++;
            // new node is created
            return true;
        }

    }


    /**
     * @return the number of values in the tree.
     */
    public int numKeys() {
        // return the number of keys in the tree
        return numberOfKeys;
    }

    /**
     * Provides an in-order iterator over the tree's keys, starting from the set start point (if provided).
     *
     * @return Iterator<T> Iterates over keys in ascending order, including duplicates.
     */
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            // initialize new stack
            private Stack<Node<KeyListInterface<T>>> nodeStack = getStartStack();
            // declare current iterator
            private Iterator<T> currentListIterator;

            // instance initializer block
            {
                if (nodeStack.isEmpty()) {
                    currentListIterator = Collections.emptyIterator();
                } else {
                    currentListIterator = nodeStack.peek().data.iterator();
                }
            }

            @Override
            public boolean hasNext() {
                while (true) {
                    // Check if current list has more keys
                    if (currentListIterator.hasNext()) {
                        return true;
                    }

                    // If current list is exhausted, pop from stack and setup for next node
                    if (!nodeStack.isEmpty()) {
                        Node<KeyListInterface<T>> currentNode = nodeStack.pop();

                        // If right child is present, push onto stack
                        if (currentNode.down[1] != null) {
                            nodeStack.push(currentNode.down[1]);
                        }

                        // If more nodes are on the stack, get the next list to iterate
                        if (!nodeStack.isEmpty()) {
                            currentListIterator = nodeStack.peek().data.iterator();
                        }
                    } else {
                        // No more nodes or keys to iterate through
                        return false;
                    }
                }
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return currentListIterator.next();
            }
        };
    }

    /**
     * Helper method for iterator only to visit the nodes that are equal to or greater
     * than the start point
     *
     */
    protected Stack<Node<KeyListInterface<T>>> getStartStack() {
        Stack<Node<KeyListInterface<T>>> stack = new Stack<>();
        Node<KeyListInterface<T>> current = root;

        while (current != null) {
            // no iteration start point is set
            if (iterationStartPoint == null || iterationStartPoint.compareTo(current.data.iterator().next()) <= 0) {
                //  initialize stack with the nodes on the path from the root
                stack.push(current);
                current = current.down[0];
            } else {
                // iteration start point is set with keys equal to or larger than the start point
                current = current.down[1];
            }
        }
        return stack;
    }


    /**
     * Sets the starting point for iterations. Future iterations will start at the
     * starting point or the key closest to it in the tree. This setting is remembered
     * until it is reset. Passing in null disables the starting point.
     * @param startPoint the start point to set for iterations
     */
    public void setIterationStartPoint(Comparable<T> startPoint) {
        this.iterationStartPoint = startPoint;
    }
    /**
     * Remove all the node from the list
     *
     */
    @Override
    public void clear() {
        super.clear();
        this.numberOfKeys = 0;
    }

    /** Test Case 1: Basic Insertion and Size Check:
     * Check if the tree contains the correct number of keys after insertion.
     */
    @Test
    void testSizeCheck() {
        // initialize empty tree
        IterableMultiKeyRBT<Integer> tree = new IterableMultiKeyRBT<>();
        // insert several keys
        tree.insertSingleKey(1);
        tree.insertSingleKey(2);
        tree.insertSingleKey(3);
        // true if the tree has 3 keys
        Assertions.assertEquals(3, tree.numKeys());

    }

    /** Test Case 2: Empty Iterator Check:
     * Check if an empty tree's iterator has no next element.
     */
    @Test
    void testEmptyIterator() {
        // initialize empty tree
        IterableMultiKeyRBT<Integer> tree = new IterableMultiKeyRBT<>();
        // initialize empty iterator for the tree
        Iterator<Integer> itr = tree.iterator();
        // false if the iterator has element
        Assertions.assertFalse(itr.hasNext());

    }

    /** Test Case 3: Test iteration starting point:
     * Check iterator behavior from a specified start point in the tree.
     */
    @Test
    void testStartPoint() {
        // initialize empty tree
        IterableMultiKeyRBT<Integer> tree = new IterableMultiKeyRBT<>();
        // insert keys into the tree
        tree.insertSingleKey(1);
        tree.insertSingleKey(2);
        tree.insertSingleKey(3);
        // set the start point for the iterator
        tree.setIterationStartPoint(2);
        // initialize the iterator for the tree
        Iterator<Integer> itr = tree.iterator();
        // test the iteration based on the start point
        Assertions.assertTrue(itr.hasNext());
        // expect 2 as the starting point is 2
        Assertions.assertEquals(2, itr.next());
        Assertions.assertTrue(itr.hasNext());
        // expect 3 because after 2 is 3
        Assertions.assertEquals(3, itr.next());
        Assertions.assertFalse(itr.hasNext());
    }



}