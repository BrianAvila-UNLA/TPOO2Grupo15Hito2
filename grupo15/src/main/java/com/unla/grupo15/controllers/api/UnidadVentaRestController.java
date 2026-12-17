package com.unla.grupo15.controllers.api;

import com.unla.grupo15.dto.api.UnidadVentaCreateRequest;
import com.unla.grupo15.dto.api.UnidadVentaResponse;
import com.unla.grupo15.entities.Festival;
import com.unla.grupo15.entities.FoodTruck;
import com.unla.grupo15.entities.PuestoDesarmable;
import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.services.IFestivalService;
import com.unla.grupo15.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.dao.DataIntegrityViolationException;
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
import java.util.Locale;

@RestController
@RequestMapping("/api/unidades")
@Validated
@Tag(name = "Unidades de venta", description = "Operaciones REST sobre unidades de venta")
public class UnidadVentaRestController {

    private final IUnidadVentaService unidadVentaService;
    private final IFestivalService festivalService;

    public UnidadVentaRestController(
            IUnidadVentaService unidadVentaService,
            IFestivalService festivalService) {
        this.unidadVentaService = unidadVentaService;
        this.festivalService = festivalService;
    }

    @PostMapping
    @Operation(summary = "Crear una unidad de venta",
            description = "Registra una unidad de venta asociada a un festival existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidad de venta creada",
                    content = @Content(schema = @Schema(implementation = UnidadVentaResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Festival inexistente", content = @Content)
    })
    public ResponseEntity<UnidadVentaResponse> crear(
            @Valid @RequestBody UnidadVentaCreateRequest request) {
        Festival festival = festivalService.findById(request.festivalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el festival"));

        UnidadVenta unidadVenta = crearUnidad(request, festival);
        try {
            UnidadVenta guardada = unidadVentaService.insertOrUpdate(unidadVenta);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(guardada));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El código único ya está registrado.", exception);
        }
    }

    @GetMapping
    @Operation(summary = "Buscar unidades de venta por filtros",
            description = "Filtra por nombre comercial, rango inclusivo de superficie y tipo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unidades de venta encontradas",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = UnidadVentaResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Filtros inválidos",
                    content = @Content)
    })
    public List<UnidadVentaResponse> buscar(
            @Parameter(description = "Nombre completo o parcial de la unidad")
            @RequestParam @NotBlank String nombreComercial,
            @Parameter(description = "Superficie mínima (inclusive)")
            @RequestParam @Positive long superficieMin,
            @Parameter(description = "Superficie máxima (inclusive)")
            @RequestParam @Positive long superficieMax,
            @Parameter(description = "Tipo de unidad: FOODTRUCK o PUESTO")
            @RequestParam @Pattern(regexp = "FOODTRUCK|PUESTO") String tipo) {
        if (superficieMin > superficieMax) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La superficie mínima no puede ser mayor que la superficie máxima.");
        }

        return unidadVentaService.buscarPorFiltros(
                        nombreComercial,
                        superficieMin,
                        superficieMax,
                        tipo.toUpperCase(Locale.ROOT)).stream()
                .map(UnidadVentaRestController::toResponse)
                .toList();
    }

    private UnidadVenta crearUnidad(UnidadVentaCreateRequest request, Festival festival) {
        String tipo = request.tipo().toUpperCase(Locale.ROOT);
        UnidadVenta unidadVenta = switch (tipo) {
            case "FOODTRUCK" -> crearFoodTruck(request);
            case "PUESTO" -> crearPuesto(request);
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Tipo de unidad de venta inválido");
        };

        unidadVenta.setNombreComercial(request.nombreComercial().trim());
        unidadVenta.setSuperficie(request.superficie());
        unidadVenta.setCodigoUnico(request.codigoUnico().trim().toUpperCase(Locale.ROOT));
        unidadVenta.setFestival(festival);
        return unidadVenta;
    }

    private FoodTruck crearFoodTruck(UnidadVentaCreateRequest request) {
        if (!FoodTruck.esPatenteValida(request.patente())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La patente no tiene un formato válido");
        }

        FoodTruck foodTruck = new FoodTruck();
        foodTruck.setPatente(FoodTruck.normalizarPatente(request.patente()));
        foodTruck.setConexionElectrica(request.conexionElectrica());
        return foodTruck;
    }

    private PuestoDesarmable crearPuesto(UnidadVentaCreateRequest request) {
        if (request.cantidadCarpas() <= 0 || request.tiempoMontaje() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad de carpas y el tiempo de montaje deben ser mayores que cero");
        }

        PuestoDesarmable puesto = new PuestoDesarmable();
        puesto.setCantidadCarpas(request.cantidadCarpas());
        puesto.setTiempoMontaje(request.tiempoMontaje());
        return puesto;
    }

    private static UnidadVentaResponse toResponse(UnidadVenta unidadVenta) {
        Long festivalId = unidadVenta.getFestival() == null
                ? null
                : unidadVenta.getFestival().getIdFestival();

        if (unidadVenta instanceof FoodTruck foodTruck) {
            return new UnidadVentaResponse(
                    unidadVenta.getIdUnidadVenta(),
                    "FOODTRUCK",
                    unidadVenta.getNombreComercial(),
                    unidadVenta.getSuperficie(),
                    unidadVenta.getCodigoUnico(),
                    unidadVenta.getFechaCreacion(),
                    festivalId,
                    foodTruck.getPatente(),
                    foodTruck.isConexionElectrica(),
                    null,
                    null);
        }

        if (unidadVenta instanceof PuestoDesarmable puesto) {
            return new UnidadVentaResponse(
                    unidadVenta.getIdUnidadVenta(),
                    "PUESTO",
                    unidadVenta.getNombreComercial(),
                    unidadVenta.getSuperficie(),
                    unidadVenta.getCodigoUnico(),
                    unidadVenta.getFechaCreacion(),
                    festivalId,
                    null,
                    null,
                    puesto.getCantidadCarpas(),
                    puesto.getTiempoMontaje());
        }

        throw new IllegalArgumentException("Tipo de unidad de venta inválido");
    }
}
