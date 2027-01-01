package com.example.opspilot;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class IncidenciaService {
  private final ClasificadorIncidencias clasificador;
  private final IncidenciaRepository repositorio;

  IncidenciaService(ClasificadorIncidencias clasificador, IncidenciaRepository repositorio) {
    this.clasificador = clasificador;
    this.repositorio = repositorio;
  }

  // Sin @Transactional a propósito: no se retiene una conexión a la base mientras responde el modelo
  Incidencia crear(String texto) {
    var propuesta = clasificador.clasificar(texto);
    return repositorio.save(new Incidencia(
        texto, propuesta, clasificador.modelo(), ClasificadorIncidencias.VERSION_PROMPT));
  }

  List<Incidencia> ultimas() {
    return repositorio.findTop50ByOrderByIdDesc();
  }

  Incidencia buscar(Long id) {
    return repositorio.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @Transactional
  Incidencia revisar(Long id, Categoria categoria, Urgencia urgencia, String revisor) {
    var incidencia = buscar(id);
    incidencia.revisar(categoria, urgencia, revisor);
    return incidencia;
  }
}
