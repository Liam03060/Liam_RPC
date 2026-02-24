package com.Liam.loadBalancer;

import java.net.InetSocketAddress;
import java.util.List;

/**
 * @author: Liam
 * @date: 2026-02-24 16:10
 * @desc: 根据服务列表执行算法 获取并返回一个服务节点
 */
public interface Selector {

    InetSocketAddress getNext();

    //todo 服务动态上线下线 需要重新负载均衡
    void reBalance();

}
