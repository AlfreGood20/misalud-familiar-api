package io.github.alfregood20.apigestorfamiliarmedico.stock;

import io.github.alfregood20.apigestorfamiliarmedico.configuration.SecurityFacade;
import io.github.alfregood20.apigestorfamiliarmedico.exception.DuplicateException;
import io.github.alfregood20.apigestorfamiliarmedico.exception.RecursoNoEncontradoException;
import io.github.alfregood20.apigestorfamiliarmedico.exception.ReglaNegocioException;
import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.Medicamento;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.MedicamentoRepo;
import io.github.alfregood20.apigestorfamiliarmedico.medicamento.dto.MedicamentoResponse;
import io.github.alfregood20.apigestorfamiliarmedico.stock.dto.*;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.EstadoStockEnum;
import io.github.alfregood20.apigestorfamiliarmedico.stock.enums.UnidadStockEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMedicamentoServic {

    private final StockMedicamentoRepo stockMedicamentoRepo;
    private final MedicamentoRepo medicamentoRepo;
    private final SecurityFacade securityFacade;

    @Transactional
    public LoteStockDto crear(StockRequest request){
        Familia familia = securityFacade.getFamilia();
        Medicamento medicamento = buscarMedicamentoPorId(request.idMedicamento());
        String lote = request.lote().trim();

        if (stockMedicamentoRepo.existsByMedicamentoAndFamiliaAndLoteIgnoreCase(medicamento, familia, lote)) {
            throw new DuplicateException("El medicamento ya tiene registrado el lote " + lote + " en stock");
        }

        BigDecimal contenidoPorEmpaque = request.contenidoPorEmpaque();
        if (contenidoPorEmpaque == null || contenidoPorEmpaque.compareTo(BigDecimal.ZERO) <= 0) {
            contenidoPorEmpaque = BigDecimal.ONE;
        }
        BigDecimal cantidadTotalUnidades = request.cantidad().multiply(contenidoPorEmpaque);

        StockMedicamento stock = toEntity(request);
        stock.setContenidoPorEmpaque(contenidoPorEmpaque);
        stock.setCantidad(cantidadTotalUnidades);
        stock.setEstado(calcularEstado(cantidadTotalUnidades, request.fechaCaducidad()));

        stock.setFamilia(familia);
        stock.setMedicamento(medicamento);
        stock.setUnidad(UnidadStockEnum.de(medicamento.getFormaFarmaceutica()));

        stockMedicamentoRepo.save(stock);
        return toLoteStockDto(stock);
    }

    @Transactional(readOnly = true)
    public LoteStockDto obtenerPorId(Long idStock){
        StockMedicamento stock = buscarStockPorId(idStock, securityFacade.getFamilia());

        return toLoteStockDto(stock);
    }

    @Transactional(readOnly = true)
    public Page<StockResponse> obtenerPorFiltros(
            String nombre, boolean bajoMinimo, EstadoStockEnum estado, Pageable pageable
    ){
        Page<StockResumenProyeccion> pagina = stockMedicamentoRepo.obtenerResumenPorFiltros(
                securityFacade.getFamilia(),
                nombre,
                bajoMinimo,
                estado,
                pageable
        );

        return pagina.map(this::toResumenResponse);
    }

    @Transactional(readOnly = true)
    public StockDetalleResponse obtenerPorMedicamento(Long idMedicamento) {
        Familia familia = securityFacade.getFamilia();
        List<StockMedicamento> lotes = stockMedicamentoRepo
                .findByFamiliaAndMedicamento_IdOrderByFechaCaducidadAscIdAsc(familia, idMedicamento);
        if (lotes.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No se encontró stock para el medicamento con ID: " + idMedicamento
            );
        }

        List<StockMedicamento> lotesActivos = lotes.stream()
                .filter(lote -> lote.getEstado() != EstadoStockEnum.DESECHADO)
                .toList();
        BigDecimal cantidadTotal = sumarCantidad(lotesActivos);
        BigDecimal cantidadMinimaTotal = sumarCantidadMinima(lotesActivos);
        StockMedicamento primerLote = lotes.get(0);

        return new StockDetalleResponse(
                toMedicamentoResponse(primerLote.getMedicamento()),
                cantidadTotal,
                cantidadMinimaTotal,
                primerLote.getUnidad(),
                lotes.size(),
                cantidadTotal.compareTo(cantidadMinimaTotal) <= 0,
                lotes.stream().map(this::toLoteStockDto).toList()
        );
    }

    @Transactional
    public void eliminarPorId(Long idStock){
        StockMedicamento stock = buscarStockPorId(idStock, securityFacade.getFamilia());

        stockMedicamentoRepo.delete(stock);
    }

    @Transactional
    public void eliminarPorMedicamento(Long idMedicamento) {
        Familia familia = securityFacade.getFamilia();
        if (!stockMedicamentoRepo.existsByFamiliaAndMedicamento_Id(familia, idMedicamento)) {
            throw new RecursoNoEncontradoException("No se encontró stock para el medicamento con ID: " + idMedicamento);
        }

        stockMedicamentoRepo.deleteByFamiliaAndMedicamento_Id(
                familia, idMedicamento
        );
    }

    @Transactional
    public LoteStockDto actualizarDatoStock(Long idStock, StockUpdateRequest request){
        StockMedicamento stock = buscarStockPorId(idStock, securityFacade.getFamilia());
        validarLoteDisponible(stock, request.lote());

        stock.setCantidad(request.cantidad());
        if (request.contenidoPorEmpaque() != null) {
            stock.setContenidoPorEmpaque(request.contenidoPorEmpaque());
        }
        stock.setCantidadMinima(request.cantidadMinima());
        stock.setUnidad(request.unidad());
        stock.setPresentacion(request.presentacion());
        stock.setLote(request.lote().trim());
        stock.setUbicacion(request.ubicacion());
        stock.setAbierto(request.abierto());
        stock.setFechaCaducidad(request.fechaCaducidad());
        stock.setEstado(calcularEstado(stock.getCantidad(), stock.getFechaCaducidad()));

        return toLoteStockDto(stockMedicamentoRepo.save(stock));
    }

    @Transactional
    public LoteStockDto actualizarDatosParcial(
            Long idStock, StockUpdateParcialRequest request
    ){
        StockMedicamento stock = buscarStockPorId(idStock, securityFacade.getFamilia());

        if (request.estado() != null) {
            BigDecimal cantidadEfectiva = request.cantidad() != null ? request.cantidad() : stock.getCantidad();
            if (request.estado() == EstadoStockEnum.DISPONIBLE
                    && cantidadEfectiva.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ReglaNegocioException(
                        "No se puede cambiar a DISPONIBLE con cantidad 0 o menor. "
                                + "Debes reabastecer o aumentar la cantidad primero."
                );
            }

            stock.setEstado(request.estado());
            if (request.estado() == EstadoStockEnum.AGOTADO || request.estado() == EstadoStockEnum.DESECHADO) {
                stock.setCantidad(BigDecimal.ZERO);
            } else if (request.cantidad() != null) {
                stock.setCantidad(request.cantidad());
            }
        } else if (request.cantidad() != null) {
            stock.setCantidad(request.cantidad());
            stock.setEstado(calcularEstado(stock.getCantidad(), stock.getFechaCaducidad()));
        }

        if (request.contenidoPorEmpaque() != null) {
            stock.setContenidoPorEmpaque(request.contenidoPorEmpaque());
        }

        if (request.cantidadMinima() != null) {
            stock.setCantidadMinima(request.cantidadMinima());
        }
        if (request.unidad() != null) {
            stock.setUnidad(request.unidad());
        }
        if (request.presentacion() != null) {
            stock.setPresentacion(request.presentacion());
        }
        if (request.lote() != null && !request.lote().isBlank()) {
            validarLoteDisponible(stock, request.lote());
            stock.setLote(request.lote().trim());
        }
        if (request.ubicacion() != null) {
            stock.setUbicacion(request.ubicacion());
        }
        if (request.abierto() != null) {
            stock.setAbierto(request.abierto());
        }

        return toLoteStockDto(stockMedicamentoRepo.save(stock));
    }


    // FUNCIONES REUTILIZABLES
    private Medicamento buscarMedicamentoPorId(Long id){
        return medicamentoRepo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Medicamento con ID:"+id+" no encontrado"));
    }

    private StockMedicamento buscarStockPorId(Long id, Familia familia){
        return stockMedicamentoRepo.findByIdAndFamilia(id, familia)
                .orElseThrow(() -> new RecursoNoEncontradoException("Stock con ID:"+id+" no encontrado"));
    }

    private StockMedicamento toEntity(StockRequest request){
        return StockMedicamento.builder()
                .cantidad(request.cantidad())
                .contenidoPorEmpaque(
                        request.contenidoPorEmpaque() != null ? request.contenidoPorEmpaque() : BigDecimal.ONE
                )
                .cantidadMinima(request.cantidadMinima() != null ? request.cantidadMinima() : BigDecimal.ZERO)
                .fechaCaducidad(request.fechaCaducidad())
                .presentacion(request.presentacion())
                .lote(request.lote().trim())
                .ubicacion(request.ubicacion())
                .abierto(request.abierto())
                .build();
    }

    private LoteStockDto toLoteStockDto(StockMedicamento response){
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), response.getFechaCaducidad());
        long diasParaRespuesta = diasRestantes <= 0 ? 0 : diasRestantes;

        return new LoteStockDto(
          response.getId(),
          response.getLote(),
          response.getPresentacion(),
          response.getContenidoPorEmpaque(),
          response.getCantidad(),
          response.getCantidadMinima(),
          response.getUnidad(),
          response.getUbicacion(),
          response.isAbierto(),
          response.getEstado(),
          response.getFechaCaducidad(),
          diasParaRespuesta,
          response.getFechaRegistro()
        );
    }

    private StockResponse toResumenResponse(StockResumenProyeccion resumen) {
        LocalDate hoy = LocalDate.now();
        LocalDate proximaCaducidad = resumen.proximaCaducidad();
        boolean tieneLotesProximosACaducar = proximaCaducidad != null
                && !proximaCaducidad.isAfter(hoy.plusDays(30));
        BigDecimal cantidadTotal = resumen.cantidadTotal();
        BigDecimal cantidadMinimaTotal = resumen.cantidadMinimaTotal();

        return new StockResponse(
                toMedicamentoResponse(resumen),
                cantidadTotal,
                cantidadMinimaTotal,
                UnidadStockEnum.de(resumen.formaFarmaceutica()),
                Math.toIntExact(resumen.totalLotes()),
                cantidadTotal.compareTo(cantidadMinimaTotal) <= 0,
                tieneLotesProximosACaducar,
                proximaCaducidad
        );
    }

    private BigDecimal sumarCantidad(List<StockMedicamento> lotes) {
        return lotes.stream()
                .map(StockMedicamento::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarCantidadMinima(List<StockMedicamento> lotes) {
        return lotes.stream()
                .map(StockMedicamento::getCantidadMinima)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private MedicamentoResponse toMedicamentoResponse(StockResumenProyeccion resumen) {
        return new MedicamentoResponse(
                resumen.idMedicamento(),
                resumen.nombreComercial(),
                resumen.sustanciaActiva(),
                resumen.concentracion(),
                resumen.formaFarmaceutica(),
                resumen.viaAdministracion(),
                resumen.requiereReceta(),
                resumen.requiereRefrigeracion(),
                resumen.contraindicadoEmbarazo(),
                resumen.contraindicadoLactancia()
        );
    }

    private MedicamentoResponse toMedicamentoResponse(Medicamento response){
        return new MedicamentoResponse(
                response.getId(),
                response.getNombreComercial(),
                response.getSustanciaActiva(),
                response.getConcentracion(),
                response.getFormaFarmaceutica(),
                response.getViaAdministracion(),
                response.isRequiereReceta(),
                response.isRequiereRefrigeracion(),
                response.isContraindicadoEmbarazo(),
                response.isContraindicadoLactancia()
        );
    }

    private void validarLoteDisponible(StockMedicamento stock, String lote) {
        String loteNormalizado = lote.trim();
        if (!stock.getLote().equalsIgnoreCase(loteNormalizado)
                && stockMedicamentoRepo.existsByMedicamentoAndFamiliaAndLoteIgnoreCaseAndIdNot(
                        stock.getMedicamento(),
                        stock.getFamilia(),
                        loteNormalizado,
                        stock.getId()
                )) {
            throw new DuplicateException("El medicamento ya tiene registrado el lote " + loteNormalizado + " en stock");
        }
    }

    private EstadoStockEnum calcularEstado(BigDecimal cantidad, LocalDate fechaCaducidad) {
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            return EstadoStockEnum.AGOTADO;
        }
        if (fechaCaducidad.isBefore(LocalDate.now())) {
            return EstadoStockEnum.CADUCADO;
        }
        return EstadoStockEnum.DISPONIBLE;
    }

}
