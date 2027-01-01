package com.example.opspilot;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
class ClasificacionFallidaException extends RuntimeException {
  ClasificacionFallidaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
