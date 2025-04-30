package com.topos.esim.common;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringUtils implements ApplicationContextAware {

    //Spring应用上下文环境
    private static ApplicationContext applicationCtx;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationCtx = applicationContext;
    }

    public static <T> T getBean(Class<T> clz) throws BeansException {
        return (T) applicationCtx.getBean(clz);
    }


    /**
     * 可以获取到具体的profile
     * @return 具体的profile
     */
    public static String getActiveProfile(){
        String[] profiles = applicationCtx.getEnvironment().getActiveProfiles();
        if (profiles.length != 0) {
            return profiles[0];
        }
        return "";
    }
}
