import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class Huffman {
    private static final int BASE_BLOCK_SIZE = 64 * 1024;
    private final String inputFilePath;
    private int n;
    private int bufferSize;
    public Huffman(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }
    public Huffman(String inputFilePath, int n) {
        this.inputFilePath = inputFilePath;
        this.n = n;
        this.bufferSize = n * BASE_BLOCK_SIZE;
    }
    private Map<Symbol, Long> countFrequencies() {
        Map<Symbol, Long> frequencyMap = new HashMap<>();
        byte[] readBuffer = new byte[bufferSize];
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(inputFilePath))) {
            int bytesRead;
            while ((bytesRead = inputStream.readNBytes(readBuffer, 0, bufferSize)) > 0) {
                for(int i=0;i<bytesRead;i+=n){
                    int end=Math.min(i+n,bytesRead);
                    byte[] batch=Arrays.copyOfRange(readBuffer, i, end);
                    Symbol symbol = new Symbol(batch);
                    frequencyMap.put(symbol, frequencyMap.getOrDefault(symbol, 0L) + 1);
                }
            }
        } catch (FileNotFoundException exception) {
            System.out.println("File does not exist: " + inputFilePath);
            return  null;
        } catch (IOException exception) {
            System.out.println("Cannot read file: " + exception.getMessage());
            return  null;
        }
        return  frequencyMap;
    }






    private Node buildTree(Map<Symbol, Long> frequencyMap) {
        if (frequencyMap.isEmpty()) {
            return null;
        }
        PriorityQueue<Node> minHeap = new PriorityQueue<>();
        for (Map.Entry<Symbol, Long> entry : frequencyMap.entrySet()) {
            minHeap.add(new Node(entry.getKey(), entry.getValue()));
        }

        while (minHeap.size() > 1) {
            Node left = minHeap.poll();
            Node right = minHeap.poll();
            long combinedFrequency = left.getFrequency() + right.getFrequency();
            Node parent = new Node(combinedFrequency, left, right);
            minHeap.add(parent);
        }
        return minHeap.poll();
    }

   private Map<Symbol, String> generateCodewords(Node root) {
        Map<Symbol, String> codewords = new HashMap<>();
        dfs(root, "", codewords);
        return codewords;
    }

    private void dfs(Node node, String soFar, Map<Symbol, String> codewords) {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            codewords.put(node.getSymbol(), soFar.isEmpty() ? "0" : soFar);
            return;
        }

        dfs(node.getLeft(), soFar + "0", codewords);
        dfs(node.getRight(), soFar + "1", codewords);
    }
    
  public void compress() {
        Map<Symbol, Long> frequencyMap = countFrequencies();
        if (frequencyMap == null || frequencyMap.isEmpty()) {
            return;
        }

        Node root = buildTree(frequencyMap);
        Map<Symbol, String> codewords = generateCodewords(root);

        System.out.println("Unique symbols found: " + frequencyMap.size());
        System.out.println("Codewords generated: " + codewords.size());
    }

    public void decompress() {
        //the decompress logic 
    }
}