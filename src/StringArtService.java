import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StringArtService {

    private final StringArtConfig config;
    private final GeometryService geometryService;
    private final ImagePreprocessor imagePreprocessor;
    private final OutputWriter outputWriter;

    public StringArtService(StringArtConfig config, GeometryService geometryService) {
        this.config = config;
        this.geometryService = geometryService;
        this.imagePreprocessor = new ImagePreprocessor();
        this.outputWriter = new OutputWriter();
    }

    public StringArtResult generate(BufferedImage targetImage) {
        int size = targetImage.getWidth();
        List<Nail> nails = geometryService.createCircularNails(
                size,
                config.getNailCount(),
                config.getNailRadiusFactor()
        );
        double[][] residual = imagePreprocessor.imageToDarkness(targetImage);
        BufferedImage preview = createPreviewCanvas(size);
        Graphics2D graphics = preview.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        StringArtResult result = new StringArtResult();
        result.setPreview(preview);
        result.setNails(nails);

        Map<Long, Integer> lineUsage = new HashMap<>();
        int currentNail = 0;

        for (int step = 0; step < config.getThreadsToDraw(); step++) {
            StringArtCandidate best = config.isContinuousThread()
                    ? findBestFromCurrentNail(currentNail, nails, residual, lineUsage)
                    : findBestGlobalPair(nails, residual, lineUsage);

            if (best == null) {
                System.out.println("Stopped early at step " + step + ": no useful next line found.");
                break;
            }

            LineData chosen = best.getLine();
            darkenResidual(residual, chosen, config.getThreadDarkness());
            drawThread(graphics, nails.get(chosen.getFrom()), nails.get(chosen.getTo()));

            result.getConnections().add(new int[]{chosen.getFrom(), chosen.getTo()});
            incrementLineUsage(lineUsage, chosen.getFrom(), chosen.getTo());
            currentNail = chosen.getTo();

            if (step % 100 == 0) {
                System.out.printf(
                        "Step %d / %d, score=%.5f, line=(%d -> %d)%n",
                        step,
                        config.getThreadsToDraw(),
                        best.getScore(),
                        chosen.getFrom(),
                        chosen.getTo()
                );
            }
        }

        if (config.isDrawNails()) {
            outputWriter.drawNails(graphics, nails);
        }

        graphics.dispose();
        return result;
    }

    private BufferedImage createPreviewCanvas(int size) {
        BufferedImage preview = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = preview.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, size, size);
        graphics.dispose();
        return preview;
    }

    private void drawThread(Graphics2D graphics, Nail from, Nail to) {
        graphics.setColor(new Color(0, 0, 0, 20));
        graphics.drawLine(from.getX(), from.getY(), to.getX(), to.getY());
    }

    private StringArtCandidate findBestFromCurrentNail(
            int currentNail,
            List<Nail> nails,
            double[][] residual,
            Map<Long, Integer> lineUsage
    ) {
        StringArtCandidate best = null;
        int nailCount = nails.size();

        for (int index = 0; index < nailCount; index++) {
            if (index == currentNail) {
                continue;
            }
            if (geometryService.circularDistance(currentNail, index, nailCount) < config.getMinNailDistance()) {
                continue;
            }
            if (getLineUsage(lineUsage, currentNail, index) >= config.getMaxLineRepeat()) {
                continue;
            }

            LineData line = geometryService.rasterizeLine(currentNail, index, nails);
            double score = scoreLine(residual, line);

            if (best == null || score > best.getScore()) {
                best = new StringArtCandidate(line, score);
            }
        }

        return discardLowScore(best);
    }

    private StringArtCandidate findBestGlobalPair(
            List<Nail> nails,
            double[][] residual,
            Map<Long, Integer> lineUsage
    ) {
        StringArtCandidate best = null;
        int nailCount = nails.size();

        for (int from = 0; from < nailCount; from++) {
            for (int to = from + 1; to < nailCount; to++) {
                if (geometryService.circularDistance(from, to, nailCount) < config.getMinNailDistance()) {
                    continue;
                }
                if (getLineUsage(lineUsage, from, to) >= config.getMaxLineRepeat()) {
                    continue;
                }

                LineData line = geometryService.rasterizeLine(from, to, nails);
                double score = scoreLine(residual, line);

                if (best == null || score > best.getScore()) {
                    best = new StringArtCandidate(line, score);
                }
            }
        }

        return discardLowScore(best);
    }

    private StringArtCandidate discardLowScore(StringArtCandidate candidate) {
        if (candidate != null && candidate.getScore() < config.getMinUsefulScore()) {
            return null;
        }
        return candidate;
    }

    private double scoreLine(double[][] residual, LineData line) {
        double sum = 0.0;
        int[] xs = line.getXs();
        int[] ys = line.getYs();

        for (int index = 0; index < xs.length; index++) {
            sum += residual[ys[index]][xs[index]];
        }

        return sum / xs.length;
    }

    private void darkenResidual(double[][] residual, LineData line, double amount) {
        int[] xs = line.getXs();
        int[] ys = line.getYs();

        for (int index = 0; index < xs.length; index++) {
            residual[ys[index]][xs[index]] = Math.max(0.0, residual[ys[index]][xs[index]] - amount);
        }
    }

    private long lineKey(int first, int second) {
        int min = Math.min(first, second);
        int max = Math.max(first, second);
        return (((long) min) << 32) | (max & 0xffffffffL);
    }

    private int getLineUsage(Map<Long, Integer> usage, int first, int second) {
        return usage.getOrDefault(lineKey(first, second), 0);
    }

    private void incrementLineUsage(Map<Long, Integer> usage, int first, int second) {
        long key = lineKey(first, second);
        usage.put(key, usage.getOrDefault(key, 0) + 1);
    }
}
