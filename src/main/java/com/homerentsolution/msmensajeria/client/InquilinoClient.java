package com.homerentsolution.msmensajeria.client;

import com.homerentsolution.msmensajeria.dto.InquilinoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// MS-Inquilinos: se usa para saber qué inquilino tiene la sesión a partir de su correo
@FeignClient(name = "ms-inquilinos", url = "${ms.inquilinos.url}")
public interface InquilinoClient {

    @GetMapping("/api/v1/inquilinos/email/{email}")
    InquilinoDTO obtenerPorEmail(@PathVariable("email") String email);
}