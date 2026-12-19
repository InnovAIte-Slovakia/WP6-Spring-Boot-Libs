// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.dms.fs;

import lombok.experimental.UtilityClass;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

/**
 * Utility for computing the SHA-256 fingerprint of a stored document.
 *
 * <p>The digest is recorded in the document metadata so that content integrity can be verified without
 * loading the whole file into memory.</p>
 */
@UtilityClass
public class HashUtils {

    /**
     * Computes the SHA-256 digest of a file and returns it as a lowercase hexadecimal string.
     *
     * <p>The file is streamed in 1 KiB chunks, so arbitrarily large documents can be hashed with a
     * constant memory footprint.</p>
     *
     * @param f file to hash
     * @return the hexadecimal SHA-256 digest of the file content
     * @throws RuntimeException when the file cannot be read or SHA-256 is unavailable
     */
    public static String compute(File f) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buff = new byte[1024];
            int r;
            try (FileInputStream in = new FileInputStream(f)) {
                while ((r = in.read(buff)) != -1) {
                    digest.update(buff, 0, r);
                }
            }
            return bytesToHex(digest.digest());
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * Converts a raw digest into a lowercase hexadecimal string, zero-padding each byte to two digits.
     *
     * @param hash raw digest bytes
     * @return the hexadecimal representation of {@code hash}
     */
    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
