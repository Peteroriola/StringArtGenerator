import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class StringArtResult {

    private List<int[]> connections = new ArrayList<>();
    private BufferedImage preview;
    private List<Nail> nails = new ArrayList<>();

    public List<int[]> getConnections() {
        return connections;
    }

    public void setConnections(List<int[]> connections) {
        this.connections = connections;
    }

    public BufferedImage getPreview() {
        return preview;
    }

    public void setPreview(BufferedImage preview) {
        this.preview = preview;
    }

    public List<Nail> getNails() {
        return nails;
    }

    public void setNails(List<Nail> nails) {
        this.nails = nails;
    }
}
