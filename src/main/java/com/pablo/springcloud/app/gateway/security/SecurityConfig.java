package com.pablo.springcloud.app.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.server.SecurityWebFilterChain;

import reactor.core.publisher.Mono;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

	/**
	 * Método que configura la seguridad de la aplicación web. a cada ruta de nuestros
	 * microservicios se le asigna un rol
	 * los de cors y csrf se deshabilitan para que no se genere un error de cors 
	 * en la consola del navegador y para que no se genere un error de csrf
	 * @param http
	 * @return
	 */
	@Bean
	SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
		return http.authorizeExchange(authz -> {
			authz.pathMatchers("/authorized", "/logout").permitAll()
					.pathMatchers(HttpMethod.GET, "/api/items", "/api/products", "/api/users").permitAll()
					.pathMatchers(HttpMethod.GET, "/api/items/{id}", "/api/products/{id}", "/api/users/{id}")
					.hasAnyRole("ADMIN", "USER")
					//.hasAnyAuthority("SCOPE_read","SCOPE_write") // para que pueda leer los datos
					.pathMatchers("/api/items/**", "/api/products/**", "/api/users/**").hasRole("ADMIN")//
					 // resumnes las tres de abajo
					// .pathMatchers(HttpMethod.PUT,"/api/items/{id}","/api/products/{id}",
					// "/api/users/{id}").hasRole("ADMIN")
					// .pathMatchers(HttpMethod.POST,"/api/items","/api/products",
					// "/api/users").hasRole("ADMIN")
					// .pathMatchers(HttpMethod.DELETE,"/api/items/{id}","/api/products/{id}",
					// "/api/users/{id}").hasRole("ADMIN")
					.anyExchange().authenticated();
		}).cors(csrf -> csrf.disable())
				//.securityContextRepository(NoOpServerSecurityContextRepository.getInstance())//evitar que vuelva a generar el codigo cada request
				.oauth2Login(withDefaults()).oauth2Client(withDefaults())
				.oauth2ResourceServer( oauth2 -> oauth2.jwt(
						// antes withDefaults() 
						jwt -> jwt.jwtAuthenticationConverter(new Converter<Jwt, Mono<AbstractAuthenticationToken>>(){

							@Override
							public Mono<AbstractAuthenticationToken> convert(Jwt source) {
								// TODO Auto-generated method stub
								return null;
							}
							
						})
						)).build();

	}
}
