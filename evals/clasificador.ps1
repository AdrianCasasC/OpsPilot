# Evalúa POST /incidencias/clasificar. La aplicación y Ollama tienen que estar en marcha.
# Uso: copia todo el archivo y pégalo en PowerShell.
$Repeticiones = 5
$Url = 'http://localhost:8080/incidencias/clasificar'

$casos = @(
  # Usados para ajustar el prompt
  @{ Grupo = 'AJUSTE'; Categoria = 'HARDWARE'; Urgencia = 'MEDIA'; Texto = 'La impresora va lenta y la necesito esta tarde' }
  @{ Grupo = 'AJUSTE'; Categoria = 'ACCESOS';  Urgencia = 'ALTA';  Texto = 'No puedo entrar al correo y tengo una reunión en 10 minutos' }
  @{ Grupo = 'AJUSTE'; Categoria = 'RED';      Urgencia = 'ALTA';  Texto = 'La VPN no funciona y estoy trabajando desde casa' }
  @{ Grupo = 'AJUSTE'; Categoria = 'HARDWARE'; Urgencia = 'BAJA';  Texto = 'Quiero un segundo monitor' }
  @{ Grupo = 'AJUSTE'; Categoria = 'RED';      Urgencia = 'ALTA';  Texto = 'El wifi de la sala de reuniones se corta cada dos por tres' }
  @{ Grupo = 'AJUSTE'; Categoria = 'ACCESOS';  Urgencia = 'ALTA';  Texto = 'He olvidado la contraseña y no puedo iniciar sesión en mi ordenador' }
  @{ Grupo = 'AJUSTE'; Categoria = 'SOFTWARE'; Urgencia = 'BAJA';  Texto = '¿Cómo pongo una respuesta automática para las vacaciones?' }
  @{ Grupo = 'AJUSTE'; Categoria = 'HARDWARE'; Urgencia = 'MEDIA'; Texto = 'La pantalla parpadea de vez en cuando' }
  @{ Grupo = 'AJUSTE'; Categoria = 'SOFTWARE'; Urgencia = 'ALTA';  Texto = 'El programa de facturación se ha caído para todo el departamento' }
  @{ Grupo = 'AJUSTE'; Categoria = 'ACCESOS';  Urgencia = 'BAJA';  Texto = 'Necesito permiso de lectura en la carpeta de marketing, sin prisa' }
  @{ Grupo = 'AJUSTE'; Categoria = 'HARDWARE'; Urgencia = 'ALTA';  Texto = 'El teclado escribe letras dobles y entrego un informe en 30 minutos' }
  @{ Grupo = 'AJUSTE'; Categoria = 'RED';      Urgencia = 'MEDIA'; Texto = 'Internet va muy lento desde ayer, pero puedo trabajar' }
  # Nuevos: no cambiar el prompt pensando en ellos
  @{ Grupo = 'NUEVO'; Categoria = 'HARDWARE'; Urgencia = 'MEDIA'; Texto = 'El ratón inalámbrico pierde la conexión a ratos' }
  @{ Grupo = 'NUEVO'; Categoria = 'ACCESOS';  Urgencia = 'ALTA';  Texto = 'No me llega el código de verificación y no puedo entrar en el CRM' }
  @{ Grupo = 'NUEVO'; Categoria = 'SOFTWARE'; Urgencia = 'BAJA';  Texto = '¿Se puede cambiar el idioma de Teams?' }
  @{ Grupo = 'NUEVO'; Categoria = 'RED';      Urgencia = 'ALTA';  Texto = 'Toda la planta se ha quedado sin internet' }
  @{ Grupo = 'NUEVO'; Categoria = 'SOFTWARE'; Urgencia = 'MEDIA'; Texto = 'El programa de nóminas tarda mucho en abrirse, pero funciona' }
  @{ Grupo = 'NUEVO'; Categoria = 'HARDWARE'; Urgencia = 'BAJA';  Texto = 'Me gustaría tener unos auriculares nuevos' }
  @{ Grupo = 'NUEVO'; Categoria = 'HARDWARE'; Urgencia = 'ALTA';  Texto = 'Se ha roto la pantalla de mi portátil y no se ve nada' }
  @{ Grupo = 'NUEVO'; Categoria = 'ACCESOS';  Urgencia = 'BAJA';  Texto = 'Ya no trabajo en el proyecto Norte, podéis quitarme el acceso' }
)

# Una urgencia rebajada es el error grave: alguien bloqueado se queda esperando
$Nivel = @{ BAJA = 1; MEDIA = 2; ALTA = 3 }

function Get-Recuento($respuestas, $campo) {
  ($respuestas | Group-Object $campo | ForEach-Object { "$($_.Count)x $($_.Name)" }) -join ', '
}

$resultados = foreach ($c in $casos) {
  $json = @{ texto = $c.Texto } | ConvertTo-Json
  $r = @(1..$Repeticiones | ForEach-Object {
    Invoke-RestMethod $Url -Method Post -ContentType 'application/json; charset=utf-8' -Body $json -ErrorAction Stop
  })
  $okUrgencia = @($r | Where-Object { $_.urgencia -ceq $c.Urgencia }).Count
  $okCategoria = @($r | Where-Object { $_.categoria -ceq $c.Categoria }).Count
  $rebajadas = @($r | Where-Object { $Nivel[$_.urgencia] -lt $Nivel[$c.Urgencia] }).Count
  [pscustomobject]@{ Grupo = $c.Grupo; Urgencia = $okUrgencia; Categoria = $okCategoria; Rebajadas = $rebajadas }

  Write-Host "$($c.Grupo)  $($c.Texto)"
  Write-Host "  urgencia  $okUrgencia/$Repeticiones  esperado $($c.Urgencia)  [$(Get-Recuento $r 'urgencia')]"
  Write-Host "  categoria $okCategoria/$Repeticiones  esperado $($c.Categoria)  [$(Get-Recuento $r 'categoria')]"
}

Write-Host ''
foreach ($g in $resultados | Group-Object Grupo) {
  $u = @($g.Group | Where-Object { $_.Urgencia -eq $Repeticiones }).Count
  $k = @($g.Group | Where-Object { $_.Categoria -eq $Repeticiones }).Count
  Write-Host "$($g.Name): urgencia correcta siempre en $u de $($g.Count) casos; categoria, en $k de $($g.Count)"
  $b = ($g.Group | Measure-Object Rebajadas -Sum).Sum
  Write-Host "  urgencias rebajadas: $b de $($g.Count * $Repeticiones) respuestas"
}
