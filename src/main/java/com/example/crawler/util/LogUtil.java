package com.example.crawler.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/*
    日志工具类，格式化输出省份名，类名，消息等
* */
public class LogUtil {

    public static void info(Object caller,String message,Object... args){
        Logger logger = LoggerFactory.getLogger(caller.getClass());
        logger.info(buildPrefix(caller)+message,args);
    }

    public static void warn(Object caller,String message,Object... args){
        Logger logger = LoggerFactory.getLogger(caller.getClass());
        logger.info(buildPrefix(caller)+message,args);
    }

    public static void error(Object caller,String message,Object... args){
        Logger logger = LoggerFactory.getLogger(caller.getClass());
        logger.info(buildPrefix(caller)+message,args);
    }

    private static String buildPrefix(Object caller) {
        String className =caller.getClass().getSimpleName();
        return "[" +className +"]";
    }
}
