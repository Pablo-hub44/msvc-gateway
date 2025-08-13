package com.pablo.springcloud.app.gateway.filters.controller;

import java.util.Collections;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppController {

	/**
	 * Método que recibe el código de autorización y lo devuelve en un mapa.
	 * 
	 * @param code
	 * @return
	 */
	@GetMapping("/authorized")
	public Map<String, String> authorized(@RequestParam String code) {
		return Map.of("code", code);
		
	}
	
	/**
	 * Método cierra sesion y lo devuelve en un mapa.
	 * 
	 * @param token
	 * @return
	 */
	@PostMapping("/logout")
	public Map<String, String> logout() {
      return Collections.singletonMap("logout", "ok");
        
    }
	
}
