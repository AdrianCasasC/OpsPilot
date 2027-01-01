package com.example.opspilot;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
class Incidencia {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(updatable = false)
  private String texto;
  @Column(updatable = false)
  private String titulo;

  // Lo que dijo el modelo: se escribe una vez y no cambia nunca
  @Enumerated(EnumType.STRING)
  @Column(updatable = false)
  private Categoria categoriaPropuesta;
  @Enumerated(EnumType.STRING)
  @Column(updatable = false)
  private Urgencia urgenciaPropuesta;
  @Column(updatable = false)
  private String modelo;
  @Column(updatable = false)
  private String versionPrompt;
  @Column(updatable = false)
  private Instant creadaEn;

  // Lo que usa el equipo: empieza igual que la propuesta y el técnico la confirma o la corrige
  @Enumerated(EnumType.STRING)
  private Categoria categoriaFinal;
  @Enumerated(EnumType.STRING)
  private Urgencia urgenciaFinal;
  private String revisadaPor;
  private Instant revisadaEn;

  protected Incidencia() {
  }

  Incidencia(String texto, Clasificacion propuesta, String modelo, String versionPrompt) {
    this.texto = texto;
    this.titulo = propuesta.titulo();
    this.categoriaPropuesta = propuesta.categoria();
    this.urgenciaPropuesta = propuesta.urgencia();
    this.categoriaFinal = propuesta.categoria();
    this.urgenciaFinal = propuesta.urgencia();
    this.modelo = modelo;
    this.versionPrompt = versionPrompt;
    this.creadaEn = Instant.now();
  }

  void revisar(Categoria categoria, Urgencia urgencia, String revisor) {
    this.categoriaFinal = categoria;
    this.urgenciaFinal = urgencia;
    this.revisadaPor = revisor;
    this.revisadaEn = Instant.now();
  }

  Long getId() {
    return id;
  }

  String getTexto() {
    return texto;
  }

  String getTitulo() {
    return titulo;
  }

  Categoria getCategoriaPropuesta() {
    return categoriaPropuesta;
  }

  Urgencia getUrgenciaPropuesta() {
    return urgenciaPropuesta;
  }

  Categoria getCategoriaFinal() {
    return categoriaFinal;
  }

  Urgencia getUrgenciaFinal() {
    return urgenciaFinal;
  }

  String getModelo() {
    return modelo;
  }

  String getVersionPrompt() {
    return versionPrompt;
  }

  Instant getCreadaEn() {
    return creadaEn;
  }

  String getRevisadaPor() {
    return revisadaPor;
  }

  Instant getRevisadaEn() {
    return revisadaEn;
  }
}
