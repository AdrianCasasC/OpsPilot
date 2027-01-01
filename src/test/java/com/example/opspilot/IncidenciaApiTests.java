package com.example.opspilot;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

/** El modelo está simulado: aquí se prueba la API. El acierto del modelo se mide en evals/. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class IncidenciaApiTests {
  @Autowired
  MockMvc mvc;
  @Autowired
  IncidenciaRepository repositorio;
  @Autowired
  EntityManager em;
  @MockitoBean
  ClasificadorIncidencias clasificador;

  @BeforeEach
  void modeloSimulado() {
    when(clasificador.modelo()).thenReturn("simulado");
    when(clasificador.clasificar(anyString()))
        .thenReturn(new Clasificacion("VPN caída", Categoria.RED, Urgencia.BAJA));
  }

  @Test
  void alCrearLaFinalEsLaPropuestaYQuedaSinRevisar() throws Exception {
    mvc.perform(post("/incidencias").contentType(MediaType.APPLICATION_JSON)
        .content("{\"texto\": \"La VPN no funciona\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.urgenciaPropuesta").value("BAJA"))
        .andExpect(jsonPath("$.urgenciaFinal").value("BAJA"))
        .andExpect(jsonPath("$.versionPrompt").value(ClasificadorIncidencias.VERSION_PROMPT))
        .andExpect(jsonPath("$.revisadaPor").value(nullValue()));
  }

  @Test
  void corregirCambiaLaFinalPeroNoLaPropuesta() throws Exception {
    var id = guardar();
    mvc.perform(put("/incidencias/{id}/revision", id).contentType(MediaType.APPLICATION_JSON)
        .content("{\"categoria\": \"RED\", \"urgencia\": \"ALTA\", \"revisor\": \"ana\"}"))
        .andExpect(status().isOk());
    em.flush();
    em.clear(); // obliga a leer de la base, no de la caché de JPA
    mvc.perform(get("/incidencias/{id}", id))
        .andExpect(jsonPath("$.urgenciaPropuesta").value("BAJA"))
        .andExpect(jsonPath("$.urgenciaFinal").value("ALTA"))
        .andExpect(jsonPath("$.revisadaPor").value("ana"));
  }

  @Test
  void rechazaUnaUrgenciaQueNoExiste() throws Exception {
    mvc.perform(put("/incidencias/{id}/revision", guardar()).contentType(MediaType.APPLICATION_JSON)
        .content("{\"categoria\": \"RED\", \"urgencia\": \"CRITICA\", \"revisor\": \"ana\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void unTextoVacioNoLlegaAlModelo() throws Exception {
    mvc.perform(post("/incidencias").contentType(MediaType.APPLICATION_JSON).content("{\"texto\": \" \"}"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(clasificador);
  }

  @Test
  void siFallaElModeloDevuelve502YNoGuardaNada() throws Exception {
    when(clasificador.clasificar(anyString())).thenThrow(new ClasificacionFallidaException("caído", null));
    var antes = repositorio.count();
    mvc.perform(post("/incidencias").contentType(MediaType.APPLICATION_JSON).content("{\"texto\": \"algo\"}"))
        .andExpect(status().isBadGateway());
    assertEquals(antes, repositorio.count());
  }

  @Test
  void unaIncidenciaQueNoExisteDevuelve404() throws Exception {
    mvc.perform(get("/incidencias/{id}", -1)).andExpect(status().isNotFound());
  }

  private Long guardar() {
    return repositorio.saveAndFlush(new Incidencia("La VPN no funciona",
        new Clasificacion("VPN caída", Categoria.RED, Urgencia.BAJA), "simulado", "test")).getId();
  }
}
