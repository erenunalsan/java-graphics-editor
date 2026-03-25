import java.awt.Color; // Bunu ekledik, hata düzeldi
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Scanner;

/**
 * Task 2: P3/P6 formatında PPM dosyası okuyucu.
 */
class PPMReader {
    public static BufferedImage readPPM(File file) throws Exception {
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file))) {
            String magic = readToken(bis);
            if (!magic.equals("P3") && !magic.equals("P6")) {
                throw new Exception("Geçersiz veya Desteklenmeyen PPM Formatı: " + magic);
            }

            int w = Integer.parseInt(readToken(bis));
            int h = Integer.parseInt(readToken(bis));
            int max = Integer.parseInt(readToken(bis));
            
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

            if (magic.equals("P3")) {
                // Try-with-resources kullanarak Scanner'ı güvenli şekilde kapatıyoruz
                try (Scanner sc = new Scanner(bis)) {
                    for (int y = 0; y < h; y++) {
                        for (int x = 0; x < w; x++) {
                            if (sc.hasNextInt()) {
                                int r = scale(sc.nextInt(), max);
                                int g = scale(sc.nextInt(), max);
                                int b = scale(sc.nextInt(), max);
                                img.setRGB(x, y, new Color(r, g, b).getRGB());
                            }
                        }
                    }
                }
            } else {
                // P6 (Binary) Okuma
                int bpc = max < 256 ? 1 : 2;
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int r = scale(readVal(bis, bpc), max);
                        int g = scale(readVal(bis, bpc), max);
                        int b = scale(readVal(bis, bpc), max);
                        img.setRGB(x, y, new Color(r, g, b).getRGB());
                    }
                }
            }
            return img;
        }
    }

    private static String readToken(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = is.read()) != -1) {
            if (b == '#') { // Yorum satırını atla
                while ((b = is.read()) != -1 && b != '\n');
            } else if (!Character.isWhitespace(b)) {
                sb.append((char)b);
                while ((b = is.read()) != -1 && !Character.isWhitespace(b)) {
                    sb.append((char)b);
                }
                return sb.toString();
            }
        }
        return "";
    }

    private static int readVal(InputStream is, int b) throws IOException {
        if (b == 1) return is.read();
        return (is.read() << 8) | is.read(); // 16-bit support
    }

    private static int scale(int v, int m) {
        if (m == 255) return v;
        return (int)(v * 255.0 / m);
    }
}