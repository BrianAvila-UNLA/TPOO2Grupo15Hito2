package com.unla.grupo15.controllers.api;

import com.unla.grupo15.dto.api.PedidoCreateRequest;
import com.unla.grupo15.dto.api.PedidoItemResponse;
import com.unla.grupo15.dto.api.PedidoResponse;
import com.unla.grupo15.entities.DetallePedido;
import com.unla.grupo15.entities.Pedido;
import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.services.IPedidoService;
import com.unla.grupo15.services.IUnidadVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@Validated
@Tag(name = "Pedidos", description = "Operaciones REST sobre pedidos")
public class PedidoRestController {

    private final IPedidoService pedidoService;
    private final IUnidadVentaService unidadVentaService;

    public PedidoRestController(IPedidoService pedidoService, IUnidadVentaService unidadVentaService) {
        this.pedidoService = pedidoService;
        this.unidadVentaService = unidadVentaService;
    }

    @PostMapping
    @Operation(summary = "Registrar un pedido",
            description = "Registra un pedido para una unidad de venta usando identificadores de plato y cantidades.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido registrado",
                    content = @Content(schema = @Schema(implementation = PedidoResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o pedido fuera del festival",
                    content = @Content),
            @ApiResponse(responseCode = "404", description = "Unidad de venta inexistente",
                    content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "En productos, cada clave es un ID de plato y su valor es la cantidad.",
            content = @Content(
                    schema = @Schema(implementation = PedidoCreateRequest.class),
                    examples = @ExampleObject(
                            name = "Pedido con dos productos",
                            value = """
                                    {
                                      "unidadVentaId": 1,
                                      "productos": {
                                        "1": 2,
                                        "2": 1
                                      }
                                    }
                                    """)))
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoCreateRequest request) {
        UnidadVenta unidadVenta = unidadVentaService.findById(request.unidadVentaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró la unidad de venta"));

        try {
            Pedido pedido = pedidoService.registrarPedido(request.productos(), unidadVenta);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(pedido));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    @GetMapping
    @Operation(summary = "Buscar pedidos por filtros",
            description = "Filtra por unidad de venta, festival y rango inclusivo de fechas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedidos encontrados",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = PedidoResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Filtros inválidos",
                    content = @Content)
    })
    public List<PedidoResponse> buscar(
            @Parameter(description = "Identificador de la unidad de venta")
            @RequestParam @Positive long unidadVentaId,
            @Parameter(description = "Identificador del festival")
            @RequestParam @Positive long festivalId,
            @Parameter(description = "Fecha inicial del rango (inclusive)")
            @RequestParam LocalDate fechaDesde,
            @Parameter(description = "Fecha final del rango (inclusive)")
            @RequestParam LocalDate fechaHasta) {
        if (fechaDesde.isAfter(fechaHasta)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La fecha inicial no puede ser posterior a la fecha final.");
        }

        return pedidoService.buscarPorFiltros(unidadVentaId, festivalId, fechaDesde, fechaHasta).stream()
                .map(PedidoRestController::toResponse)
                .toList();
    }

    private static PedidoResponse toResponse(Pedido pedido) {
        List<PedidoItemResponse> productos = pedido.getDetalles().stream()
                .map(PedidoRestController::toItemResponse)
                .toList();
        BigDecimal total = productos.stream()
                .map(PedidoItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PedidoResponse(
                pedido.getId(),
                pedido.getFechaPedido(),
                pedido.getUnidadVenta().getIdUnidadVenta(),
                pedido.getFestival().getIdFestival(),
                total,
                productos);
    }

    private static PedidoItemResponse toItemResponse(DetallePedido detalle) {
        return new PedidoItemResponse(
                detalle.getPlato().getId(),
                detalle.getPlato().getNombrePlato(),
                detalle.getCantidad(),
                detalle.getSubtotal());
    }
}
