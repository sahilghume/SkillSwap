package com.skillswap.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		//HttpSecurity - builder of securityFilterchain
		//after all customization -> build the chain
		// 1. Disable CSRF Protection
	    http.csrf(csrf -> csrf.disable())
	    
	    //2. Disable create of HttpSession
	        .sessionManagement(session ->
	            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	        )

	     //3. Retain only basic Authentication scheme for supporting REST Clients
	        .httpBasic(Customizer.withDefaults())
	        
	       //4. Add URL based authorization rules
	       //4.1 
	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/api/users/register", 
	            		"/api/users/login",
	            		"/api/users/logout").permitAll()
	            .requestMatchers(
	            	    "/",
	            	    "/login",
	            	    "/register",
	            	    "/dashboard",
	            	    "/skills",
	            	    "/my-skills",
	            	    "/matches",
	            	    "/exchange-requests",
	            	    "/feedback",
	            	    "/profile",
	            	    "/css/**",
	            	    "/js/**",
	            	    "/images/**",
	            	    "/favicon.ico",
	            	    "/error",
	            	    "/api/users/login",
	            	    "/api/users/register"
	            	).permitAll()
	            // Any remaining request needs only authentication
	            .anyRequest().authenticated()
	        )
	        
	        .exceptionHandling(exception -> exception
	        	    .authenticationEntryPoint(
	        	        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
	        	    )
	        	)

	        .addFilterBefore(jwtAuthenticationFilter,
	                UsernamePasswordAuthenticationFilter.class);

	    return http.build();
	}
}