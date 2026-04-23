import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;

public class InputFileResolver {

    public File resolveInputFile(String[] args) throws IOException {
        if (args.length < 1 || isPlaceholderArgument(args)) {
            File selected = promptForInputFile();
            if (selected == null) {
                printUsage();
                throw new IOException("No input image selected.");
            }
            return selected;
        }

        String inputPath = normalizeInputPath(args);
        File inputFile = new File(inputPath);

        if (!inputFile.exists()) {
            throw new IOException("Input file does not exist: " + inputFile.getAbsolutePath());
        }

        if (!inputFile.isFile()) {
            throw new IOException("Input path is not a file: " + inputFile.getAbsolutePath());
        }

        return inputFile;
    }

    private boolean isPlaceholderArgument(String[] args) {
        return args.length == 1 && "<input-image-path>".equals(args[0].trim());
    }

    private void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java StringArtGenerator <input-image-path>");
        System.out.println("  java -cp out/production/StringArtGenerator StringArtGenerator <input-image-path>");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java StringArtGenerator portrait.jpg");
        System.out.println("  java -cp out/production/StringArtGenerator StringArtGenerator /full/path/to/portrait.jpg");
        System.out.println();
        System.out.println("You can also run with no arguments and choose the image file in a file picker.");
    }

    private String normalizeInputPath(String[] args) {
        String rawPath = String.join(" ", args).trim();

        if (rawPath.startsWith("file://")) {
            rawPath = fileUrlToPath(rawPath);
        }

        rawPath = stripMatchingQuotes(rawPath);

        if (rawPath.startsWith("~")) {
            String home = System.getProperty("user.home");
            if (rawPath.equals("~")) {
                rawPath = home;
            } else if (rawPath.startsWith("~/") || rawPath.startsWith("~\\")) {
                rawPath = home + rawPath.substring(1);
            }
        }

        return rawPath;
    }

    private File promptForInputFile() {
        if (GraphicsEnvironment.isHeadless()) {
            return null;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose an input image");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int result = chooser.showOpenDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    private String fileUrlToPath(String fileUrl) {
        try {
            return new File(URI.create(fileUrl)).getPath();
        } catch (IllegalArgumentException e) {
            return fileUrl.substring("file://".length());
        }
    }

    private String stripMatchingQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
