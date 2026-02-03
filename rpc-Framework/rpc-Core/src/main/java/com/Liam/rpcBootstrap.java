package com.Liam;

import com.Liam.utils.ZookeeperNode;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.ZooKeeper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import com.Liam.utils.zookeeperUtil;

public class rpcBootstrap {
    //服务提供方相关api
    //单例，希望每个应用程序只有一个实例
    //this 是当前实例
    private static final rpcBootstrap rpcBootstrap = new rpcBootstrap();
    private static final Logger log = LoggerFactory.getLogger(rpcBootstrap.class);
    private ZooKeeper zooKeeper;

    //basic configs
    private String applicationName = "default";
    private RegistryConfig registryConfig;
    private ProtocolConfig protocolConfig;


    private rpcBootstrap(){

    }

    public static rpcBootstrap getInstance() {
        return rpcBootstrap;
    }

    //用来定义当前应用的名字
    public rpcBootstrap application(String applicationName){
        this.applicationName = applicationName;
        return this;
    }

    //配置注册中心
    public rpcBootstrap registry(RegistryConfig registryConfig) {
        //maintain a zookeeper instance
        ZooKeeper zookeeper = zookeeperUtil.createZookeeper();

        this.registryConfig = registryConfig;
        return this;
    }
    //配置当前暴漏服务使用的协议
    public rpcBootstrap protocol(ProtocolConfig protocolConfig) {
        this.protocolConfig = protocolConfig;
        return this;
    }
    //封装的需要发布的服务
    //将接口 实现注册到服务中心
    public rpcBootstrap publish(ServiceConfig<?> service) {
        //服务名称节点
        String parentNode = Constant.BASE_PROVIDE_PATH +"/"+ service.getInterface().getName();
        //持久节点
        if (zookeeperUtil.exists(parentNode, null, zooKeeper)){
            ZookeeperNode zookeeperNode = new ZookeeperNode(parentNode, null);
            zookeeperUtil.createZookeeperNode(zooKeeper, null,zookeeperNode, CreateMode.PERSISTENT);
        }
        //创建本机临时节点


        if (log.isDebugEnabled()){
            log.debug("service{}, has already be registered", service.getInterface().getName());
        }
        return this;
    }

    //批量发布
    public rpcBootstrap publish(List<ServiceConfig> service) {
        return this;
    }

    //start netty service
    public void start(){

    }

    //服务调用方的相关api
    //拿到相关配置项-注册中心
    //配置reference 调用get方法时 方便生成代理对象
    public rpcBootstrap reference(ReferenceConfig<?> reference) {
        return this;
    }



}
