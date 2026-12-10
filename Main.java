import compress.HuffmanCompressor;
import decompress.HuffmanDecompressor;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage:");
            System.out.println("  Compress:   java Main c <absolute_path_to_input_file> <n>");
            System.out.println("  Decompress: java Main d <absolute_path_to_input_file>");
            return;
        }
        String mode = args[0];
        String inputFilePath = args[1];
        if (mode.equals("c")) {
            if (args.length < 3) {
                System.out.println("Error: Missing <n> for compression.");
                return;
            }
            int bytesPerSymbol = Integer.parseInt(args[2]);
            HuffmanCompressor compressor = new HuffmanCompressor(inputFilePath, bytesPerSymbol);
            compressor.compress();
        } else if (mode.equals("d")) {
            HuffmanDecompressor decompressor = new HuffmanDecompressor(inputFilePath);
            decompressor.decompress();
        } else {
            System.out.println("Invalid mode: " + mode + ". Use 'c' or 'd'.");
        }
    }
}