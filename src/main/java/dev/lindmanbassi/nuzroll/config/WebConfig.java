package dev.lindmanbassi.nuzroll.config;

import dev.lindmanbassi.nuzroll.domain.enums.Idioma;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Duration;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final CacheControl UM_ANO = CacheControl.maxAge(Duration.ofDays(365)).cachePublic();

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/img/**").addResourceLocations("classpath:/static/img/").setCacheControl(UM_ANO);
        registry.addResourceHandler("/css/**").addResourceLocations("classpath:/static/css/").setCacheControl(UM_ANO);
        registry.addResourceHandler("/js/**").addResourceLocations("classpath:/static/js/").setCacheControl(UM_ANO);
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, Idioma.class, Idioma::deCodigo);
    }
}
