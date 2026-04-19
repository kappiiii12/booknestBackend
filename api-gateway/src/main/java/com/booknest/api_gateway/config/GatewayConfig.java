package com.booknest.api_gateway.config;

import com.booknest.api_gateway.filter.AuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private AuthFilter authFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                // ── API-DOCS PROXY ROUTES (for Swagger aggregation) ──────────────
                .route("auth-docs", r -> r
                        .path("/api-docs/auth-service")
                        .filters(f -> f.rewritePath("/api-docs/auth-service", "/v3/api-docs"))
                        .uri("lb://AUTH-SERVICE"))

                .route("book-docs", r -> r
                        .path("/api-docs/book-service")
                        .filters(f -> f.rewritePath("/api-docs/book-service", "/v3/api-docs"))
                        .uri("lb://BOOK-SERVICE"))

                .route("cart-docs", r -> r
                        .path("/api-docs/cart-service")
                        .filters(f -> f.rewritePath("/api-docs/cart-service", "/v3/api-docs"))
                        .uri("lb://CART-SERVICE"))

                .route("order-docs", r -> r
                        .path("/api-docs/order-service")
                        .filters(f -> f.rewritePath("/api-docs/order-service", "/v3/api-docs"))
                        .uri("lb://ORDER-SERVICE"))

                .route("wallet-docs", r -> r
                        .path("/api-docs/wallet-service")
                        .filters(f -> f.rewritePath("/api-docs/wallet-service", "/v3/api-docs"))
                        .uri("lb://WALLET-SERVICE"))

                .route("review-docs", r -> r
                        .path("/api-docs/review-service")
                        .filters(f -> f.rewritePath("/api-docs/review-service", "/v3/api-docs"))
                        .uri("lb://REVIEW-SERVICE"))

                .route("notification-docs", r -> r
                        .path("/api-docs/notification-service")
                        .filters(f -> f.rewritePath("/api-docs/notification-service", "/v3/api-docs"))
                        .uri("lb://NOTIFICATION-SERVICE"))

                .route("wishlist-docs", r -> r
                        .path("/api-docs/wishlist-service")
                        .filters(f -> f.rewritePath("/api-docs/wishlist-service", "/v3/api-docs"))
                        .uri("lb://WISHLIST-SERVICE"))

                // ── AUTH SERVICE (fully public) ───────────────────────────────────
                .route("auth-service", r -> r
                        .path("/auth/**")
                        .uri("lb://AUTH-SERVICE"))

                // ── BOOK SERVICE ──────────────────────────────────────────────────
                // Public: GET /books/** — browse, search, filter without login
                .route("book-service-public", r -> r
                        .path("/books/**")
                        .and()
                        .method("GET")
                        .uri("lb://BOOK-SERVICE"))

                // Protected: POST /books/addbook, PUT /books/{id}, DELETE /books/{id}
                .route("book-service-protected", r -> r
                        .path("/books/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://BOOK-SERVICE"))

                // ── REVIEW SERVICE ────────────────────────────────────────────────
                // Public: GET /reviews/** — read reviews without login
                .route("review-service-public", r -> r
                        .path("/reviews/**")
                        .and()
                        .method("GET")
                        .uri("lb://REVIEW-SERVICE"))

                // Protected: POST/PUT/DELETE reviews
                .route("review-service-protected", r -> r
                        .path("/reviews/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://REVIEW-SERVICE"))

                // ── CART SERVICE (protected) ──────────────────────────────────────
                .route("cart-service", r -> r
                        .path("/cart/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://CART-SERVICE"))

                // ── ORDER SERVICE (protected) ─────────────────────────────────────
                .route("order-service", r -> r
                        .path("/orders/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://ORDER-SERVICE"))

                // ── WALLET SERVICE (protected) ────────────────────────────────────
                .route("wallet-service", r -> r
                        .path("/wallet/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://WALLET-SERVICE"))

                // ── NOTIFICATION SERVICE (protected) ──────────────────────────────
                .route("notification-service", r -> r
                        .path("/notifications/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://NOTIFICATION-SERVICE"))

                // ── WISHLIST SERVICE (protected) ──────────────────────────────────
                .route("wishlist-service", r -> r
                        .path("/wishlist/**")
                        .filters(f -> f.filter(authFilter.authFilter()))
                        .uri("lb://WISHLIST-SERVICE"))

                .build();
    }
}