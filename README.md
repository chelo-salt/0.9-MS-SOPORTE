# 🛠️ ms-soporte | Sistema de Gestión de Incidentes y Postventa Municipal

Este microservicio actúa como el **módulo de atención al vecino y soporte perimetral** dentro del ecosistema deportivo. Su objetivo es canalizar reportes de infraestructura defectuosa o solicitudes especiales, asegurando el ciclo de vida del incidente y gatillando alertas de actualización remota.

---

## 🛠️ Stack Tecnológico Core
* **Lenguaje:** Java 21 LTS
* **Framework:** Spring Boot 4.0.6
* **Gestor de Dependencias:** Maven
* **Persistencia:** Spring Data JPA / Hibernate 7.x
* **Base de Datos:** MySQL (Puerto de red 3307 gestionado vía Docker)
* **Librerías Adicionales:** Spring Boot Starter Validation, Spring Reactive Web (WebClient), Lombok

---

## 📂 Árbol de Directorios (Simetría ms-pagos)
```text
ms-soporte/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── cl/
│   │   │       └── municipalidad/
│   │   │           └── soporte/
│   │   │               ├── client/
│   │   │               │   └── NotificacionesClient.java
│   │   │               ├── config/
│   │   │               │   └── WebClientConfig.java
│   │   │               ├── controller/
│   │   │               │   └── TicketController.java
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   │   ├── DtoActualizarTicketRequest.java
│   │   │               │   │   └── DtoCrearTicketRequest.java
│   │   │               │   └── response/
│   │   │               │       └── DtoTicketResponse.java
│   │   │               ├── exception/
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               ├── model/
│   │   │               │   └── TicketModel.java
│   │   │               ├── repository/
│   │   │               │   └── TicketRepository.java
│   │   │               ├── security/
│   │   │               │   ├── JwtAuthenticationFilter.java
│   │   │               │   └── SecurityConfig.java
│   │   │               ├── service/
│   │   │               │   └── TicketService.java
│   │   │               └── SoporteApplication.java
│   │   └── resources/
│   │       └── application.properties
└── pom.xml
```
🚀 Integración y Comunicación del Sistema
1. Abrir un Ticket de Soporte
```
URL: POST http://localhost:8085/api/v1/soporte/tickets
```
JSON Request:
```
JSON
{
    "idUsuario": 10,
    "idCancha": 3,
    "tipoIncidente": "Iluminacion",
    "descripcion": "El foco del sector norte parpadea constantemente y no permite jugar de noche."
}
```
2. Cerrar o Resolver un Incidente
```
URL: PUT http://localhost:8085/api/v1/soporte/tickets/1/resolver
```
JSON Request:
```
JSON
{
    "nuevoEstado": "RESUELTO",
    "comentariosAdmin": "Se realizó el reemplazo del foco LED defectuoso por personal técnico municipal."
}
```
