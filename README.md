1. 服务调用方
发送报文 writeAndFlush(object) 请求
rpcRequest 请求包括了一些信息：请求ID（Long）
2. 压缩类型 （1 byte）
3. 序列化方式 （1 byte）
4. 负载payload(接口名字 方法名字 参数列表, 返回值类型)（1 byte）
5. 消息类型（普通请求，心跳检测请求）
报文包括什么：magic 4 bytes-> Liam.getBytes();
6. version 1 byte
7. headerLen 2 bytes
8. fullLen 报文总长度
9. serializeType 序列化长度 1 byte
10. compressType 1 byte
11. requestType 1 byte
12. requestId 8 bytes

2. 服务接收方
3. 通过netty 接收报文 pipeline生效 报文出栈
4. 第一个处理器 in/out log
5. 第二个处理器 解码器in 反序列化 msg >rpcRequest

3. 执行方法调用 得到结果

