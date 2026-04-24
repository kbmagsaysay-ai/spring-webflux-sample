package com.example.demo.config;

import com.example.demo.handler.UserHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * Functional routing configuration.
 *
 * Instead of @RequestMapping on a controller class, routes are defined as a
 * RouterFunction bean. This approach is more composable and testable:
 * routes can be combined, nested, and filtered programmatically.
 */
@Configuration
public class RouterConfig {

    @Bean
    public RouterFunction<ServerResponse> userRoutes(UserHandler handler) {
        return RouterFunctions.route()
                .GET("/api/users", handler::findAll)
                .GET("/api/users/{id}", handler::findById)
                .POST("/api/users", handler::create)
                .PUT("/api/users/{id}", handler::update)
                .DELETE("/api/users/{id}", handler::delete)
                .build();
    }
}
