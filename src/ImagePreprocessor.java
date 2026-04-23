import java.awt.*;
import java.awt.image.BufferedImage;

public class ImagePreprocessor {

    public BufferedImage prepareTargetImage(BufferedImage original, int size) {
        BufferedImage square = cropToSquare(original);
        BufferedImage scaled = resize(square, size, size);
        BufferedImage grayscale = toGrayscale(scaled);
        applyCircularMask(grayscale, size * 0.46);
        return grayscale;
    }

    public double[][] imageToDarkness(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        double[][] darkness = new double[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y) & 0xff;
                darkness[y][x] = 1.0 - (rgb / 255.0);
            }
        }

        return darkness;
    }

    private BufferedImage cropToSquare(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int size = Math.min(width, height);
        int x = (width - size) / 2;
        int y = (height - size) / 2;
        return image.getSubimage(x, y, size, size);
    }

    private BufferedImage resize(BufferedImage image, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = resized.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(image, 0, 0, width, height, null);
        graphics.dispose();
        return resized;
    }

    private BufferedImage toGrayscale(BufferedImage image) {
        BufferedImage grayscale = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                int red = (rgb >> 16) & 0xff;
                int green = (rgb >> 8) & 0xff;
                int blue = rgb & 0xff;

                int gray = (int) Math.round(0.299 * red + 0.587 * green + 0.114 * blue);
                int packed = (gray << 16) | (gray << 8) | gray;
                grayscale.setRGB(x, y, packed);
            }
        }

        return grayscale;
    }

    private void applyCircularMask(BufferedImage image, double radius) {
        int width = image.getWidth();
        int height = image.getHeight();
        double centerX = width / 2.0;
        double centerY = height / 2.0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double dx = x - centerX;
                double dy = y - centerY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance > radius) {
                    image.setRGB(x, y, 0xFFFFFF);
                }
            }
        }
    }
}
