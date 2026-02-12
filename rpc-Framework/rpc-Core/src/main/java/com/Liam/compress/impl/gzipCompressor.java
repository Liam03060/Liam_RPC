package com.Liam.compress.impl;

import com.Liam.compress.Compressor;
import com.Liam.exceptions.CompressException;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * @author: Liam
 * @date: 2026-02-12 16:26
 * @desc: 使用gzip算法 来实现压缩 解压缩
 */
@Slf4j
public class gzipCompressor implements Compressor {
    @Override
    public byte[] compress(byte[] bytes) {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gzip = new GZIPOutputStream(bos)) {
            gzip.write(bytes);
            gzip.finish();
            byte[] compressed = bos.toByteArray();
            if (log.isDebugEnabled()) {
                log.debug("对字节数组进行了压缩，长度由【{}】压缩到【{}】", bytes.length, compressed.length);
            }
            return compressed;
        } catch (IOException e) {
            log.debug("对字节压缩时发生异常", e);
            throw new CompressException("对字节压缩时发生异常");
        }
    }

    @Override
    public byte[] deCompress(byte[] bytes) {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
             GZIPInputStream gzip = new GZIPInputStream(bis);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzip.read(buffer)) != -1) {
                bos.write(buffer, 0, len);
            }

            byte[] decompressed = bos.toByteArray();
            if (log.isDebugEnabled()) {
                log.debug("对字节数组进行了解压缩，长度由【{}】压缩到【{}】", bytes.length, decompressed.length);
            }
            return decompressed;
        } catch (IOException e) {
            throw new CompressException("对字节解压缩时发生异常");
        }
    }
}
