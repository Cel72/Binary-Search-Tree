import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * Red Black Tree implementation with a Node inner class for representing
 * the nodes of the tree.
 */
public class RedBlackTree<T extends Comparable<T>> extends BinarySearchTree<T> {
    /**
     * This class represents a node holding a single value within a red black tree.
     */
    protected static class RBTNode<T> extends Node<T> {
        public int blackHeight = 0;
        public RBTNode(T data) { super(data); }
        // up stores a reference to the node's parent
        public RBTNode<T> getUp() { return (RBTNode<T>)this.up; }
        // The down array stores references to the node's children:
        // - down[0] is the left child reference of the node,
        // - down[1] is the right child reference of the node.
        public RBTNode<T> getDownLeft() { return (RBTNode<T>)this.down[0]; }
        public RBTNode<T> getDownRight() { return (RBTNode<T>)this.down[1]; }
    }
    /**
     * Resolve any red property violations after inserting new node.
     * @param insert new red node
     * @throws NullPointerException when the provided node is null
     */
    protected void enforceRBTreePropertiesAfterInsert(RBTNode<T> newRedNode) {
        // If the new node or its parent is null, no action is needed.
        if (newRedNode == null || newRedNode.getUp() == null) {
            return;
        }

        RBTNode<T> parent = newRedNode.getUp();
        RBTNode<T> grandparent = parent.getUp();

        // If the grandparent is null, no action is needed.
        if (grandparent == null) {
            return;
        }

        // Check Aunt node
        RBTNode<T> aunt;
        if (parent == grandparent.getDownLeft()) {
            aunt = grandparent.getDownRight();
        } else {
            aunt = grandparent.getDownLeft();
        }


        // Insert new node as red node
        newRedNode.blackHeight = 0;

        // If Aunt node is red
        if (aunt != null && aunt.blackHeight == 0) {
            // Update parent and aunt nodes to be black nodes
            parent.blackHeight = 1;
            aunt.blackHeight = 1;
            // Update grandparent to be a red node
            grandparent.blackHeight = 0;
            // Call Recursively for enforceRBTreePropertiesAfterInsert method
            enforceRBTreePropertiesAfterInsert(grandparent);
            return;
        }

        // If aunt node is black or null
        // New node and parent are left child nodes to their parents
        if (newRedNode == parent.getDownLeft() && parent == grandparent.getDownLeft()) {
            // Rotate parent and grandparent
            rotate(parent, grandparent);
            // Update parent as a black node and grandparent as a red node
            parent.blackHeight = 1;
            grandparent.blackHeight = 0;
        }
        // New node and parent are the right nodes of their parents
        else if
        (newRedNode == parent.getDownRight() && parent == grandparent.getDownRight()) {
            // Rotate parent and grandparent
            rotate(parent, grandparent);
            // Update parent as a black node and grandparent as a red node
            parent.blackHeight = 1;
            grandparent.blackHeight = 0;
        }
        // New node is the left child and parent is the right child
        else if
        (newRedNode == parent.getDownLeft() && parent == grandparent.getDownRight()) {
            // Rotate new node and parent, then new node and grandparent
            rotate(newRedNode, parent);
            rotate(newRedNode, grandparent);
            // Update new node as black node and grandparent as red node
            newRedNode.blackHeight = 1;
            grandparent.blackHeight = 0;
        }
        // New node is the right child and parent is the left child
        else if (newRedNode == parent.getDownRight() && parent == grandparent.getDownLeft()) {
            // Rotate new node and parent, then new node and grandparent
            rotate(newRedNode, parent);
            rotate(newRedNode, grandparent);
            // Update new node as black node and grandparent as red node
            newRedNode.blackHeight = 1;
            grandparent.blackHeight = 0;
        }
    }

    /**
     * Inserts a new data value into the tree.
     * This tree will not hold null references
     * After implementing enforceRBTreePropertiesAfterInsert method
     * @param data to be added into this red black tree
     * @return true if the value was inserted, false if is was in the tree already
     * @throws NullPointerException when the provided data argument is null
     */
    @Override
    public boolean insert(T data) throws NullPointerException {
        if (data == null) {
            throw new NullPointerException("Cannot insert data value null into the tree.");
        }

        // Insert node and call insertHelper through Binary Search Tree class
        boolean inserted = this.insertHelper(new RBTNode<>(data));

        // If the node was inserted successfully, enforce RBTree Properties
        if (inserted) {
            Node<T> nodeLocated = findNode(data);
            RBTNode<T> newNode = (RBTNode<T>) nodeLocated;

            // Enforce Red-Black Tree properties after insertion
            enforceRBTreePropertiesAfterInsert(newNode);

            // Update root node as black node
            ((RBTNode<T>)root).blackHeight = 1;
        }

        return inserted;
    }



    /**
     * Test Case 1: Insertion without violation.
     * This method will check the inserion result.
     * After insertion of three nodes the tree should be balanced.
     * And the in-order traversal should remain unchanged.
     */
    @Test
    public void testInsertion1() {
        // initialize new RedBlackTree object newTree
        RedBlackTree<Integer> newTree =  new RedBlackTree<>();

        // insert three nodes
        newTree.insert(2);
        newTree.insert(1);
        newTree.insert(3);
        // check Insertion result
        String result1 = newTree.toInOrderString();
        Assertions.assertTrue(result1.equals("[ 1, 2, 3 ]"),
                "Insertion method fails!");
    }

    /**
     * Test Case 2: Insertion when the aunt node is red.
     * This method will check root's left child's color after insertion.
     * After insertion of four nodes the tree should rotate
     * The root's left child should be a black node.
     */
    @Test
    public void testInsertion2() {
        // initialize new RedBlackTree object newTree
        RedBlackTree<Integer> newTree =  new RedBlackTree<>();

        //Insert four nodes
        newTree.insert(2);
        newTree.insert(1);
        newTree.insert(3);
        newTree.insert(5);

        // retrieve root's left child and check its color
        RBTNode<Integer> node = (RBTNode<Integer>) newTree.root.down[0];
        // check if left child is a black node
        if (node.blackHeight == 0) {
            Assertions.fail("Node should be black");
        }
    }
    /**
     * Test Case 3: Insertion when the aunt node is null.
     * This method will check root's right child's color after insertion.
     * After insertion of five nodes the tree should rotate
     * And the root's right child should be a black node.
     */
    @Test
    public void testInsertion3() {
        // initialize new RedBlackTree object newTree
        RedBlackTree<Integer> newTree =  new RedBlackTree<>();
        //Insert five nodes
        newTree.insert(6);
        newTree.insert(3);
        newTree.insert(9);
        newTree.insert(10);
        newTree.insert(12);

        // retrieve root's right child and check its color
        RBTNode<Integer> node = (RBTNode<Integer>) newTree.root.down[1];
        // check if right child is a red node after insertion
	System.out.println(node.blackHeight);
        if (node.blackHeight == 0) {
            Assertions.fail("Node should be Black");
        }
    }



}
