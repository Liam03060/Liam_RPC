import com.Liam.ProtocolConfig;
import com.Liam.RegistryConfig;
import com.Liam.ServiceConfig;
import com.Liam.rpcBootstrap;

public class Application {
    public static void main(String[] args) {
        //定义具体服务
        ServiceConfig<GreetingService> service = new ServiceConfig<>();
        service.setInterface(GreetingService.class);
        service.setRef(new GreetingServiceImpl());
        //封装发布的内容
        //定义注册中心
        //通过启动引导程序，启动服务提供方
        //配置--应用名称--注册中心
        rpcBootstrap.getInstance()
                .application("rpc-provider")
                .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
                .protocol(new ProtocolConfig("jdk"))
                .publish(service);
    }
}
