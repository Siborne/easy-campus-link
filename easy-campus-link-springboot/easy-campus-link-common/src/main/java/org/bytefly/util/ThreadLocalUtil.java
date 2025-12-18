package org.bytefly.util;

import com.alibaba.ttl.TransmittableThreadLocal;

/**
 * ThreadLocal 工具类
 * @author Siborne
 */
public class ThreadLocalUtil {

    //提供ThreadLocal对象,
    private static final TransmittableThreadLocal THREAD_LOCAL = new TransmittableThreadLocal();

    //根据键获取值
    public static <T> T get(){
        return (T) THREAD_LOCAL.get();
    }

    //存储键值对
    public static void set(Object value){
        THREAD_LOCAL.set(value);
    }


    //清除ThreadLocal 防止内存泄漏
    public static void remove(){
        THREAD_LOCAL.remove();
    }

    private ThreadLocalUtil(){}

}
