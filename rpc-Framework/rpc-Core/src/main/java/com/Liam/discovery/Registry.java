package com.Liam.discovery;

import com.Liam.ServiceConfig;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author: Liam
 * @date: 2026-02-04 12:31
 * @desc:
 */

public interface Registry {
    //注册服务 发现服务 下线服务
    void register(ServiceConfig<?> serviceConfig);

    //从注册中心拉取一个可用的服务列表 返回服务ip 端口号
    List<InetSocketAddress> lookup(String name);

}
