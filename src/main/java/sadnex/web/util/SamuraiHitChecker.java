package sadnex.web.util;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.ImageTranscoder;
import sadnex.web.dto.PointDto;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

@ApplicationScoped
public class SamuraiHitChecker implements HitChecker {
    private BufferedImage areaImage;

    private static final int IMAGE_WIDTH = 1024;
    private static final int IMAGE_HEIGHT = 1024;
    private static final int CENTER_X = 512;
    private static final int CENTER_Y = 512;
    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

    @PostConstruct
    public void init() {
        try (InputStream svgStream = getClass().getClassLoader().getResourceAsStream("samurai.svg")) {
            if (svgStream == null) {
                throw new RuntimeException("SVG file not found in resources!");
            }
            // Конвертируем SVG в BufferedImage
            BufferedImageTranscoder transcoder = new BufferedImageTranscoder();
            transcoder.addTranscodingHint(ImageTranscoder.KEY_WIDTH, (float) IMAGE_WIDTH);
            transcoder.addTranscodingHint(ImageTranscoder.KEY_HEIGHT, (float) IMAGE_HEIGHT);

            TranscoderInput input = new TranscoderInput(svgStream);
            transcoder.transcode(input, null);

            this.areaImage = transcoder.getBufferedImage();
            System.out.println("SVG loaded and rendered successfully.");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load SVG area", e);
        }
    }

    @Override
    public boolean checkHit(PointDto pointDto) {
        if (pointDto.getR().compareTo(BigInteger.ZERO) <= 0
                || pointDto.getR().compareTo(BigInteger.ONE.multiply(BigInteger.valueOf(5))) > 0) return false;

        BigDecimal decimalR = new BigDecimal(pointDto.getR());

        BigDecimal pixelsPerUnit = BigDecimal.valueOf(IMAGE_WIDTH)
                .divide(new BigDecimal("2.5"), MATH_CONTEXT)
                .divide(decimalR, MATH_CONTEXT);

        BigDecimal xNorm = pointDto.getX().divide(decimalR, MATH_CONTEXT);
        BigDecimal yNorm = pointDto.getY().divide(decimalR, MATH_CONTEXT);

        int pixelX = ((xNorm.multiply(pixelsPerUnit).add(new BigDecimal(CENTER_X)))).toBigInteger().intValue();
        int pixelY = (new BigDecimal(CENTER_Y).subtract(yNorm.multiply(pixelsPerUnit))).toBigInteger().intValue();

        if (pixelX < 0 || pixelX >= IMAGE_WIDTH || pixelY < 0 || pixelY >= IMAGE_HEIGHT) {
            return false;
        }

        int color = areaImage.getRGB(pixelX, pixelY);

        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;

        return red > 192 && green > 192 && blue > 192;
    }

    private static class BufferedImageTranscoder extends ImageTranscoder {
        private BufferedImage img = null;

        @Override
        public BufferedImage createImage(int w, int h) {
            return new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        }

        @Override
        public void writeImage(BufferedImage img, TranscoderOutput output) {
            this.img = img;
        }

        public BufferedImage getBufferedImage() {
            return img;
        }
    }
}
