Tercera entrega de proyecto de aula POO
Profesora: Taidy Marrugo

Integrantes del Equipo
-Emily Iglesias
-Nicoll Machado
-Fernando Marrugo
-Andrés Olmos

Descripcion del sistema
El sistema modela el flujo de una sala de urgencias donde los pacientes ingresan, pasan 
por un proceso de triaje donde el personal de enfermeria debe registrar sus signos vitales y
y los sintomas para clasificar el nivel de urgencia, ya sea rojo, amarillo o verde, y los cambios
en sus registros se actualizan en la historia clinica y en el segimiento de cada enfermero.

Nuestro enfoque de concurrencia en el triaje se debe a que basicamente este es el nucleo de las
salas de urgencias. Es paralelizable porque cada enfermero atiende a un paciente distinto y los
triajes son independientes entre si por lo que deben ejecutarse de forma simultanea sin ningun error
y estos son criticos para el flujo, se deben priorizar los pacientes dependiendo de los resultados de
estos triajes.

Requisitos de la Tercera Entrega Implementados
*Ligadura estática y dinámica: Sobrecarga y sobrescritura de métodos con comportamiento polimórfico mediante clases del dominio (`Persona`, `Empleado`, `Paciente`, `Medico`, `Enfermero`, `SistemaUrgencias`, etc.)

*Interfaces y herencia múltiple:  (`ConvertirACsv`, `GeneradorFicha`, `Identificable`)

*Manejo de excepciones: Uso de `try-catch` (y `finally` cuando corresponda), lanzamiento con `throw` y excepciones personalizadas (`ArchivosSistema`, `ConsultaException`, `DatosDuplicadosException`, `DatosInvalidosException`, `PacienteNoEncontradoException`)
  
*Manejo de archivos: Lectura y escritura con `GestorArchivos` sobre `consultas.csv`, `pacientes.csv` y `triajes.csv`

*Funcionalidad integral: Integración del sistema desde `ProyectoDeAula.java` con los paquetes `modelo`, `utilidades`, `excepciones` e `interfaces`


Manejo de recursos y errores en concurrencia:
*Cada hilo opera sobre su respectivo paciente (`HistoriaClinica`) y enfermero (lista de triajes asociada), 
evitando colisiones innecesarias sobre el mismo objeto.
* Se gestiona `InterruptedException` tanto en `run()` (restaurando el estado de interrupción con `Thread.currentThread().interrupt()`) como en `join()` dentro de `try-catch` para evitar mas que todo estados o triajes incompletos


