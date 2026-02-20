// file: com/example/holl_sazib/config/SecurityConfig.kt
package com.example.holl_sazib.config

import com.example.holl_sazib.security.AuthTokenFilter
import com.example.holl_sazib.security.OAuth2LoginSuccessHandler
import com.example.holl_sazib.service.CustomOAuth2UserService
import com.example.holl_sazib.service.CustomUserDetailsService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.http.HttpMethod

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val userDetailsService: CustomUserDetailsService,
    private val authTokenFilter: AuthTokenFilter,
    private val oAuth2UserService: CustomOAuth2UserService,
    private val oAuth2LoginSuccessHandler: OAuth2LoginSuccessHandler
) {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun authenticationManager(authenticationConfiguration: AuthenticationConfiguration): AuthenticationManager =
        authenticationConfiguration.authenticationManager

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOriginPatterns = listOf("*")
        configuration.allowedMethods = listOf(
            HttpMethod.GET.name(),
            HttpMethod.POST.name(),
            HttpMethod.PUT.name(),
            HttpMethod.PATCH.name(),
            HttpMethod.DELETE.name(),
            HttpMethod.OPTIONS.name()
        )
        configuration.allowedHeaders = listOf("*")
        configuration.allowCredentials = true
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    @Bean
    fun restAuthenticationEntryPoint(): AuthenticationEntryPoint =
        AuthenticationEntryPoint { _, response, authException ->
            response.status = 401
            response.contentType = "application/json"
            response.writer.write("""{"status":401,"error":"Unauthorized","message":"Authentication failed: ${authException.message ?: "Invalid credentials"}"}""")
        }

    @Bean
    fun restAccessDeniedHandler(): AccessDeniedHandler =
        AccessDeniedHandler { _, response, accessDeniedException ->
            response.status = 403
            response.contentType = "application/json"
            response.writer.write("""{"status":403,"error":"Forbidden","message":"Access denied: ${accessDeniedException.message ?: "Insufficient permissions"}"}""")
        }

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .cors { it.configurationSource(corsConfigurationSource()) }
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .exceptionHandling {
                it.authenticationEntryPoint(restAuthenticationEntryPoint())
                it.accessDeniedHandler(restAccessDeniedHandler())
            }
            .authorizeHttpRequests {
                it.requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                it.requestMatchers("/api/auth/**", "/api/meals/attendance/scan", "/oauth2/**", "/ws/**", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                it.requestMatchers(HttpMethod.GET, "/api/halls").permitAll()
                it.anyRequest().authenticated()
            }
            .oauth2Login {
                it.userInfoEndpoint { userInfo -> userInfo.userService(oAuth2UserService) }
                it.successHandler(oAuth2LoginSuccessHandler)
            }
            .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }
}