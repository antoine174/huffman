
package compress;
import model.Node;
import model.Symbol;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanCompressor {
    private static final int BASE_BLOCK_SIZE = 64 * 1024;
    private static final String STUDENT_ID = "23010303";
    private final String inputFilePath;
    private final int n;
    private final int bufferSize;
  
    public HuffmanCompressor(String inputFilePath, int n) {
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
    private void writeTree(Node node, DataOutputStream out) throws IOException {
        if (node.isLeaf()) {
            out.writeBoolean(true);
            byte[] symbolBytes = node.getSymbol().getBytes();
            out.writeInt(symbolBytes.length);
            out.write(symbolBytes);
            return;
        }

        out.writeBoolean(false);
        writeTree(node.getLeft(), out);
        writeTree(node.getRight(), out);
    }


    private void writeCompressedFile(Node root, Map<Symbol, String> codewords, File outputFile) {
        byte[] readBuffer = new byte[bufferSize];

        try (
            BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(inputFilePath));
            DataOutputStream outputStream = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(outputFile)))
        ) {
            outputStream.writeLong(root.getFrequency());
            writeTree(root, outputStream);

            int currentByte = 0;
            int bitCount = 0;
            int bytesRead;

            while ((bytesRead = inputStream.readNBytes(readBuffer, 0, bufferSize)) > 0) {
                for (int i = 0; i < bytesRead; i += n) {
                    int end = Math.min(i + n, bytesRead);
                    byte[] batch = Arrays.copyOfRange(readBuffer, i, end);
                    String codeword = codewords.get(new Symbol(batch));

                    for (int j = 0; j < codeword.length(); j++) {
                        currentByte = (currentByte << 1) | (codeword.charAt(j) - '0');
                        bitCount++;

                        if (bitCount == 8) {
                            outputStream.write(currentByte);
                            currentByte = 0;
                            bitCount = 0;
                        }
                    }
                }
            }

            if (bitCount > 0) {
                currentByte = currentByte << (8 - bitCount);
                outputStream.write(currentByte);
            }

        } catch (IOException exception) {
            System.out.println("Error writing compressed file: " + exception.getMessage());
        }
    }
  public void compress() {
        long startTime = System.currentTimeMillis();
        Map<Symbol, Long> frequencyMap = countFrequencies();
        if (frequencyMap == null || frequencyMap.isEmpty()) {
            return;
        }
        Node root = buildTree(frequencyMap);
        Map<Symbol, String> codewords = generateCodewords(root);

        File inputFile = new File(inputFilePath);
        String outputFileName = STUDENT_ID + "." + n + "." + inputFile.getName() + ".hc";
        File outputFile = new File(inputFile.getParent(), outputFileName);
        writeCompressedFile(root, codewords, outputFile);
        long endTime = System.currentTimeMillis();
        double compressionRatio = (double) outputFile.length() / inputFile.length();

        System.out.println("Compressed file: " + outputFile.getAbsolutePath());
        System.out.printf("Compression ratio: %.4f%n", compressionRatio);
        System.out.println("Compression time: " + (endTime - startTime) + " ms");
    }
 
}