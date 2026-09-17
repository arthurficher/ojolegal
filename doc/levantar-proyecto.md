# OjoLegal — Levantar entorno (cheatsheet)

Guia rapida para Ollama, backend Spring Boot y frontend Angular en Windows (PowerShell).

Estado actual: API REST completa + MVP Angular (upload PDF + consulta RAG).

---

## 1. Ollama (obligatorio para IA local)

La app espera Ollama en `http://localhost:11434`.

Modelos en `application.properties`:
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

### Comprobar que esta activo

En Windows, Ollama suele correr en segundo plano. No hace falta `ollama serve` si ya responde:

```powershell
curl.exe http://localhost:11434/api/tags
ollama list
ollama ps
```

Si `ollama serve` dice que el puerto `11434` ya esta en uso, **Ollama ya esta activo**.

```powershell
ollama stop llama3.2        # liberar RAM
ollama stop nomic-embed-text
```

---

## 2. Requisitos

- Java 21
- Maven wrapper (`mvnw.cmd`) o Maven
- Node.js LTS + npm (frontend)
- Ollama con los modelos de arriba

```powershell
java -version
node -v
npm -v
```

---

## 3. Modos de arranque: local vs lan

Hay dos modos de configuracion (sin cambiar la logica de negocio):

| Modo | Uso | Quien accede |
|------|-----|--------------|
| **local** (por defecto) | Desarrollo en la notebook | Solo `localhost` |
| **lan** | Notebook como servidor en el WiFi de casa | Otros dispositivos en la misma red |

Ollama **siempre** queda en la notebook (`localhost:11434`); no se expone a la LAN.

**Avisos (modo lan):** sin autenticacion (solo red de confianza); el indice vectorial es en memoria y se comparte entre quienes usen esa instancia; si reinicias el backend hay que volver a subir el PDF.

---

## 4. Backend (Spring Boot)

Desde `c:\projects\ojolegal`:

```powershell
.\mvnw.cmd clean install
```

### Modo local (por defecto)

```powershell
.\mvnw.cmd spring-boot:run
```

API: `http://localhost:8080`  
Info: `GET http://localhost:8080/`  
CORS: `http://localhost:4200`

### Modo lan

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=lan"
```

CORS: patrones de IPs privadas en puerto `4200` (ver `application-lan.properties`).  
Permite el firewall de Windows (red privada) para los puertos **8080** y **4200**.

---

## 5. Frontend (Angular)

En otra terminal:

```powershell
cd c:\projects\ojolegal\frontend
npm install
```

### Modo local (por defecto)

```powershell
npm start
# o: npm run start:local
```

UI: `http://localhost:4200`  
API base: `http://localhost:8080/api/v1` (`environment.ts`)

### Modo lan

```powershell
npm run start:lan
```

El front escucha en `0.0.0.0:4200` y la API usa el hostname de la pagina (IP de la notebook).

1. En la notebook, obtén la IP WiFi:

```powershell
ipconfig
```

Busca la IPv4 del adaptador Wi-Fi (p. ej. `192.168.1.42`).

2. Desde otro dispositivo en la **misma WiFi**, abre:

`http://<IP-notebook>:4200`

### Checklist de prueba manual

1. Ollama responde en `:11434` (solo en la notebook)
2. Backend en `:8080` (con o sin perfil `lan` segun el modo)
3. Front en `:4200` (`npm start` o `npm run start:lan`)
4. Subir un PDF (max 10MB) → ver `documentId` y chunks
5. Preguntar por una clausula → esperar (puede tardar 1–2 min en CPU)
6. Ver respuesta + fuentes

Si reinicias el backend, vuelve a subir el PDF (indice en memoria).

---

## 6. Orden tipico al sentarte a trabajar

### Local

1. Verificar Ollama: `curl.exe http://localhost:11434/api/tags`
2. Backend: `.\mvnw.cmd spring-boot:run`
3. Frontend: `cd frontend; npm start`
4. Abrir `http://localhost:4200`

### Lan (misma WiFi)

1. Verificar Ollama en la notebook
2. Backend: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=lan"`
3. Frontend: `cd frontend; npm run start:lan`
4. Firewall: permitir 4200 y 8080 en red privada
5. Abrir `http://<IP-notebook>:4200` desde otro dispositivo

---

## 7. Problemas frecuentes

| Sintoma | Que revisar |
|--------|-------------|
| Conexion rechazada a `:11434` | Abrir app Ollama |
| Modelo no encontrado | `ollama pull llama3.2` / `nomic-embed-text` |
| Timeout en consulta | Normal en CPU; el front espera hasta 300s |
| CORS en el navegador | Local: origen `localhost:4200`. Lan: perfil `lan` activo y front con `start:lan` |
| Otro dispositivo no carga la UI | Misma WiFi, IP correcta, `start:lan`, firewall 4200/8080 |
| Puerto 8080/4200 ocupado | Cerrar el proceso previo |
| “No hay documento en sesion” | Subir PDF otra vez tras reiniciar backend |
| `node` no reconocido | Instalar Node LTS y abrir terminal nueva |

---

## Referencia de config

Backend: `src/main/resources/application.properties` (base / local)

- `spring.ai.ollama.base-url=http://localhost:11434`
- `spring.ai.ollama.chat.model=llama3.2`
- `spring.ai.ollama.embedding.model=nomic-embed-text`
- `ojolegal.cors.allowed-origins=http://localhost:4200`
- Upload PDF max: `10MB`

Backend lan: `src/main/resources/application-lan.properties`

- `ojolegal.cors.allowed-origin-patterns` (IPs privadas `:4200` + localhost)

Frontend local: `frontend/src/environments/environment.ts`

- `apiBaseUrl=http://localhost:8080/api/v1`
- `queryTimeoutMs=300000`

Frontend lan: `frontend/src/environments/environment.lan.ts`

- `apiBaseUrl=http://<hostname-de-la-pagina>:8080/api/v1`
