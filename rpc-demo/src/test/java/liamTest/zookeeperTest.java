package liamTest;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

public class zookeeperTest {

    ZooKeeper zooKeeper;
    CountDownLatch connectedLatch = new CountDownLatch(1);

    @Before
    public void createZk() throws Exception {
        String connectString = "127.0.0.1:2181";
        int timeout = 10000;

        CountDownLatch latch = new CountDownLatch(1);

        zooKeeper = new ZooKeeper(connectString, timeout, event -> {
            if (event.getState() == Watcher.Event.KeeperState.SyncConnected) {
                latch.countDown();
            }
        });

        latch.await();
    }

    @After
    public void closeZk() {
        try {
            if (zooKeeper != null) {
                zooKeeper.close();
                System.out.println("ZooKeeper session closed");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void CreatpermenentNode() throws InterruptedException, KeeperException {
        String result = zooKeeper.create(
                "/Liam01",
                "hello".getBytes(StandardCharsets.UTF_8),
                ZooDefs.Ids.OPEN_ACL_UNSAFE,
                CreateMode.PERSISTENT
        );

        System.out.println(result);
    }

    @Test
    public void DeletepermenentNode() throws InterruptedException, KeeperException {
        try {
            zooKeeper.delete("/Liam01",-1);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (KeeperException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (zooKeeper!=null){
                    zooKeeper.close();
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        }

    @Test
    public void testExistsPNode(){
        try {
            // version: cas  mysql  乐观锁，  也可以无视版本号  -1
            Stat stat = zooKeeper.exists("/Liam01", null);

            zooKeeper.setData("/Liam01","hi".getBytes(),-1);

            zooKeeper.setData("/Liam","hi".getBytes(StandardCharsets.UTF_8),-1);

            // 当前节点的数据版本
            int version = stat.getVersion();
            System.out.println("version = " + version);
            // 当前节点的acl数据版本
            int aversion = stat.getAversion();
            System.out.println("aversion = " + aversion);
            // 当前子节点数据的版本
            int cversion = stat.getCversion();
            System.out.println("cversion = " + cversion);

        } catch (KeeperException | InterruptedException e) {
            e.printStackTrace();
        } finally {
            try {
                if(zooKeeper != null){
                    zooKeeper.close();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Test
    public void testWatcher(){
        try {
            zooKeeper.exists("/Liam01",new myWatcher());
            while (true){
                Thread.sleep(1000);
            }
        } catch (KeeperException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if(zooKeeper != null){
                    zooKeeper.close();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    }

