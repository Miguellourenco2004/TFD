package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashUtils {

    private static final String HASH_ALGORITHM = "SHA-1";

    /**
     * Computes the hash of a block for the chosen algorithm
     * 
     * @param parent the parent block
     * @return the byte[] of the hash based on specified algorithm
     *         returns null if there was an error
     */
    public static byte[] computeHash(ByteSerializable obj) {

        try {
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            return md.digest(obj.toBytes());
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            System.out.println("\n!!! ALGORITHM " + HASH_ALGORITHM + " NOT FOUND !!!");
        }

        return null;
    }

    public static String sha1(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(input.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                // %02x = Hexadecimal
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}