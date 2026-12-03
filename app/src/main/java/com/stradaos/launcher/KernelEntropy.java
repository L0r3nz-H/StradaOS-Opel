package com.stradaos.launcher;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;

/** Avoid the pre-4.4 OpenSSL PRNG defect for both license IDs and Link challenges. */
final class KernelEntropy {
    private KernelEntropy() { }

    static void fill(byte[] bytes) {
        try {
            DataInputStream input = new DataInputStream(new FileInputStream("/dev/urandom"));
            try { input.readFully(bytes); } finally { input.close(); }
        } catch (IOException e) {
            // No weak/time-based fallback; callers must not continue with a predictable ID/nonce.
            throw new IllegalStateException("Cannot read kernel entropy", e);
        }
    }

    static long nextLong() {
        byte[] bytes = new byte[8];
        fill(bytes);
        long value = 0;
        for (byte b : bytes) value = (value << 8) | (b & 255L);
        return value;
    }
}
