package com.musicai.studio.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class OMP_MPO_HashUtil {

    private OMP_MPO_HashUtil() {
    }

    public static String OMP_MPO_sha256(Path OMP_MPO_file) throws IOException {
        try {
            MessageDigest OMP_MPO_digest = MessageDigest.getInstance("SHA-256");
            byte[] OMP_MPO_buffer = new byte[65536];
            try (InputStream OMP_MPO_is = Files.newInputStream(OMP_MPO_file)) {
                int OMP_MPO_read;
                while ((OMP_MPO_read = OMP_MPO_is.read(OMP_MPO_buffer)) != -1) {
                    OMP_MPO_digest.update(OMP_MPO_buffer, 0, OMP_MPO_read);
                }
            }
            byte[] OMP_MPO_hash = OMP_MPO_digest.digest();
            StringBuilder OMP_MPO_hex = new StringBuilder(OMP_MPO_hash.length * 2);
            for (byte OMP_MPO_b : OMP_MPO_hash) {
                OMP_MPO_hex.append(String.format("%02x", OMP_MPO_b));
            }
            return OMP_MPO_hex.toString();
        } catch (NoSuchAlgorithmException OMP_MPO_e) {
            throw new IllegalStateException("SHA-256 no disponible en JVM", OMP_MPO_e);
        }
    }
}
