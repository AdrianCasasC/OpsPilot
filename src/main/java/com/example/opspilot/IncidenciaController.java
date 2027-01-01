package com.example.opspilot;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/incidencias")
class IncidenciaController {
  private final ClasificadorIncidencias clasificador;
  private final IncidenciaService servicio;

  IncidenciaController(ClasificadorIncidencias clasificador, IncidenciaService servicio) {
    this.clasificador = clasificador;
    this.servicio = servicio;
  }

  record Peticion(@NotBlank @Size(max = 4000) String texto) {
  }

  record Revision(@NotNull Categoria categoria, @NotNull Urgencia urgencia, @NotBlank @Size(max = 100) String revisor) {
  }

  record Respuesta(Long id, String texto, String titulo,
      Categoria categoriaPropuesta, Urgencia urgenciaPropuesta,
      Categoria categoriaFinal, Urgencia urgenciaFinal,
      String revisadaPor, Instant revisadaEn,
      String modelo, String versionPrompt, Instant creadaEn) {

    static Respuesta de(Incidencia i) {
      return new Respuesta(i.getId(), i.getTexto(), i.getTitulo(),
          i.getCategoriaPropuesta(), i.getUrgenciaPropuesta(),
          i.getCategoriaFinal(), i.getUrgenciaFinal(),
          i.getRevisadaPor(), i.getRevisadaEn(),
          i.getModelo(), i.getVersionPrompt(), i.getCreadaEn());
    }
  }

  /** Clasifica sin guardar. Lo usan las evaluaciones. */
  @PostMapping("/clasificar")
  Clasificacion clasificar(@Valid @RequestBody Peticion peticion) {
    return clasificador.clasificar(peticion.texto());
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  Respuesta crear(@Valid @RequestBody Peticion peticion) {
    return Respuesta.de(servicio.crear(peticion.texto()));
  }

  @GetMapping
  List<Respuesta> ultimas() {
    return servicio.ultimas().stream().map(Respuesta::de).toList();
  }

  @GetMapping("/{id}")
  Respuesta buscar(@PathVariable Long id) {
    return Respuesta.de(servicio.buscar(id));
  }

  /** Confirma o corrige la propuesta. Confirmar es enviar los mismos valores. */
  @PutMapping("/{id}/revision")
  Respuesta revisar(@PathVariable Long id, @Valid @RequestBody Revision revision) {
    return Respuesta.de(servicio.revisar(id, revision.categoria(), revision.urgencia(), revision.revisor()));
  }
}
