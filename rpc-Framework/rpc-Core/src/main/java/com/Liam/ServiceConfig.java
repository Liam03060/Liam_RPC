package com.Liam;

/**
 * @author: Liam
 * @date: 2026-02-03 21:23
 * @desc: 描述一个服务要对外暴露什么接口 用哪个实现 属于哪个分组
 * 服务注册时要提交的配置表
 */
public class ServiceConfig<T> {
    //这个服务对外暴露的是哪个接口
    private Class<?> interfaceProvider;
    //真正提供功能的实现对象
    private Object ref;
    //same interface or group may do the different service
    private String group = "default";

    public Class<?> getInterface() {
        return interfaceProvider;
    }

    public void setInterface(Class<?> interfaceProvider) {
        this.interfaceProvider = interfaceProvider;
    }

    public Object getRef() {
        return ref;
    }

    public void setRef(Object ref) {
        this.ref = ref;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGroup() {
        return group;
    }

}
