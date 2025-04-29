package org.agro.agriculturesystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/farmguides/**").addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/farmguides/");

        //This defines the URL pattern the browser will use to request the images.

        // System.getProperty("user.dir") gives you the current working directory of your app — typically your project root.
    }
}
