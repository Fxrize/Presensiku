package com.presensi.domain.metode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.ReaderException;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Mengelola token QR dinamis yang berotasi setiap 60 detik beserta gambar PNG Base64 (ZXing).
 */
@Service
public class QrTokenService {

    public static final String DUMMY_QR_CODE = "UMP-2026";
    private static final long WINDOW_SECONDS = 60L;

    private final Clock clock;
    private final String secretSalt;

    public QrTokenService(Clock clock) {
        this(clock, "PresensiKaryawan-Default-Salt");
    }

    @Autowired
    public QrTokenService(Clock clock,
                          @Value("${app.qr-secret:PresensiKaryawan-Default-Salt}") String secretSalt) {
        this.clock = clock;
        this.secretSalt = secretSalt;
    }

    public String getTokenAktif() {
        long window = clock.instant().getEpochSecond() / WINDOW_SECONDS;
        return computeTokenForWindow(window);
    }

    public int getSisaDetik() {
        long sec = clock.instant().getEpochSecond() % WINDOW_SECONDS;
        return (int) (WINDOW_SECONDS - sec);
    }

    public boolean isValid(String inputToken) {
        if (inputToken == null || inputToken.isBlank()) {
            return false;
        }
        String normalized = inputToken.trim().toUpperCase();
        if (DUMMY_QR_CODE.equals(normalized)) {
            return true;
        }
        long currentWindow = clock.instant().getEpochSecond() / WINDOW_SECONDS;
        if (normalized.equals(computeTokenForWindow(currentWindow))) {
            return true;
        }
        // Toleransi 10 detik awal window baru agar scan tidak gagal di batas pergantian menit
        long elapsedInWindow = clock.instant().getEpochSecond() % WINDOW_SECONDS;
        return elapsedInWindow <= 10 && normalized.equals(computeTokenForWindow(currentWindow - 1));
    }

    public String getQrImageBase64() {
        return encodeQrBase64(getTokenAktif());
    }

    public String getDummyQrImageBase64() {
        return encodeQrBase64(DUMMY_QR_CODE);
    }

    /**
     * Membaca teks kode QR dari bytes gambar (JPG/PNG) menggunakan ZXing.
     */
    public Optional<String> decodeQrImage(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            return Optional.empty();
        }
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (image == null) {
                return Optional.empty();
            }
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
            Map<DecodeHintType, Object> hints = Map.of(
                    DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.QR_CODE),
                    DecodeHintType.TRY_HARDER, Boolean.TRUE
            );
            Result result = new MultiFormatReader().decode(bitmap, hints);
            String text = result.getText();
            if (text == null || text.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(text.trim());
        } catch (ReaderException | IOException e) {
            return Optional.empty();
        }
    }

    private String encodeQrBase64(String content) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    200,
                    200,
                    Map.of(EncodeHintType.MARGIN, 1)
            );
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Gagal membuat gambar kode QR", e);
        }
    }

    private String computeTokenForWindow(long window) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((secretSalt + ":" + window).getBytes(StandardCharsets.UTF_8));
            int num = ((digest[0] & 0xFF) << 8) | (digest[1] & 0xFF);
            int fourDigits = 1000 + (num % 9000);
            return "PK-" + fourDigits;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", e);
        }
    }
}
