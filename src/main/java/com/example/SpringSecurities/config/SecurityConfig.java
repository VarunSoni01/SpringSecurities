package com.example.SpringSecurities.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity // It will disable the default security configuration and enabled the self defined security configuration
public class SecurityConfig {

    @Autowired
    private UserDetailsService userDetailsService;
    @Autowired
    private JwtFilter jwtFilter;

    @Bean // This annotation will register the method's return object as a bean in the Spring Application Context
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception{ // This method will define the security filter chain for the application
//        return httpSecurity.build(); // it will build the security filter chain using the provided HttpSecurity object as of now there is no custom configuration added to the HttpSecurity object

        /*
        httpSecurity.csrf(customizer -> customizer.disable()); // Disable CSRF protection for simplicity in this example
        httpSecurity.authorizeHttpRequests(
                request -> request.anyRequest().authenticated() // no one can access any endpoint without authentication, gives 403 forbidden error
        );
//        httpSecurity.formLogin(Customizer.withDefaults()); // provides default login form for authentication on browser
        httpSecurity.httpBasic(Customizer.withDefaults()); // provides basic authentication for authentication on postman

        httpSecurity.sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) // Setting session management to stateless, meaning no session will be reused for every request a new session will be created and will go to login page if using old session token
                // to work it stateless session with browser we need to disable form login
        );


        return httpSecurity.build();
         */


//        shortcut
        return httpSecurity
                .csrf(customizer -> customizer.disable())
                .authorizeHttpRequests(
                        request -> request
                                .requestMatchers("register", "login") // allow access to register and login endpoints without authentication
                                .permitAll()
                                .anyRequest()
                                .authenticated() // all other endpoints require authentication
                )
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

//    @Bean
//    public UserDetailsService userDetailsService(){ // This method will define the user details service for the application, disable the default user details service provided by Spring Security
//        UserDetails user1 = User
//                .withDefaultPasswordEncoder()
//                .username("varun1")
//                .password("varun123")
//                .roles("ADMIN")
//                .build(); // User is a class provided by Spring Security that implements UserDetails interface
//
//        UserDetails user2 = User
//                .withDefaultPasswordEncoder()
//                .username("harsh1")
//                .password("harsh123")
//                .roles("USER")
//                .build();
//
//        return new InMemoryUserDetailsManager(user1, user2); // InMemoryUserDetailsManager is an implementation of UserDetailsService that stores user details in memory
//    }

    @Bean
    public AuthenticationProvider authenticationProvider(){ // This method will define the authentication provider for the application, disable the default authentication provider provided by Spring Security
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(); // DaoAuthenticationProvider is an implementation of AuthenticationProvider that retrieves user details from a UserDetailsService
//        provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance()); // NoOpPasswordEncoder is used to store passwords in plain text, not recommended for production use
        provider.setPasswordEncoder(new BCryptPasswordEncoder(10)); // Using BCryptPasswordEncoder to encode passwords with a strength of 10
        provider.setUserDetailsService(userDetailsService);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception { // This method will define the authentication manager for the application and disable the default authentication manager provided by Spring Security
        return config.getAuthenticationManager();
    }
}
