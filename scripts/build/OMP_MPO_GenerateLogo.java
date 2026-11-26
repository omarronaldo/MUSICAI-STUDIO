import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class OMP_MPO_GenerateLogo {

    static final int[] OMP_MPO_SIZES = {16, 24, 32, 48, 64, 128, 256, 512};

    public static void main(String[] OMP_MPO_args) throws IOException {
        Path OMP_MPO_pngDir = Path.of(OMP_MPO_args.length > 0 ? OMP_MPO_args[0] : "src/main/resources/icons");
        Path OMP_MPO_ico = Path.of(OMP_MPO_args.length > 1 ? OMP_MPO_args[1] : "packaging/musicai.ico");
        Files.createDirectories(OMP_MPO_pngDir);
        Files.createDirectories(OMP_MPO_ico.toAbsolutePath().getParent());

        List<byte[]> OMP_MPO_icoEntries = new ArrayList<>();
        List<Integer> OMP_MPO_icoSizes = new ArrayList<>();
        for (int OMP_MPO_size : OMP_MPO_SIZES) {
            BufferedImage OMP_MPO_img = OMP_MPO_render(OMP_MPO_size);
            ByteArrayOutputStream OMP_MPO_out = new ByteArrayOutputStream();
            ImageIO.write(OMP_MPO_img, "png", OMP_MPO_out);
            Files.write(OMP_MPO_pngDir.resolve("musicai-" + OMP_MPO_size + ".png"), OMP_MPO_out.toByteArray());
            if (OMP_MPO_size <= 256) {
                OMP_MPO_icoEntries.add(OMP_MPO_out.toByteArray());
                OMP_MPO_icoSizes.add(OMP_MPO_size);
            }
        }
        OMP_MPO_writeIco(OMP_MPO_ico, OMP_MPO_icoEntries, OMP_MPO_icoSizes);
        System.out.println("Logo generado: " + OMP_MPO_pngDir.toAbsolutePath() + " y " + OMP_MPO_ico.toAbsolutePath());
    }

    static BufferedImage OMP_MPO_render(int OMP_MPO_size) {
        BufferedImage OMP_MPO_img = new BufferedImage(OMP_MPO_size, OMP_MPO_size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D OMP_MPO_g = OMP_MPO_img.createGraphics();
        OMP_MPO_g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        OMP_MPO_g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        OMP_MPO_g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        OMP_MPO_g.scale(OMP_MPO_size, OMP_MPO_size);

        OMP_MPO_g.setColor(Color.BLACK);
        OMP_MPO_g.fill(new RoundRectangle2D.Double(0, 0, 1, 1, 0.26, 0.26));
        if (OMP_MPO_size >= 48) {
            OMP_MPO_g.setColor(Color.WHITE);
            OMP_MPO_g.setStroke(new BasicStroke(0.018f));
            OMP_MPO_g.draw(new RoundRectangle2D.Double(0.06, 0.06, 0.88, 0.88, 0.18, 0.18));
        }

        OMP_MPO_g.setColor(Color.WHITE);
        double[][] OMP_MPO_heads = {{0.27, 0.71}, {0.56, 0.63}};
        double OMP_MPO_headW = 0.21, OMP_MPO_headH = 0.15, OMP_MPO_stemW = 0.05;
        double[] OMP_MPO_stemTop = {0.27, 0.19};
        double[] OMP_MPO_stemX = new double[2];
        for (int OMP_MPO_i = 0; OMP_MPO_i < 2; OMP_MPO_i++) {
            double OMP_MPO_cx = OMP_MPO_heads[OMP_MPO_i][0], OMP_MPO_cy = OMP_MPO_heads[OMP_MPO_i][1];
            Shape OMP_MPO_head = new Ellipse2D.Double(OMP_MPO_cx - OMP_MPO_headW / 2, OMP_MPO_cy - OMP_MPO_headH / 2, OMP_MPO_headW, OMP_MPO_headH);
            OMP_MPO_g.fill(AffineTransform.getRotateInstance(Math.toRadians(-22), OMP_MPO_cx, OMP_MPO_cy).createTransformedShape(OMP_MPO_head));
            OMP_MPO_stemX[OMP_MPO_i] = OMP_MPO_cx + OMP_MPO_headW / 2 - OMP_MPO_stemW * 0.55;
            OMP_MPO_g.fill(new Rectangle2D.Double(OMP_MPO_stemX[OMP_MPO_i], OMP_MPO_stemTop[OMP_MPO_i], OMP_MPO_stemW, OMP_MPO_cy - OMP_MPO_stemTop[OMP_MPO_i]));
        }
        double OMP_MPO_beamH = 0.095;
        Path2D OMP_MPO_beam = new Path2D.Double();
        OMP_MPO_beam.moveTo(OMP_MPO_stemX[0], OMP_MPO_stemTop[0]);
        OMP_MPO_beam.lineTo(OMP_MPO_stemX[1] + OMP_MPO_stemW, OMP_MPO_stemTop[1]);
        OMP_MPO_beam.lineTo(OMP_MPO_stemX[1] + OMP_MPO_stemW, OMP_MPO_stemTop[1] + OMP_MPO_beamH);
        OMP_MPO_beam.lineTo(OMP_MPO_stemX[0], OMP_MPO_stemTop[0] + OMP_MPO_beamH);
        OMP_MPO_beam.closePath();
        OMP_MPO_g.fill(OMP_MPO_beam);

        if (OMP_MPO_size >= 24) {
            double[] OMP_MPO_bars = {0.22, 0.40, 0.16};
            double OMP_MPO_bx = 0.725, OMP_MPO_bw = 0.042, OMP_MPO_gap = 0.03, OMP_MPO_baseY = 0.56;
            for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_bars.length; OMP_MPO_i++) {
                double OMP_MPO_h = OMP_MPO_bars[OMP_MPO_i];
                double OMP_MPO_x = OMP_MPO_bx + OMP_MPO_i * (OMP_MPO_bw + OMP_MPO_gap);
                OMP_MPO_g.fill(new RoundRectangle2D.Double(OMP_MPO_x, OMP_MPO_baseY - OMP_MPO_h / 2, OMP_MPO_bw, OMP_MPO_h, OMP_MPO_bw, OMP_MPO_bw));
            }
        }
        OMP_MPO_g.dispose();
        return OMP_MPO_img;
    }

    static void OMP_MPO_writeIco(Path OMP_MPO_file, List<byte[]> OMP_MPO_pngs, List<Integer> OMP_MPO_sizes) throws IOException {
        int OMP_MPO_count = OMP_MPO_pngs.size();
        int OMP_MPO_headerSize = 6 + 16 * OMP_MPO_count;
        int OMP_MPO_total = OMP_MPO_headerSize + OMP_MPO_pngs.stream().mapToInt(OMP_MPO_b -> OMP_MPO_b.length).sum();
        ByteBuffer OMP_MPO_bb = ByteBuffer.allocate(OMP_MPO_total).order(ByteOrder.LITTLE_ENDIAN);
        OMP_MPO_bb.putShort((short) 0).putShort((short) 1).putShort((short) OMP_MPO_count);
        int OMP_MPO_offset = OMP_MPO_headerSize;
        for (int OMP_MPO_i = 0; OMP_MPO_i < OMP_MPO_count; OMP_MPO_i++) {
            int OMP_MPO_s = OMP_MPO_sizes.get(OMP_MPO_i);
            OMP_MPO_bb.put((byte) (OMP_MPO_s >= 256 ? 0 : OMP_MPO_s)).put((byte) (OMP_MPO_s >= 256 ? 0 : OMP_MPO_s));
            OMP_MPO_bb.put((byte) 0).put((byte) 0);
            OMP_MPO_bb.putShort((short) 1).putShort((short) 32);
            OMP_MPO_bb.putInt(OMP_MPO_pngs.get(OMP_MPO_i).length).putInt(OMP_MPO_offset);
            OMP_MPO_offset += OMP_MPO_pngs.get(OMP_MPO_i).length;
        }
        for (byte[] OMP_MPO_png : OMP_MPO_pngs) {
            OMP_MPO_bb.put(OMP_MPO_png);
        }
        Files.write(OMP_MPO_file, OMP_MPO_bb.array());
    }
}
