package com.core.java.java.interview;

public class MirrorBTree {

    static class Node {
        int data;
        Node left;
        Node right;


        public Node(int data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }
    public static void main(String[] args) {

        Node root = new Node(1);
        root.left = new Node(2);
        root.right = new Node(3);
        root.left.left = new Node(4);
        root.left.right = new Node(5);
        System.out.print("Before mirror: ");

        inOrder(root);

       mirror(root);
        System.out.print("\nAfter mirror: ");

        inOrder(root);

    }

    private static void mirror(Node root) {
        if(root==null) return;
        Node temp = root.left;
        root.left = root.right;
        root.right = temp;

        mirror(root.left);
        mirror(root.right);
    }

    private static void inOrder(Node root) {

        if(root==null) return;
        inOrder(root.left);
        System.out.print(root.data+" ");
        inOrder(root.right);
    }
}
