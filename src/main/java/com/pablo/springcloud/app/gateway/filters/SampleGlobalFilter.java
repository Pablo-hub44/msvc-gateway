package com.pablo.springcloud.app.gateway.filters;

import java.util.Optional;

import org.slf4j.Logger;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
//ponerle que es un componente de spring
@Component
public class SampleGlobalFilter implements GlobalFilter, Ordered {

	private final Logger log = org.slf4j.LoggerFactory.getLogger(SampleGlobalFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		log.info("Ejecutando el pre filter");
		// podemos modificar la request
		exchange.getRequest().mutate()// mutate para hacer una copia de la request y no usar el original
				.headers(h -> h.add("token", "abcdefg"));// le pasamos un valor a la cabecera

		return chain.filter(exchange) // Ejecuta el siguiente filtro en la cadena.
				.then(Mono.fromRunnable(() -> { // Cuando el filtro se complete, ejecuta: // Operación sincrónica en un
												// Runnable.
					log.info("Ejecutando el post filter");
					String tokem = exchange.getRequest().getHeaders().getFirst("token"); /// .get("token").get(0);//
																							/// consiga el unico en la
																							// posicion 0
					if (tokem != null) {
						log.info("token: " + tokem);
						exchange.getResponse().getHeaders().add("token1", tokem);
					}

					Optional.ofNullable(exchange.getRequest().getHeaders().getFirst(tokem)).ifPresent(value -> {
						log.info("token2: " + value);
						exchange.getResponse().getHeaders().add("token2Agregado", tokem);
					});

					exchange.getResponse().getCookies().add("color", ResponseCookie.from("color", "red").build()); // clave
																													// |																							// valor
					exchange.getResponse().getHeaders().setContentType(MediaType.TEXT_PLAIN);// le estamos diciendo que
																								// la response la
																								// regrese como texto :o
				}));

	}
	// exchange Es un objeto clave que representa el contexto de una solicitud y una
	// respuesta HTTP, permitiendo acceder a información relacionada con ambas en un
	// flujo reactivo.
	// chain Es un objeto clave que representa la cadena de filtros que se
	// ejecutarán en una solicitud y respuesta HTTP, permitiendo ejecutar el
	// siguiente filtro en la cadena.

	@Override
	public int getOrder() {
		return 100;
	}

	// mono es un tipo de dato que se utiliza en programacion reactiva
	// en este caso es un tipo de dato que no tiene valor
	// contiene un solo objeto

	// flux es un tipo de dato que se utiliza en programacion reactiva
	// en este caso es un tipo de dato que no tiene valor
	// contiene varios objetos
	// flux es un stream de datos
	// mono es un solo objeto

	// nota: reactivo quiere decir que se ejecutan procesos en paralelo

}
