package com.Liam.serialize;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: Liam
 * @date: 2026-02-11 18:21
 * @desc:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class serializeWrapper {

    private byte code;

    private String type;

    private Serializer serializer;



}
