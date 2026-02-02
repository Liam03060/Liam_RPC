package com.Liam;
import org.apache.zookeeper.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;

public class Application {
    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        //创建基础目录
        //创建zookeeper实例
        ZooKeeper zooKeeper;
        CountDownLatch connectedLatch = new CountDownLatch(1);

        String connectString = Constant.DEF_ZK_CONNECTION;
        int timeout = Constant.DEF_TIME;

        //建立链接
        try {
            zooKeeper = new ZooKeeper(connectString, timeout, event -> {
                if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                    connectedLatch.countDown();
                }
            });
            connectedLatch.await();
            //定义节点和数据
            String basePath = "/rpc-metaData";
            String providerPath = basePath + "/providers";
            String consumerPath = basePath + "/consumers";

            if (zooKeeper.exists(basePath,null) == null){
                String resultBase = zooKeeper.create(
                        basePath,
                        null,
                        ZooDefs.Ids.OPEN_ACL_UNSAFE,
                        CreateMode.PERSISTENT
                );
                log.info("basePath create successfully"+resultBase);
            }
            if (zooKeeper.exists(providerPath,null) == null){
                String resultProvider = zooKeeper.create(
                        providerPath,
                        null,
                        ZooDefs.Ids.OPEN_ACL_UNSAFE,
                        CreateMode.PERSISTENT
                );
                log.info("providerPath create successfully"+resultProvider);
            }
            if (zooKeeper.exists(consumerPath,null) == null){
                String resultConsumer = zooKeeper.create(
                        consumerPath,
                        null,
                        ZooDefs.Ids.OPEN_ACL_UNSAFE,
                        CreateMode.PERSISTENT
                );
                log.info("consumerPath create successfully"+resultConsumer);
            }

        } catch (IOException | InterruptedException | KeeperException e) {
            log.error("Create node failure base following reasons "+ e);
        } finally {

        }
    }
}
