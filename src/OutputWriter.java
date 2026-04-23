import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class OutputWriter {

    public void writeAll(StringArtResult result, String previewPath, String instructionsPath, String nailsPath) throws IOException {
        ImageIO.write(result.getPreview(), "png", new File(previewPath));
        writeInstructions(result.getConnections(), instructionsPath);
        writeNails(result.getNails(), nailsPath);
    }

    public void drawNails(Graphics2D graphics, List<Nail> nails) {
        graphics.setColor(new Color(180, 0, 0));
        for (Nail nail : nails) {
            Shape marker = new Ellipse2D.Double(nail.getX() - 2, nail.getY() - 2, 4, 4);
            graphics.fill(marker);
        }
    }

    private void writeInstructions(List<int[]> connections, String path) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write("String Art Instructions\n");
            writer.write("=======================\n\n");
            writer.write("Each line is: from_nail -> to_nail\n\n");

            for (int index = 0; index < connections.size(); index++) {
                int[] connection = connections.get(index);
                writer.write(String.format("%4d: %d -> %d%n", index + 1, connection[0], connection[1]));
            }
        }
    }

    private void writeNails(List<Nail> nails, String path) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write("Nail Positions\n");
            writer.write("==============\n\n");
            writer.write("index, x, y\n");

            for (int index = 0; index < nails.size(); index++) {
                Nail nail = nails.get(index);
                writer.write(index + ", " + nail.getX() + ", " + nail.getY() + "\n");
            }
        }
    }
}
