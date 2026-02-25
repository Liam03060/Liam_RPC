package com.Liam;

import com.Liam.discovery.RegistryConfig;
import com.Liam.heartbeatDetect.heartbeatDetector;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class consumerApplication {

    public static void main(String[] args) {
        ReferenceConfig<helloRpc> reference = new ReferenceConfig<>();
        reference.setInterface(helloRpc.class);

        //代理做了什么
        //链接注册中心 拉取服务列表 选择一个服务建立连接
        //发送请求 携带信息（接口名，参数列表，方法名）
        //获取结果
        rpcBootstrap.getInstance()
                .application("rpc-consumer")
                .registry(new RegistryConfig("zookeeper://127.0.0.1:2181"))
                .serialise("hessian")
                .compress("gzip")
                .reference(reference);

        helloRpc helloRpc = reference.get();

       /* String sayHi = helloRpc.sayHi("hi");
        log.info("sayHi -->{}", sayHi);*/

        /*for (int i = 0; i < 10; i++) {
            String sayHi = helloRpc.sayHi("hi");
            log.info("sayHi -->{}", sayHi);
        }*/

       System.out.println("开始心跳检测");
       heartbeatDetector.heartbeatDetector(helloRpc.class.getName());

    }
}
