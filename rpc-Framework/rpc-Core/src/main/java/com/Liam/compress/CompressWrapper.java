package com.Liam.compress;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Liam
 * @date: 2026-02-12 16:07
 * @desc:
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompressWrapper {

    private byte code;

    private String type;

    private Compressor compressor;

}
