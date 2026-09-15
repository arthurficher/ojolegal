# Getting Started - OjoLegal

## Requisitos Previos

### 1. Instalar Ollama
Descarga e instala Ollama desde [https://ollama.com/download](https://ollama.com/download)

### 2. Descargar los Modelos Locales
Ejecuta estos comandos en tu terminal (Windows PowerShell o CMD):

```bash
# Modelo LLM para analisis de contratos (3.2B parametros - recomendado para tu NPU)
ollama pull llama3.2

# Modelo de embeddings para vectorizacion (dimension: 768)
ollama pull nomic-embed-text
```

**Alternativas de modelos LLM** (segun tu hardware):
- `llama3.2:1b` - Mas rapido, menos preciso (1B parametros)
- `mistral` - Balanceado (7B parametros)
- `phi3` - Optimizado para NPUs Intel (3.8B parametros)

### 3. Verificar que Ollama esta ejecutandose
```bash
# Verifica el servicio (deberia responder con lista de modelos)
curl http://localhost:11434/api/tags
```

## Compilar y Ejecutar

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar la aplicacion
mvn spring-boot:run
```

La aplicacion estara disponible en `http://localhost:8080`

---

### Reference Documentation
For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.1.0/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.1.0/maven-plugin/build-image.html)
* [Ollama](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html)
* [PDF Document Reader](https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html#_pdf_page)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.


