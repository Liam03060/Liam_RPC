package com.Liam.compress;

/**
 * @author: Liam
 * @date: 2026-02-12 16:05
 * @desc:
 */

public interface Compressor {

    byte[] compress(byte[] bytes);

    byte[] deCompress(byte[] bytes);

}
