package com.pablo.springcloud.app.gateway.filters;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.OrderedGatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

@Component
public class SampleCookieGatewayFilterFactory extends AbstractGatewayFilterFactory<SampleCookieGatewayFilterFactory.ConfigurationCookie>{

	private final Logger logger = org.slf4j.LoggerFactory.getLogger(SampleCookieGatewayFilterFactory.class);
	public SampleCookieGatewayFilterFactory() {
		super(ConfigurationCookie.class);//asignamos la clase del padre que hicimos :)
	}
	
	@Override // estamos sobreescribiendo el metodo de la clase 'padre' AbstractGatewayFilterFactory
	public GatewayFilter apply(ConfigurationCookie config) {//aca pasamos nuestra clase y podemos usar cookies response etc
		return new OrderedGatewayFilter(
				(exchange, chain) ->{
					logger.info("ejecutando pre gateway filter factory "+config.message);
					//mas personalizado
					return chain.filter(exchange).then(Mono.fromRunnable(()->{
						Optional.ofNullable(config.value).ifPresent(cookie ->{
							exchange.getResponse().addCookie(ResponseCookie.from(config.name, cookie).build());//pasamos la cookie y agregamos y build Create the HttpCookie.
						});
						logger.info("ejecutando post gateway filter factory "+config.message);
						
					}));
				},100);
				
	}
	
	//sobreescribimos este metodo para hacer una lista de campos
	@Override
	public List<String> shortcutFieldOrder(){
		return Arrays.asList("message","name","value");//pormoe
	}
	
	//Al sobrescribir name() en SampleCookieGatewayFilterFactory, cambias el identificador que usa Spring Cloud Gateway para referirse al filtro.
	//Por lo tanto, Spring esperará el nombre "EjemploCookie" en lugar de "SampleCookie".
	//	@Override
	//	public String name() {
	//		return "EjemploCookie";
	//	}

	public static class ConfigurationCookie{
		private String name;
		
		private String value;
		private String message;
		
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		public String getValue() {
			return value;
		}
		public void setValue(String value) {
			this.value = value;
		}
		public String getMessage() {
			return message;
		}
		public void setMessage(String message) {
			this.message = message;
		}

	}
}
