package liamTest;

import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.WatchedEvent;
import org.apache.zookeeper.Watcher;
import org.apache.zookeeper.ZooKeeper;
import org.junit.Test;

public class myWatcher implements Watcher {

    //judge the connection event type
    @Override
    public void process(WatchedEvent watchedEvent) {
        if (watchedEvent.getType() == Event.EventType.None){
            if (watchedEvent.getState() == Event.KeeperState.SyncConnected){
                System.out.println("connection successfully");
            }else if (watchedEvent.getState() == Event.KeeperState.AuthFailed){
                System.out.println("zookeeper authentic fails");
            } else if (watchedEvent.getState() == Event.KeeperState.Disconnected){
                System.out.println("zookeeper disconnects");
            }
        } else if (watchedEvent.getType() == Event.EventType.NodeCreated){
            System.out.println(watchedEvent.getPath() + "was created");
        } else if (watchedEvent.getType() == Event.EventType.NodeDeleted){
            System.out.println(watchedEvent.getPath() + "was deleted");
        } else if (watchedEvent.getType() == Event.EventType.NodeDataChanged){
            System.out.println(watchedEvent.getPath() + "data changed");
        } else if (watchedEvent.getType() == Event.EventType.NodeChildrenChanged){
            System.out.println(watchedEvent.getPath() + "children data changed");
        }
    }

}
