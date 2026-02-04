package com.Liam;
import com.Liam.utils.ZookeeperNode;
import com.Liam.utils.zookeeperUtil;
import org.apache.zookeeper.*;

import java.util.List;

public class managerApplication {
    public static void main(String[] args) {
            ZooKeeper zookeeper = zookeeperUtil.createZookeeper(Constant.DEF_ZK_CONNECTION, Constant.DEF_TIME);
            //定义节点和数据
            String basePath = "/rpc-metaData";
            ZookeeperNode basePathNode = new ZookeeperNode(basePath, null);
            ZookeeperNode providerPathNode = new ZookeeperNode(basePath + "/providers", null);
            ZookeeperNode consumerPathNode = new ZookeeperNode(basePath + "/consumers", null);

            List.of(basePathNode, providerPathNode, consumerPathNode).forEach(node -> {
                zookeeperUtil.createZookeeperNode(zookeeper,null, node, CreateMode.PERSISTENT);
            });
            zookeeperUtil.close(zookeeper);
    }
}
