package com.Liam.discovery.impl;

import com.Liam.Constant;
import com.Liam.ServiceConfig;
import com.Liam.discovery.abstractRegistry;
import com.Liam.exceptions.DiscoveryException;
import com.Liam.utils.NetUtils;
import com.Liam.utils.ZookeeperNode;
import com.Liam.utils.zookeeperUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.ZooKeeper;

import java.net.InetSocketAddress;
import java.util.List;

import static com.Liam.rpcBootstrap.PORT;

/**
 * @author: Liam
 * @date: 2026-02-04 12:36
 * @desc:
 */

@Slf4j
public class ZookeeperRegistry extends abstractRegistry {
    //寻找合适的服务列表
    @Override
    public List<InetSocketAddress> lookup(String serviceName) {
        //找到服务对应的节点
        String serviceNode = Constant.BASE_PROVIDE_PATH + "/"+ serviceName;

        //从zookeeper中获取子节点
        List<String> children = zookeeperUtil.getChildren(zooKeeper, serviceNode, null);
        List<InetSocketAddress> inetSocketAddresses = children.stream().map(ipString -> {
            String[] ipAndPort = ipString.split(":");
            String ip = ipAndPort[0];
            int port = Integer.parseInt(ipAndPort[1]);
            return new InetSocketAddress(ip, port);
        }).toList();

        if (inetSocketAddresses.isEmpty()){
            throw new DiscoveryException("There is no proper service in registry.");
        }
        return inetSocketAddresses;
    }

    private ZooKeeper zooKeeper = zookeeperUtil.createZookeeper();

    public ZookeeperRegistry(){
        this.zooKeeper = zookeeperUtil.createZookeeper();
    }

    public ZookeeperRegistry(String connectString, int timeOut){
        this.zooKeeper = zookeeperUtil.createZookeeper();
    }


    @Override
    public void register(ServiceConfig<?> service) {
        //服务名称节点
        //"/rpc-metaData/providers/com.Liam.helloRpc"
        String parentNode = Constant.BASE_PROVIDE_PATH +"/"+ service.getInterface().getName();

        //如果父节点为空则创建持久节点
        if (!zookeeperUtil.exists(parentNode, null, zooKeeper)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(parentNode, null);
            zookeeperUtil.createZookeeperNode(zooKeeper, null, zookeeperNode, CreateMode.PERSISTENT);
        }
        //创建本机临时节点 port
        //获取ip的方法 局域网ip 不是127.0.0.1
        //todo 端口无法修改
        //判断子节点是否为空 如果为空则创建一个临时节点
        String node = parentNode + "/" + NetUtils.getIp()+":"+ PORT;
        if (!zookeeperUtil.exists(node, null, zooKeeper)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(node, null);
            zookeeperUtil.createZookeeperNode(zooKeeper, null,zookeeperNode, CreateMode.EPHEMERAL);
        }
        if (log.isDebugEnabled()){
            log.debug("service{}, has already be registered", service.getInterface().getName());
        }
    }
}
