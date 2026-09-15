# OjoLegal — Levantar entorno (cheatsheet)

Guia rapida para recordar como tener Ollama activo y arrancar el proyecto en Windows (PowerShell).

Estado actual: fase temprana (procesamiento de PDF + chunking; sin endpoint REST expuesto aun).

---

## 1. Ollama (obligatorio para IA local)

La app espera Ollama en `http://localhost:11434`.

Modelos configurados en `application.properties`:
- Chat: `llama3.2`
- Embeddings: `nomic-embed-text`

### Instalar (solo la primera vez)

1. Descargar desde [https://ollama.com/download](https://ollama.com/download)
2. Instalar y reiniciar la terminal si hace falta

### Descargar modelos (solo la primera vez)

```powershell
ollama pull llama3.2
ollama pull nomic-embed-text
```

### Tener Ollama activo en la notebook

En Windows, Ollama suele correr como app en segundo plano tras instalarlo.

```powershell
# Arrancar el servidor (si no esta activo)
ollama serve

# Ver modelos instalados
ollama list

# Probar que responde
ollama run llama3.2 "hola"

# Comprobar API HTTP
curl http://localhost:11434/api/tags
```

Si `curl` falla o no hay respuesta: abre la app **Ollama** desde el menu de inicio, o vuelve a ejecutar `ollama serve` en una terminal aparte y dejala abierta.

### Comandos utiles de Ollama

```powershell
ollama list                 # modelos locales
ollama ps                   # modelos cargados en memoria
ollama stop llama3.2        # liberar RAM de un modelo
ollama pull <modelo>        # descargar/actualizar
ollama rm <modelo>          # borrar modelo
```

Alternativas de chat (si cambias hardware o quieres probar):
- `llama3.2:1b` — mas ligero
- `phi3` — buen balance en portatiles
- `mistral` — mas capacidad, mas RAM

Si cambias de modelo, actualiza `spring.ai.ollama.chat.model` en `src/main/resources/application.properties`.

---

## 2. Requisitos del proyecto

- Java 21
- Maven (o usar el wrapper `mvnw.cmd` del repo)
- Ollama en marcha con los modelos de arriba

Comprobar Java:

```powershell
java -version
```

---

## 3. Compilar y levantar OjoLegal

Desde la raiz del repo (`c:\projects\ojolegal`):

```powershell
# Con wrapper (recomendado; no hace falta Maven global)
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run

# O con Maven instalado
mvn clean install
mvn spring-boot:run
```

App por defecto: `http://localhost:8080`

Solo tests:

```powershell
.\mvnw.cmd test
```

---

## 4. Orden tipico al sentarte a trabajar

1. Abrir Ollama / `ollama serve`
2. Verificar: `curl http://localhost:11434/api/tags`
3. Confirmar modelos: `ollama list` (deben aparecer `llama3.2` y `nomic-embed-text`)
4. Levantar la app: `.\mvnw.cmd spring-boot:run`

---

## 5. Problemas frecuentes

| Sintoma | Que revisar |
|--------|-------------|
| Conexion rechazada a `:11434` | Ollama no esta corriendo |
| Modelo no encontrado | `ollama pull llama3.2` / `nomic-embed-text` |
| Puerto 8080 ocupado | Cerrar la otra app o cambiar `server.port` |
| Fallo de Java | Usar JDK 21 (`java -version`) |
| Poca RAM en notebook | Usar `llama3.2:1b` o parar modelos con `ollama stop` |

---

## Referencia de config

Archivo: `src/main/resources/application.properties`

- `spring.ai.ollama.base-url=http://localhost:11434`
- `spring.ai.ollama.chat.model=llama3.2`
- `spring.ai.ollama.embedding.model=nomic-embed-text`
- Upload PDF max: `10MB`
