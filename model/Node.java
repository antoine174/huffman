package model;
public class Node implements Comparable<Node> {
    private final Symbol symbol;
    private final long frequency;
    private final Node left;
    private final Node right;

    public Node(Symbol symbol, long frequency) {
        this.symbol = symbol;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }
    public Node(long frequency, Node left, Node right) {
        this.symbol = null;
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }
    public boolean isLeaf() {
        return left == null && right == null;
    }
    public Symbol getSymbol() {
        return symbol;
    }
    public long getFrequency() {
        return frequency;
    }
    public Node getLeft() {
        return left;
    }
    public Node getRight() {
        return right;
    }
    @Override
    public int compareTo(Node other) {
        return Long.compare(this.frequency, other.frequency);
    }
}