package co.edu.compensar.inventario.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Configuracion principal de la aplicacion JAX-RS (Jersey).
 * Define el path base "/api" y registra los paquetes con recursos REST.
 */
@ApplicationPath("/api")
public class ApplicationConfig extends ResourceConfig {

    public ApplicationConfig() {
        // Registrar paquetes con recursos REST
        packages("co.edu.compensar.inventario.resource");
        // Registrar Jackson para JSON
        register(JacksonFeature.class);
        // Registrar el ObjectMapper personalizado (para fechas java.time)
        register(ObjectMapperContextResolver.class);
        // Registrar filtro CORS
        register(CorsFilter.class);
    }

    @Provider
    public static class ObjectMapperContextResolver implements ContextResolver<ObjectMapper> {
        private final ObjectMapper mapper;

        public ObjectMapperContextResolver() {
            this.mapper = new ObjectMapper();
            this.mapper.registerModule(new JavaTimeModule());
            this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        }

        @Override
        public ObjectMapper getContext(Class<?> type) {
            return mapper;
        }
    }
}
