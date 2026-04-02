package com.partner_in_trade.trade.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods that require JWT authentication
 * This is more for documentation purposes as all routes are protected by default
 * except those explicitly permitted in SecurityConfig
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireAuth {
    
    /**
     * Optional description of the authentication requirement
     */
    String value() default "";
}