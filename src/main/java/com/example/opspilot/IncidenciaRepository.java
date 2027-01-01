package com.example.opspilot;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
  List<Incidencia> findTop50ByOrderByIdDesc();
}
