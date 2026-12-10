package com.unla.grupo15.controllers.api;

import com.unla.grupo15.dto.api.PlatoCreateRequest;
import com.unla.grupo15.dto.api.PlatoResponse;
import com.unla.grupo15.entities.Plato;
import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.services.IPlatoService;
import com.unla.grupo15.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@Validated
@Tag(name = "Platos", description = "Operaciones REST sobre platos")
public class PlatoRestController {

    private final IPlatoService platoService;
    private final IUnidadVentaService unidadVentaService;

    public PlatoRestController(IPlatoService platoService, IUnidadVentaService unidadVentaService) {
        this.platoService = platoService;
        this.unidadVentaService = unidadVentaService;
    }

    @PostMapping
    @Operation(summary = "Crear un plato", description = "Registra un plato asociado a una unidad de venta existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Plato creado",
                    content = @Content(schema = @Schema(implementation = PlatoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Unidad de venta inexistente", content = @Content)
    })
    public ResponseEntity<PlatoResponse> crear(@Valid @RequestBody PlatoCreateRequest request) {
        UnidadVenta unidadVenta = unidadVentaService.findById(request.unidadVentaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró la unidad de venta"));

        Plato plato = new Plato(
                request.nombrePlato(),
                request.precioVenta(),
                request.costoProduccion(),
                unidadVenta);

        Plato guardado = platoService.insertOrUpdate(plato);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardado));
    }

    @GetMapping
    @Operation(
            summary = "Buscar platos por filtros",
            description = "Filtra por nombre (coincidencia parcial), identificador de unidad de venta y estado activo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Platos encontrados",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlatoResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Filtros inválidos", content = @Content)
    })
    public List<PlatoResponse> buscar(
            @Parameter(description = "Nombre completo o parcial del plato")
            @RequestParam @NotBlank String nombre,
            @Parameter(description = "Identificador de la unidad de venta")
            @RequestParam @Positive long unidadVentaId,
            @Parameter(description = "Estado activo del plato")
            @RequestParam boolean activo) {
        return platoService.buscarPorFiltros(nombre, unidadVentaId, activo).stream()
                .map(PlatoRestController::toResponse)
                .toList();
    }

    private static PlatoResponse toResponse(Plato plato) {
        Long unidadVentaId = plato.getUnidadVenta() == null
                ? null
                : plato.getUnidadVenta().getIdUnidadVenta();
        return new PlatoResponse(
                plato.getId(),
                plato.getNombrePlato(),
                plato.getPrecioVenta(),
                plato.getCostoProduccion(),
                plato.isActivo(),
                unidadVentaId);
    }
}
