package com.example.demo.websocket;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class SpringContext {

    private static ApplicationContext context;

    @Autowired
    public void setContext(ApplicationContext ctx){
        context = ctx;
    }

    public static <T> T getBean(Class<T> clazz){
        return context.getBean(clazz);
    }
}

