package com.Liam.loadBalancer.Impl;

import com.Liam.exceptions.LoadBalancerException;
import com.Liam.loadBalancer.Selector;
import com.Liam.loadBalancer.abstractLoadBalancer;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author: Liam
 * @date: 2026-02-22 13:59
 * @desc: 轮询负载均衡策略
 */
//负载均衡器
@Slf4j
public class roundRobin extends abstractLoadBalancer {

    @Override
    protected Selector getSelector(List<InetSocketAddress> serviceList) {
        return new roundRobinSelector(serviceList);
    }

    private static class roundRobinSelector implements Selector{
        private List<InetSocketAddress> serviceList;
        //避免线程问题
        private AtomicInteger pointer;

        public roundRobinSelector(List<InetSocketAddress> serviceList) {
            this.serviceList = serviceList;
            this.pointer = new AtomicInteger(0);
        }

        @Override
        public InetSocketAddress getNext() {
            if (serviceList == null || serviceList.isEmpty()){
                log.error("负载均衡选取节点时发现服务列表为空");
                throw new LoadBalancerException();
            }

            InetSocketAddress address = serviceList.get(pointer.get());

            if (pointer.get() == serviceList.size() - 1){
                //如果到了最后一位 则重置 来实现轮询
                pointer.set(0);
            }else {
                //每次结束后 pointer后移一位
                pointer.incrementAndGet();
            }

            return address;
        }

        @Override
        public void reBalance() {

        }
    }
}
