package com.Liam.loadBalancer;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author: Liam
 * @date: 2026-02-22 13:59
 * @desc:
 */
public interface LoadBalancer {

    //根据服务名称找到一个可用的服务

    InetSocketAddress selectServerAddress(String serviceName);

}
