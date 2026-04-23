import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class StringArtGenerator {

    public static void main(String[] args) throws Exception {
        StringArtConfig config = new StringArtConfig();
        InputFileResolver inputFileResolver = new InputFileResolver();
        ImagePreprocessor imagePreprocessor = new ImagePreprocessor();
        GeometryService geometryService = new GeometryService();
        StringArtService stringArtService = new StringArtService(config, geometryService);
        OutputWriter outputWriter = new OutputWriter();

        File inputFile = inputFileResolver.resolveInputFile(args);
        BufferedImage input = ImageIO.read(inputFile);
        if (input == null) {
            throw new IllegalArgumentException("Could not read image: " + inputFile.getAbsolutePath());
        }

        BufferedImage prepared = imagePreprocessor.prepareTargetImage(input, config.getCanvasSize());
        StringArtResult result = stringArtService.generate(prepared);

        outputWriter.writeAll(result, "string_art_preview.png", "string_art_instructions.txt", "nail_positions.txt");

        System.out.println("Done.");
        System.out.println("Input image:   " + inputFile.getAbsolutePath());
        System.out.println("Preview image: string_art_preview.png");
        System.out.println("Instructions:  string_art_instructions.txt");
        System.out.println("Nail list:     nail_positions.txt");
    }
}
