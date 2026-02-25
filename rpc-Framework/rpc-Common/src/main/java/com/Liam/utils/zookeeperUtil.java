package com.Liam.utils;

import com.Liam.Constant;
import com.Liam.exceptions.ZookeeperException;
import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.*;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * @author: Liam
 * @date: 2026-02-03 20:04
 * @desc:
 */
@Slf4j
public class zookeeperUtil {

    /**
     * 推荐使用：默认配置: 连接地址 和 超时时间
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
        //等待 ZooKeeper 连接成功, 因为 ZooKeeper 构造函数是 异步连接
        CountDownLatch connectedLatch = new CountDownLatch(1);
        try {
            ZooKeeper zooKeeper = new ZooKeeper(connectString, timeout, event -> {
                // 当连接状态变为 SyncConnected时
                if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                    log.info("ZooKeeper connected successfully");
                    // 调用 connectedLatch.countDown() 通知主线程连接完成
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
                //如果节点不存在则创建一个节点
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

    //判断一个节点是否存在
    public static boolean exists(String nodePath, Watcher watcher, ZooKeeper zooKeeper){
        try {
            return zooKeeper.exists(nodePath, watcher) != null;
        } catch (KeeperException | InterruptedException e) {
            log.error("get a exception when create a node【{}】:", nodePath,e);
            throw new ZookeeperException();
        }
    }

    //返回节点下所有子节点名称
    public static List<String> getChildren(ZooKeeper zooKeeper, String serviceNode, Watcher watcher) {
        try {
           return zooKeeper.getChildren(serviceNode, watcher);
        } catch (KeeperException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
