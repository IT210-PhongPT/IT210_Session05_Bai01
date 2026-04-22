package com.re.session05_bai1.config;

import nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ITemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;
import org.springframework.web.servlet.ViewResolver;

/**
 * WebConfig.java - Cấu hình Spring MVC + Thymeleaf
 * Package: com.restaurant.bai1
 *
 * ĐÃ SỬA các lỗi cấu hình ViewResolver theo chuẩn Thymeleaf:
 *   1. Dùng SpringResourceTemplateResolver với suffix ".html" thay vì ".jsp"
 *   2. Thêm dấu "/" vào cuối prefix để tạo đường dẫn hợp lệ
 *   3. Đặt TemplateMode.HTML thay vì để mặc định không tường minh
 *   4. Kết nối TemplateResolver → SpringTemplateEngine → ThymeleafViewResolver
 *      (thiếu chuỗi kết nối này là nguyên nhân lỗi 500)
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.re.session05_bai1")
public class WebConfig implements WebMvcConfigurer {

    // BƯỚC 1: Template Resolver — tìm file .html đúng vị trí
    @Bean
    public org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver templateResolver() {
        org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver resolver =
                new org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver();

        // LỖI 1 ĐÃ SỬA: prefix thiếu dấu "/" ở cuối → đường dẫn bị sai
        // SAI:   resolver.setPrefix("/WEB-INF/views");
        // ĐÚNG:  resolver.setPrefix("/WEB-INF/templates/");
        resolver.setPrefix("/WEB-INF/templates/");

        // LỖI 2 ĐÃ SỬA: suffix ".jsp" không hợp lệ với Thymeleaf (Thymeleaf dùng .html)
        // SAI:   resolver.setSuffix(".jsp");
        // ĐÚNG:  resolver.setSuffix(".html");
        resolver.setSuffix(".html");

        // LỖI 3 ĐÃ SỬA (bổ sung): Thiếu khai báo TemplateMode — phải là HTML
        resolver.setTemplateMode(TemplateMode.HTML);

        resolver.setCharacterEncoding("UTF-8");

        // Tắt cache trong môi trường phát triển để dễ debug
        resolver.setCacheable(false);

        return resolver;
    }

    // BƯỚC 2: Template Engine — kết nối resolver + dialect
    @Bean
    public SpringTemplateEngine templateEngine(ITemplateResolver templateResolver) {
        SpringTemplateEngine engine = new SpringTemplateEngine();

        // LỖI 4 ĐÃ SỬA (bổ sung): Code gốc hoàn toàn thiếu SpringTemplateEngine
        // → Thymeleaf không thể hoạt động nếu không có bean này
        engine.setTemplateResolver(templateResolver);

        // Thêm Thymeleaf Layout Dialect (dependency đã khai báo trong build.gradle)
        engine.addDialect(new LayoutDialect());

        // Bật tính năng Spring EL (biểu thức Spring Expression Language trong template)
        engine.setEnableSpringELCompiler(true);

        return engine;
    }

    // BƯỚC 3: View Resolver — Spring MVC dùng để render view
    @Bean
    public ViewResolver viewResolver(SpringTemplateEngine templateEngine) {
        // LỖI 5 ĐÃ SỬA (bổ sung): Code gốc thiếu ThymeleafViewResolver
        // → Spring MVC không biết dùng Thymeleaf để render, dẫn đến lỗi 500
        ThymeleafViewResolver viewResolver = new ThymeleafViewResolver();
        viewResolver.setTemplateEngine(templateEngine);
        viewResolver.setCharacterEncoding("UTF-8");
        viewResolver.setOrder(1);
        return viewResolver;
    }
}