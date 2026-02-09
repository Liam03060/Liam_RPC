import com.Liam.*;
import com.Liam.discovery.RegistryConfig;
import com.Liam.impl.helloRpcImpl;

public class providerApplication {
    public static void main(String[] args) {
        //定义具体服务
        ServiceConfig<helloRpc> service = new ServiceConfig<>();
        service.setInterface(helloRpc.class);
        service.setRef(new helloRpcImpl());
        //封装发布的内容
        //定义注册中心
        //通过启动引导程序，启动服务提供方
        //配置--应用名称--注册中心
        rpcBootstrap.getInstance()
                .application("rpc-provider")
                //judge the server type and create correspondent server
                .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
                .protocol(new ProtocolConfig("jdk"))
                .publish(service)
                .start();
    }
}
