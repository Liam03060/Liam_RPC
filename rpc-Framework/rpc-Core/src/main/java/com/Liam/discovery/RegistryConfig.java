package com.Liam.discovery;

import com.Liam.Constant;
import com.Liam.discovery.impl.ZookeeperRegistry;
import com.Liam.exceptions.DiscoveryException;

public class RegistryConfig {

    //定义链接url
    //"zookeeper://127.0.0.1:2181"
    private final String connectString;

    public RegistryConfig(String connectString) {
        this.connectString = connectString;
    }

    //使用简单工厂完成
    public Registry getRegistry() {
        String registryType = getRegistryType(connectString,true).toLowerCase();
        if (registryType.equals("zookeeper")){
            String host = getRegistryType(connectString, false);
            return new ZookeeperRegistry(host, Constant.DEF_TIME);
        }
        throw new DiscoveryException("No find proper registry");
    }

    private String getRegistryType(String connectString, boolean ifType){
        String[] typeHost = connectString.split("://");
        if (typeHost.length != 2) {
            throw new RuntimeException("It's a nonlegal url.");
        }
        if (ifType){
            return typeHost[0];
        }else {
            return typeHost[1];
        }

    }
}