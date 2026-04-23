package com.farmacia.inventario.client;

import com.farmacia.inventario.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "medicamentosClient",
        url = "${services.medicamentos.url:${SERVICES_MEDICAMENTOS_URL:http://localhost:8081}}",
        configuration = FeignConfig.class
)
public interface MedicamentosClient {

    @GetMapping("/api/medicamentos/{codigo}")
    MedicamentoResponse obtenerMedicamento(@PathVariable("codigo") Long codigo);

    record MedicamentoResponse(
            Long id,
            Long codigo,
            String nombre,
            Integer cantidadComprimidos,
            boolean requiereReceta,
            Object receta
    ) {
    }
}
