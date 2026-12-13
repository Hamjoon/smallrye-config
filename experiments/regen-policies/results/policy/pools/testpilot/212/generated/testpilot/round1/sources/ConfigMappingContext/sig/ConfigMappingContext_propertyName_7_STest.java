package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import java.lang.reflect.Constructor;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingContext_propertyName_7_STest {

    @Test
    public void testPropertyName() throws Exception {
        // Build a ConfigMappingContext with KEBAB_CASE naming and a non‑empty prefix
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class
                .getDeclaredConstructor(ConfigMapping.NamingStrategy.class, String.class, boolean.class);
        ctor.setAccessible(true);
        ConfigMappingContext ctxWithPrefix = ctor.newInstance(ConfigMapping.NamingStrategy.KEBAB_CASE,
                "my.prefix", false);

        Function<String, String> mapperWithPrefix = ctxWithPrefix.propertyName();

        // camelCase method name should be converted to kebab‑case and prefixed
        assertEquals("my.prefix.my-property", mapperWithPrefix.apply("myProperty"));
        // another example
        assertEquals("my.prefix.some-long-value", mapperWithPrefix.apply("someLongValue"));

        // Build a ConfigMappingContext with an empty prefix
        ConfigMappingContext ctxNoPrefix = ctor.newInstance(ConfigMapping.NamingStrategy.KEBAB_CASE,
                "", false);
        Function<String, String> mapperNoPrefix = ctxNoPrefix.propertyName();

        // Without a prefix the result should be just the kebab‑cased name
        assertEquals("another-property", mapperNoPrefix.apply("anotherProperty"));
    }
}
