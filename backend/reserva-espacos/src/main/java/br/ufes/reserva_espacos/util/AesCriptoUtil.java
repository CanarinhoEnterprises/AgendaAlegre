package br.ufes.reserva_espacos.util;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AesCriptoUtil {

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private AesCriptoUtil() {
    }

    private static SecretKey gerarChave256(String segredo) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(segredo.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(Arrays.copyOf(hash, 32), "AES");
    }

    public static byte[] criptografar(byte[] dados, String segredo) {
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, gerarChave256(segredo), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cifrado = cipher.doFinal(dados);

            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cifrado.length);
            buffer.put(iv);
            buffer.put(cifrado);
            return buffer.array();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criptografar arquivo com AES-256.", e);
        }
    }

    public static byte[] descriptografar(byte[] dadosCriptografados, String segredo) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(dadosCriptografados);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            buffer.get(iv);
            byte[] cifrado = new byte[buffer.remaining()];
            buffer.get(cifrado);

            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, gerarChave256(segredo), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return cipher.doFinal(cifrado);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao descriptografar arquivo.", e);
        }
    }
}
