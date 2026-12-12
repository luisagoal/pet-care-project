# PetCare App · versión Java (POO)

Transcripción a Java del prototipo funcional de PetCare App (Actividad 4): adopción responsable de caninos entre fundaciones y adoptantes, con los roles Administrador, Fundación y Adoptante.

## Requisitos
- JDK 17 o superior (probado con OpenJDK 21).
- No usa librerías externas.

## Compilar y ejecutar
```bash
# Linux / macOS
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out co.petcare.Main

# Windows (PowerShell)
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out co.petcare.Main
```
Los datos se guardan en `petcare.dat`. Bórrelo para volver a los datos de ejemplo.

## Pruebas automatizadas
```bash
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out co.petcare.PruebasPetCare
```
Resultado esperado: 25 casos aprobados, 0 fallidos.

## Cuentas de prueba (contraseña `petcare123`)
| Rol | Correo |
|---|---|
| Adoptante | adoptante@petcare.co |
| Fundación | fundacion@petcare.co |
| Administrador | admin@petcare.co |

## Estructura
```
src/co/petcare/
  Main.java
  modelo/        entidades y enumeraciones
  excepciones/   ErrorApi (códigos HTTP)
  repositorio/   Repositorio<T>, RepositorioMemoria<T>, BaseDatos
  servicio/      lógica de negocio por módulo
  api/           fachada ApiRest, Respuesta<T>, RegistroHttp
  vista/         menús de consola por rol
test/co/petcare/PruebasPetCare.java
```
