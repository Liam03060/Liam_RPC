package com.Liam.loadBalancer;

import com.Liam.rpcBootstrap;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: Liam
 * @date: 2026-02-24 19:09
 * @desc:
 */
public abstract class abstractLoadBalancer implements LoadBalancer{

    //一个服务会匹配一个selector
    private Map<String, Selector> cache = new ConcurrentHashMap<>(8);

    @Override
    public InetSocketAddress selectServerAddress(String serviceName) {
        //先从cache中获取一个选择器
        Selector selector = cache.get(serviceName);

        if (selector == null) {
            //负载均衡器内部应该维护一个服务列表 作为缓存
            List<InetSocketAddress> serviceList = rpcBootstrap.getInstance().getRegistry().lookup(serviceName);
            //提供算法 负责选取合适节点
            selector = getSelector(serviceList);

            //如果没有selector 需要为service创建selector
            //将selector放入cache中
            cache.put(serviceName, selector);
        }
        //获取可用节点
        return selector.getNext();

    }

    //由子类进行拓展
    //服务负载均衡选择器
    protected abstract Selector getSelector(List<InetSocketAddress> serviceList);

}
