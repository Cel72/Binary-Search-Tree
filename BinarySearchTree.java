import java.util.LinkedList;
import java.util.Stack;


/**
 * Binary Search Tree implementation with a Node inner class for representing
 * the nodes of the tree. We will turn this Binary Search Tree into a self-balancing
 * tree as part of project 1 by modifying its insert functionality.
 * In week 0 of project 1, we will start this process by implementing tree rotations.
 */
public class BinarySearchTree<T extends Comparable<T>> implements SortedCollectionInterface<T> {

    /**
     * This class represents a node holding a single value within a binary tree.
     */
    protected static class Node<T> {
        public T data;

        // up stores a reference to the node's parent
        public Node<T> up;
        // The down array stores references to the node's children:
        // - down[0] is the left child reference of the node,
        // - down[1] is the right child reference of the node.
        // The @SupressWarning("unchecked") annotation is use to supress an unchecked
        // cast warning. Java only allows us to instantiate arrays without generic
        // type parameters, so we use this cast here to avoid future casts of the
        // node type's data field.
        @SuppressWarnings("unchecked")
        public Node<T>[] down = (Node<T>[])new Node[2];
        public Node(T data) { this.data = data; }

        /**
         * @return true when this node has a parent and is the right child of
         * that parent, otherwise return false
         */
        public boolean isRightChild() {
            return this.up != null && this.up.down[1] == this;
        }

    }

    protected Node<T> root; // reference to root node of tree, null when empty
    protected int size = 0; // the number of values in the tree

    /**
     * Inserts a new data value into the tree.
     * This tree will not hold null references, nor duplicate data values.
     * @param data to be added into this binary search tree
     * @return true if the value was inserted, false if is was in the tree already
     * @throws NullPointerException when the provided data argument is null
     */
    public boolean insert(T data) throws NullPointerException {
        if (data == null)
            throw new NullPointerException("Cannot insert data value null into the tree.");
        return this.insertHelper(new Node<>(data));
    }

    /**
     * Performs a naive insertion into a binary search tree: adding the new node
     * in a leaf position within the tree. After this insertion, no attempt is made
     * to restructure or balance the tree.
     * @param node the new node to be inserted
     * @return true if the value was inserted, false if is was in the tree already
     * @throws NullPointerException when the provided node is null
     */
    protected boolean insertHelper(Node<T> newNode) throws NullPointerException {
        if(newNode == null) throw new NullPointerException("new node cannot be null");

        if (this.root == null) {
            // add first node to an empty tree
            root = newNode;
            size++;
            return true;
        } else {
            // insert into subtree
            Node<T> current = this.root;
            while (true) {
                int compare = newNode.data.compareTo(current.data);
                if (compare == 0) {
                    return false;
                } else if (compare < 0) {
                    // insert in left subtree
                    if (current.down[0] == null) {
                        // empty space to insert into
                        current.down[0] = newNode;
                        newNode.up = current;
                        this.size++;
                        return true;
                    } else {
                        // no empty space, keep moving down the tree
                        current = current.down[0];
                    }
                } else {
                    // insert in right subtree
                    if (current.down[1] == null) {
                        // empty space to insert into
                        current.down[1] = newNode;
                        newNode.up = current;
                        this.size++;
                        return true;
                    } else {
                        // no empty space, keep moving down the tree
                        current = current.down[1];
                    }
                }
            }
        }
    }

    /**
     * Performs the rotation operation on the provided nodes within this tree.
     * When the provided child is a left child of the provided parent, this
     * method will perform a right rotation. When the provided child is a
     * right child of the provided parent, this method will perform a left rotation.
     * When the provided nodes are not related in one of these ways, this method
     * will throw an IllegalArgumentException.
     * @param child is the node being rotated from child to parent position
     *      (between these two node arguments)
     * @param parent is the node being rotated from parent to child position
     *      (between these two node arguments)
     * @throws IllegalArgumentException when the provided child and parent
     *      node references are not initially (pre-rotation) related that way
     */

        protected void rotate(Node<T> child, Node<T> parent) throws IllegalArgumentException {
        // Check if the parent or child are null, if null, throw exceptions
         if (child == null || parent == null) {
            throw new NullPointerException("Child or parent cannot be null");
        }

        // Check if child and parent are child-parent relationship, if not, throw exception
        if (child != parent.down[0] && child != parent.down[1]) {
            throw new IllegalArgumentException("The nodes are not in parent-child relation.");
        }

        // Perform right rotation if child is the left child of parent
        if (child == parent.down[0]) {
            // Update the parent of the right child of child to be parent, if there exists grandparent
            if (child.down[1] != null) {
                child.down[1].up = parent;
            }
            parent.down[0] = child.down[1];

            // Set child's right child to parent
            child.down[1] = parent;

            // Update child's parent to grandparent
            child.up = parent.up;

            // Check if grandparent is null, if not, replace its child position with child
            if (parent.up != null) {
                if (parent == parent.up.down[0]) {
                    parent.up.down[0] = child;
                } else {
                    parent.up.down[1] = child;
                }
            } else {
                // Update child to be the root
                root = child;
            }
        } else {
            // Perform left rotation if child is the right child of parent
            // Update the parent of the left child of child to be parent, if there exists grandparent
            if (child.down[0] != null) {
                child.down[0].up = parent;
            }
            parent.down[1] = child.down[0];

            // Set child's left child to parent
            child.down[0] = parent;

            // Update child's parent to grandparent
            child.up = parent.up;

            // Check if grandparent is null, if not, replace its child position with child
            if (parent.up != null) {
                if (parent == parent.up.down[0]) {
                    parent.up.down[0] = child;
                } else {
                    parent.up.down[1] = child;
                }
            } else {
                // Update child to be the root
                root = child;
            }

        }
    }



    /**
     * Get the size of the tree (its number of nodes).
     * @return the number of nodes in the tree
     */
    public int size() {
        return size;
    }

    /**
     * Method to check if the tree is empty (does not contain any node).
     * @return true of this.size() returns 0, false if this.size() != 0
     */
    public boolean isEmpty() {
        return this.size() == 0;
    }

    /**
     * Checks whether the tree contains the value *data*.
     * @param data a comparable for the data value to check for
     * @return true if *data* is in the tree, false if it is not in the tree
     */
    public boolean contains(Comparable<T> data) {
        // null references will not be stored within this tree
        if (data == null) {
            throw new NullPointerException("This tree cannot store null references.");
        } else {
            Node<T> nodeWithData = this.findNode(data);
            // return false if the node is null, true otherwise
            return (nodeWithData != null);
        }
    }

    /**
     * Removes all keys from the tree.
     */
    public void clear() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Helper method that will return the node in the tree that contains a specific
     * key. Returns null if there is no node that contains the key.
     * @param data the data value for which we want to find the node that contains it
     * @return the node that contains the data value or null if there is no such node
     */
    protected Node<T> findNode(Comparable<T> data) {
        Node<T> current = this.root;
        while (current != null) {
            int compare = data.compareTo(current.data);
            if (compare == 0) {
                // we found our value
                return current;
            } else if (compare < 0) {
                if (current.down[0] == null) {
                    // we have hit a null node and did not find our node
                    return null;
                }
                // keep looking in the left subtree
                current = current.down[0];
            } else {
                if (current.down[1] == null) {
                    // we have hit a null node and did not find our node
                    return null;
                }
                // keep looking in the right subtree
                current = current.down[1];
            }
        }
        return null;
    }

    /**
     * This method performs an inorder traversal of the tree. The string
     * representations of each data value within this tree are assembled into a
     * comma separated string within brackets (similar to many implementations
     * of java.util.Collection, like java.util.ArrayList, LinkedList, etc).
     * @return string containing the ordered values of this tree (in-order traversal)
     */
    public String toInOrderString() {
        // generate a string of all values of the tree in (ordered) in-order
        // traversal sequence
        StringBuffer sb = new StringBuffer();
        sb.append("[ ");
        if (this.root != null) {
            Stack<Node<T>> nodeStack = new Stack<>();
            Node<T> current = this.root;
            while (!nodeStack.isEmpty() || current != null) {
                if (current == null) {
                    Node<T> popped = nodeStack.pop();
                    sb.append(popped.data.toString());
                    if(!nodeStack.isEmpty() || popped.down[1] != null) sb.append(", ");
                    current = popped.down[1];
                } else {
                    nodeStack.add(current);
                    current = current.down[0];
                }
            }
        }
        sb.append(" ]");
        return sb.toString();
    }

    /**
     * This method performs a level order traversal of the tree. The string
     * representations of each data value
     * within this tree are assembled into a comma separated string within
     * brackets (similar to many implementations of java.util.Collection).
     * This method will be helpful as a helper for the debugging and testing
     * of your rotation implementation.
     * @return string containing the values of this tree in level order
     */
    public String toLevelOrderString() {
        StringBuffer sb = new StringBuffer();
        sb.append("[ ");
        if (this.root != null) {
            LinkedList<Node<T>> q = new LinkedList<>();
            q.add(this.root);
            while(!q.isEmpty()) {
                Node<T> next = q.removeFirst();
                if(next.down[0] != null) q.add(next.down[0]);
                if(next.down[1] != null) q.add(next.down[1]);
                sb.append(next.data.toString());
                if(!q.isEmpty()) sb.append(", ");
            }
        }
        sb.append(" ]");
        return sb.toString();
    }

    public String toString() {
        return "level order: " + this.toLevelOrderString() +
                "\nin order: " + this.toInOrderString();
    }

    // Implement at least 3 tests using the methods below. You can
    // use your notes from lecture for ideas of rotation examples to test with.
    // Make sure to include rotations at the root of a tree in your test cases.
    // Give each of the methods a meaningful header comment that describes what is being
    // tested and make sure your tests have inline comments that help with reading your test code.
    // If you'd like to add additional tests, then name those methods similar to the ones given below.
    // Eg: public static boolean test4() {}
    // Do not change the method name or return type of the existing tests.
    // You can run your tests through the static main method of this class.


    /**
     * Test Case 1: Right Rotation on rotation method.
     * This method will check the validation of rotation method.
     * After insertion of three nodes and a right rotation, the tree should be balanced.
     * And the in-order traversal should remain unchanged, Level-order traversal will change.
     */


    public static boolean test1() {

        // Create a Binary Search Tree and Insert nodes in descending order
        BinarySearchTree<Integer> tree1 = new BinarySearchTree<>();
        tree1.insert(3);
        tree1.insert(2);
        tree1.insert(1);
        //System.out.println(tree1.toInOrderString());
        // Perform a right rotation around the nodes 20 (child) and 30 (parent)
        tree1.rotate(tree1.root.down[0], tree1.root);

        // In-order traversal remains the same after the rotation
        String result1 = tree1.toInOrderString();
        boolean isCorrect1 = "[ 1, 2, 3 ]".equals(result1);
        // Level-order traversal will change after the rotation.
        String result2 = tree1.toLevelOrderString();
        boolean isCorrect2 = "[ 2, 1, 3 ]".equals(result2);
        return isCorrect1 && isCorrect2;
    }
    /**
     * Test Case 2: Left Rotation on rotation method.
     * This method will check the validation of rotation method.
     * After insertion of three nodes and a right rotation, the tree should be balanced.
     * And the In-order traversal should remain unchanged,
     * And the Level-order traversal will change.
     */
    public static boolean test2() {
        // Create a Binary Search Tree and Insert nodes in descending order
        BinarySearchTree<Integer> tree2 = new BinarySearchTree<>();
        tree2.insert(1);
        tree2.insert(2);
        tree2.insert(3);

        // Perform a left rotation on nodes 20 (child) and 10 (parent)
        tree2.rotate(tree2.root.down[1], tree2.root);

        // In-order traversal remain the same after the rotation
        String result1 = tree2.toInOrderString();
        boolean isCorrect1 = "[ 1, 2, 3 ]".equals(result1);
        // Level-order traversal will change after the rotation.
        String result2 = tree2.toLevelOrderString();
        boolean isCorrect2 = "[ 2, 1, 3 ]".equals(result2);

        return isCorrect1 && isCorrect2;

    }
    /**
     * Test Case 3: Left Rotation on rotation method.
     * This method will check the validation of rotation method.
     * After insertion of five nodes and a left rotation, the tree should be balanced.
     * And the In-order traversal should remain unchanged
     * And the Level-order traversal will change
     */
    public static boolean test3() {
        // Create a Binary Search Tree and Insert nodes in descending order
        BinarySearchTree<Integer> tree3 = new BinarySearchTree<>();
        tree3.insert(2);
        tree3.insert(5);
        tree3.insert(1);
        tree3.insert(6);
        tree3.insert(7);

        // Perform a left rotation on nodes 50 (child) and 20 (parent)
        tree3.rotate(tree3.root.down[1], tree3.root);

        // In-order traversal remain the same after the rotation
        String result1 = tree3.toInOrderString();
        boolean isCorrect1 = "[ 1, 2, 5, 6, 7 ]".equals(result1);
        // Verify that Level-order traversal will change after the rotation.
        String result2 = tree3.toLevelOrderString();
        boolean isCorrect2 = "[ 5, 2, 6, 1, 7 ]".equals(result2);

        return isCorrect1 && isCorrect2;

    }

    /**
     * Main method to run tests. If you'd like to add additional test methods, add a line for each
     * of them.
     * @param args
     */
    public static void main(String[] args) {
        System.out.println("Test 1 passed: " + test1());
        System.out.println("Test 2 passed: " + test2());
        System.out.println("Test 3 passed: " + test3());
    }

}