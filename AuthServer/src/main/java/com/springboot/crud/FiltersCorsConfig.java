package com.springboot.crud;

import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class FiltersCorsConfig implements WebMvcConfigurer {
	
	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry reg) {
				reg
				.addMapping("/**")
				.allowedOrigins("*")
				.allowedMethods("GET","POST","DELETE","PUT","PATCH")
				.allowedHeaders("*")
				.exposedHeaders("Authorization")
				.allowCredentials(false)
				.maxAge(3600);
			}
		};
	}
}
