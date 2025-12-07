import java.awt.*;
import java.awt.image.BufferedImage;
import com.github.sarxos.webcam.Webcam;

public class PaperRandomLSB_Webcam {

    public static void main(String[] args) throws Exception {
     
        Webcam webcam = Webcam.getWebcams().get(1);
        if (webcam == null) {
            System.out.println("No webcam detected!");
            return;
        }

        webcam.open();
        
        // ---------- Capture first frame ----------
        BufferedImage prevFrame = webcam.getImage();  
        prevFrame = toGrayScale(prevFrame);

        System.out.println("Captured Frame 1. Waiting 2000 ms...");
        

        // ---------- Wait 2 seconds ----------
        Thread.sleep(5000);
        

        // ---------- Capture second frame ----------
        BufferedImage currFrame = webcam.getImage();
        currFrame = toGrayScale(currFrame);

        System.out.println("Captured Frame 2.");

        // ---------- Generate Random Number ----------
        long randomNum = generateRandomFromLSB(prevFrame, currFrame);

        System.out.println("Random number: " + randomNum);
        System.out.println("Binary: " + Long.toBinaryString(randomNum));

        // Close webcam
        webcam.close();
    }

    // ---------------- Convert to Grayscale ----------------
    public static BufferedImage toGrayScale(BufferedImage img) {
        BufferedImage grayImage = new BufferedImage(
            img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics g = grayImage.getGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return grayImage;
    }

    // ---------------- Generate Random Number from LSB Differences ----------------
    public static long generateRandomFromLSB(BufferedImage prev, BufferedImage curr) {
        long randomNum = 0L;
        int width = prev.getWidth();
        int height = prev.getHeight();

        int bitCount = 0; // track bits added to randomNum

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int prevPixel = prev.getRGB(x, y) & 0xFF;
                int currPixel = curr.getRGB(x, y) & 0xFF;

                // XOR difference → take LSB
                int diffLSB = (prevPixel ^ currPixel) & 1;

                // Add bit to number
                randomNum = (randomNum << 1) | diffLSB;
                bitCount++;

                // Stop at 64 bits
                if (bitCount >= 64) {
                    return randomNum;
                }
            }
        }

        return randomNum;
    }
}
