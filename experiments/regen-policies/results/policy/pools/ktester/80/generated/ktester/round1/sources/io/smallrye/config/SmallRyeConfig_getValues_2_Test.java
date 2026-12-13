package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.Collections;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import org.eclipse.microprofile.config.spi.ConfigException;
// import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_2_Test {

    /**
     * Minimal {@link ConfigSource} that holds a single key/value pair.
     */
    static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> props;

        private final String name;

        private KeyValuesConfigSource(String name, Map<String, String> props) {
            this.name = name;
            this.props = props;
        }

        /**
         * Factory method used by the test code – mimics the original helper.
         */
        static ConfigSource config(String key, String value) {
            return new KeyValuesConfigSource("test-" + key, Collections.singletonMap(key, value));
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // low ordinal so that user‑supplied sources win over defaults
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }
    }

    /**
     * Dummy class without a registered converter – used to trigger a missing‑converter error.
     */
    static final class NoConverterKey {
    }

    /**
     * Another dummy class without a registered converter – used for the value side.
     */
    static final class NoConverterValue {
    }

    @Test
    void getValuesMap_success() {
        // Build a config containing two map entries: my.map.key1=1 and my.map.key2=2
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.map.key1", "1"), KeyValuesConfigSource.config("my.map.key2", "2")).build();
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(Integer.valueOf(1), result.get("key1"));
        assertEquals(Integer.valueOf(2), result.get("key2"));
    }

    @Test
    void getValuesMap_missingProperty_throwsNoSuchElementException() {
        // no sources at all
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existing.map", String.class, Integer.class), "Calling getValues on a missing property should throw NoSuchElementException");
    }

    @Test
    void getValuesMap_success_stringString() {
        // Configuration: app.settings.key1=value1, app.settings.key2=value2
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.settings.key1", "value1"), KeyValuesConfigSource.config("app.settings.key2", "value2")).build();
        Map<String, String> result = config.getValues("app.settings", String.class, String.class);
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
    }

    @Test
    void getValuesMap_success_integerString() {
        // Configuration: app.intkeys.1=one, app.intkeys.2=two
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.intkeys.1", "one"), KeyValuesConfigSource.config("app.intkeys.2", "two")).build();
        Map<Integer, String> result = config.getValues("app.intkeys", Integer.class, String.class);
        assertEquals(2, result.size());
        assertEquals("one", result.get(1));
        assertEquals("two", result.get(2));
    }

    @Test
    void getValuesMap_success_stringBoolean() {
        // Configuration: app.features.featureA=true, app.features.featureB=false
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.features.featureA", "true"), KeyValuesConfigSource.config("app.features.featureB", "false")).build();
        Map<String, Boolean> result = config.getValues("app.features", String.class, Boolean.class);
        assertEquals(2, result.size());
        assertTrue(result.get("featureA"));
        assertFalse(result.get("featureB"));
    }

    @Test
    void getValuesMap_success_enumString() {
        // Configuration: app.colors.RED=stop, app.colors.GREEN=go, app.colors.BLUE=calm
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.colors.RED", "stop"), KeyValuesConfigSource.config("app.colors.GREEN", "go"), KeyValuesConfigSource.config("app.colors.BLUE", "calm")).build();
        Map<Color, String> result = config.getValues("app.colors", Color.class, String.class);
        assertEquals(3, result.size());
        assertEquals("stop", result.get(Color.RED));
        assertEquals("go", result.get(Color.GREEN));
        assertEquals("calm", result.get(Color.BLUE));
    }

    @Test
    void getValuesMap_success_stringIntPrimitive() {
        // Configuration: app.primitives.one=1, app.primitives.two=2
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.primitives.one", "1"), KeyValuesConfigSource.config("app.primitives.two", "2")).build();
        // The primitive int type is represented by int.class; SmallRyeConfig internally uses the Integer converter.
        Map<String, Integer> result = config.getValues("app.primitives", String.class, int.class);
        assertEquals(2, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
    }

    @Test
    void getValuesMap_success_emptyWhenNoMatch() {
        // No properties start with the given prefix – should return an empty map, not throw.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, Integer> result = config.getValues("non.existent", String.class, Integer.class);
        assertTrue(result.isEmpty(), "Result map should be empty when no matching properties are present");
    }

    @Test
    void getValuesMap_missingKeyConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.settings.key", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", NoConverterKey.class, String.class), "Missing key converter should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_missingValueConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.settings.key", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", String.class, NoConverterValue.class), "Missing value converter should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_valueConversionFailure_throwsIllegalArgumentException() {
        // Configuration contains a non‑numeric value for an Integer conversion.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.numbers.key1", "notAnInt")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.numbers", String.class, Integer.class), "Value conversion failure should propagate IllegalArgumentException");
    }

    @Test
    void getValuesMap_keyConversionFailure_throwsIllegalArgumentException() {
        // Configuration contains a non‑numeric suffix for an Integer key.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.badkeys.notAnInt", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.badkeys", Integer.class, String.class), "Key conversion failure should propagate IllegalArgumentException");
    }

    @Test
    void getValuesMap_nullName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues(null, String.class, String.class), "Null property name should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_emptyName_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class, String.class), "Empty property name should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_nullKeyClass_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", null, String.class), "Null keyClass should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_nullValueClass_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Cast null to Class<String> so that the compiler picks the (String,Class) overload
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", String.class, (Class<String>) null), "Null valueClass should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_primitiveKeyClassWithoutConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.map", int.class, String.class), "Primitive key types are not supported and should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_arrayKeyClassWithoutConverter_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.map", String[].class, String.class), "Array key types have no converter and should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_duplicateKeysAfterConversion_throwsIllegalArgumentException() {
        // Both suffixes 1 and 01 convert to the same Integer key (1)
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.dupkeys.1", "one"), KeyValuesConfigSource.config("app.dupkeys.01", "two")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.dupkeys", Integer.class, String.class), "Duplicate keys after conversion should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_nullPropertyValue_throwsIllegalArgumentException() {
        // Empty value string results in a null that Integer converter cannot handle.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.nullvalue.key", "")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.nullvalue", String.class, Integer.class), "Null/empty property value should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_invalidBooleanValue_throwsIllegalArgumentException() {
        // Value "notABoolean" cannot be converted to Boolean.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.invalidbools.featureX", "notABoolean")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.invalidbools", String.class, Boolean.class), "Invalid boolean literal should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_invalidIntKeySuffix_throwsIllegalArgumentException() {
        // Suffix "notANumber" cannot be converted to Integer.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.badintkeys.notANumber", "val")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.badintkeys", Integer.class, String.class), "Non‑numeric key suffix for Integer key type should cause IllegalArgumentException");
    }

    @Test
    void getValuesMap_interceptorThrowsConfigException_propagates() {
        // Interceptor that deliberately throws ConfigException for any property under the given prefix.
        ConfigSourceInterceptor throwingInterceptor = (context, name) -> {
            throw new ConfigException("Intercepted failure");
        };
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.intercepted.key", "value")).withInterceptors(// directly pass the interceptor
        throwingInterceptor).build();
        assertThrows(ConfigException.class, () -> config.getValues("app.intercepted", String.class, String.class), "Interceptor‑thrown ConfigException should propagate");
    }
}