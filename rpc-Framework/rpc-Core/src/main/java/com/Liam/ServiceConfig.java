package com.Liam;

/**
 * @author: Liam
 * @date: 2026-02-03 21:23
 * @desc: To show which interface exposed, implementation class for interface, give a specific id
 */
public class ServiceConfig<T> {
    private Class<?> interfaceProvider;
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
