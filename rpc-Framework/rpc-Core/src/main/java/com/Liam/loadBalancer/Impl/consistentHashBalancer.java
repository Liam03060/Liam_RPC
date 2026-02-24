package com.Liam.loadBalancer.Impl;

import com.Liam.loadBalancer.Selector;
import com.Liam.loadBalancer.abstractLoadBalancer;
import com.Liam.rpcBootstrap;
import com.Liam.transport.message.RpcRequest;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;


/**
 * @author: Liam
 * @date: 2026-02-22 13:59
 * @desc: 轮询负载均衡策略
 */
//负载均衡器
@Slf4j
public class consistentHashBalancer extends abstractLoadBalancer {

    @Override
    protected Selector getSelector(List<InetSocketAddress> serviceList) {
        return new consistentHashSelector(serviceList, 128);
    }

    //一致性hash具体实现
    private static class consistentHashSelector implements Selector{
        private SortedMap<Integer, InetSocketAddress> cycle = new TreeMap();
        //虚拟节点个数
        private int virtualNodes;

        public consistentHashSelector(List<InetSocketAddress> serviceList, int virtualNodes) {
            //将节点转化为虚拟节点 进行挂载
            this.virtualNodes = virtualNodes;
            for (InetSocketAddress inetSocketAddress : serviceList) {
                //把每一个节点加入到hash环中
                addNodeToCycle(inetSocketAddress);
            }
        }

        private void addNodeToCycle(InetSocketAddress inetSocketAddress) {
            //为每一个节点生成匹配的虚拟节点
            for (int i = 0; i < virtualNodes; i++) {
                int hash = hash(inetSocketAddress + "_" + i);
                //将每个节点挂载到hash环上
                cycle.put(hash, inetSocketAddress);
                if (log.isDebugEnabled()){
                    log.debug("hash[{}]的节点已经挂载到了hash环上", hash);
                }
            }
        }

        private void removeNodeToCycle(InetSocketAddress inetSocketAddress) {
            //为每一个节点生成匹配的虚拟节点
            for (int i = 0; i < virtualNodes; i++) {
                int hash = hash(inetSocketAddress + "_" + i);
                //将每个节点挂载到hash环上
                cycle.remove(hash);
            }
        }

        @Override
        public InetSocketAddress getNext() {
            //hash环建立好了 接下来对请求的要素做处理
            //通过threadLocal获取rpcRequest
            RpcRequest rpcRequest = rpcBootstrap.REQUEST_THREAD_LOCAL.get();
            //根据请求特征选择服务器 id
            String requestId = Long.toString(rpcRequest.getRequestId());
            //对请求ID做hash 不用字符串默认hash 因为hash值是连续的 不够分散
            int hash = hash(requestId);
            //判断该hash值是否可以直接落在服务器上
            if (!cycle.containsKey(hash)){
                //寻找离我最近的节点
                SortedMap<Integer, InetSocketAddress> tailMap = cycle.tailMap(hash);
                hash = tailMap.isEmpty() ? cycle.firstKey() : tailMap.firstKey();

            }
            return cycle.get(hash);
        }

        //hash算法
        private int hash(String s) {
            final int p = 16777619;
            int hash = (int) 2166136261L;

            for (int i = 0; i < s.length(); i++) {
                hash = (hash ^ s.charAt(i)) * p;
            }

            // 额外扰动（避免碰撞）
            hash += hash << 13;
            hash ^= hash >> 7;
            hash += hash << 3;
            hash ^= hash >> 17;
            hash += hash << 5;

            // 保证非负
            if (hash < 0) {
                hash = Math.abs(hash);
            }
            return hash;
        }

        @Override
        public void reBalance() {

        }

    }
}
