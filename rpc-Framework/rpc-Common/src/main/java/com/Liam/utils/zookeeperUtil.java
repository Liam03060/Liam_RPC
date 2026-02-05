package com.Liam.utils;

import com.Liam.Constant;
import com.Liam.exceptions.ZookeeperException;
import org.apache.zookeeper.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @author: Liam
 * @date: 2026-02-03 20:04
 * @desc:
 */
public class zookeeperUtil {

    private static final Logger log = LoggerFactory.getLogger(zookeeperUtil.class);

    /**
     * 推荐使用：默认配置
     */
    public static ZooKeeper createZookeeper() {
        return createZookeeper(
                Constant.DEF_ZK_CONNECTION,
                Constant.DEF_TIME
        );
    }

    /**
     * 真正创建 ZooKeeper 的方法
     */
    public static ZooKeeper createZookeeper(String connectString, int timeout) {
        CountDownLatch connectedLatch = new CountDownLatch(1);

        try {
            ZooKeeper zooKeeper = new ZooKeeper(connectString, timeout, event -> {
                if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                    log.info("ZooKeeper connected successfully");
                    connectedLatch.countDown();
                }
            });

            connectedLatch.await();
            return zooKeeper;

        } catch (IOException | InterruptedException e) {
            log.error("Failed to create ZooKeeper", e);
            throw new ZookeeperException();
        }
    }

    /**
     * 创建节点
     */
    public static boolean createZookeeperNode(
            ZooKeeper zooKeeper,
            Watcher watcher,
            ZookeeperNode node,
            CreateMode createMode) {

        try {
            if (zooKeeper.exists(node.getNodePath(), watcher) == null) {
                String result = zooKeeper.create(
                        node.getNodePath(),
                        node.getData(),
                        ZooDefs.Ids.OPEN_ACL_UNSAFE,
                        createMode
                );
                log.info("Node [{}] created successfully", result);
                return true;
            } else {
                log.info("Node [{}] already exists", node.getNodePath());
                return false;
            }
        } catch (KeeperException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void close(ZooKeeper zooKeeper){
        try {
            zooKeeper.close();
        } catch (InterruptedException e) {
            log.error("Occur a exception when creating basic catalog", e);
            throw new ZookeeperException();
        }
    }

    //judge a nodePath exist or not
    public static boolean exists(String nodePath, Watcher watcher, ZooKeeper zooKeeper){
        try {
            return zooKeeper.exists(nodePath, watcher) != null;
        } catch (KeeperException | InterruptedException e) {
            log.error("get a exception when create a node【{}】:", nodePath,e);
            throw new ZookeeperException();
        }
    }

    public static List<String> getChildren(ZooKeeper zooKeeper, String serviceNode, Watcher watcher) {
        try {
           return zooKeeper.getChildren(serviceNode, watcher);
        } catch (KeeperException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
