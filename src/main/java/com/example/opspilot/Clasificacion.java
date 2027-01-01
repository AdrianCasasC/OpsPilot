package com.example.opspilot;

/** Lo que propone el modelo. De este record sale el esquema JSON que se envía a Ollama. */
record Clasificacion(String titulo, Categoria categoria, Urgencia urgencia) {
}
