package com.hotel.config;

import com.hotel.interceptor.LoginInterceptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(loginInterceptor)

                .addPathPatterns(

                        "/admin",
                        "/reports",
                        "/booking-report",
                        "/booking-report/export",

                        "/rooms",
                        "/add-room",
                        "/edit-room",
                        "/delete-room",
                        "/room-details",

                        "/customers",
                        "/customer-details",
                        "/search-customers",

                        "/booking",
                        "/booking-success",

                        "/payment",
                        "/payment-success"

                )

                .excludePathPatterns(

                        "/login",

                        "/css/**",
                        "/images/**",
                        "/js/**",

                        "/error"

                );

    }

}