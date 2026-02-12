package com.Liam.compress;

import com.Liam.compress.impl.gzipCompressor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentHashMap;
/**
 * @author: Liam
 * @date: 2026-02-12 16:08
 * @desc:
 */
@Slf4j
public class compressorFactory {

    private final static ConcurrentHashMap<String, CompressWrapper> COMPRESSOR_TYPE_CACHE = new ConcurrentHashMap<>(8);

    private final static ConcurrentHashMap<Byte, CompressWrapper> COMPRESSOR_CACHE_CODE = new ConcurrentHashMap<>(8);

            static{

                CompressWrapper gzip = new CompressWrapper((byte) 1, "gzip", new gzipCompressor());

                COMPRESSOR_TYPE_CACHE.put("gzip", gzip);

                CompressWrapper gzipcompressWrapper = COMPRESSOR_CACHE_CODE.put((byte) 1, gzip);

            }

    //使用工厂方法获取compressorWrapper
    public static CompressWrapper getCompressorByType(String compressorType) {
        CompressWrapper compressWrapper = COMPRESSOR_TYPE_CACHE.get(compressorType);
        if (compressWrapper == null){
            log.error("未发现可用的Compressor，使用默认gzip进行压缩");
            return COMPRESSOR_TYPE_CACHE.get("gzip");
        }
        return compressWrapper;
    }

    //根据code获取compressWrapper
    public static CompressWrapper getCompressorByCode(Byte compressorCode) {

        CompressWrapper compressWrapper = COMPRESSOR_CACHE_CODE.get(compressorCode);

        if (compressWrapper == null){
            log.error("未发现可用的Compressor，使用默认gzip进行压缩");
            return COMPRESSOR_CACHE_CODE.get("gzip");
        }

        return compressWrapper;
    }


}
