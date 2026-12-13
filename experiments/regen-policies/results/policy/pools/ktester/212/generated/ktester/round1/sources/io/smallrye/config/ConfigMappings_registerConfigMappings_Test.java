package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.registerConfigMappings;
import static io.smallrye.config.ConfigMappings.ConfigClass.configClass;
import static java.util.Collections.singleton;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.HashSet;
// import org.eclipse.microprofile.config.ConfigMapping;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_registerConfigMappings_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Very small {@link ConfigSource} implementation used only for the unit tests.
     */
    private static class SimpleConfigSource implements ConfigSource {

        private final Map<String, String> props;

        SimpleConfigSource(Map<String, String> props) {
            this.props = Collections.unmodifiableMap(new HashMap<>(props));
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
            return "SimpleTestConfigSource";
        }

        @Override
        public int getOrdinal() {
            // High enough to win over default sources but low enough not to interfere with user‑provided ones.
            return 300;
        }

        @Override
        public Set<String> getPropertyNames() {
            // Return an unmodifiable view to avoid accidental modifications.
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /**
     * Simple POJO used as a value type in the {@link Server} mapping.
     */
    class Version {

        private final int id;

        private final String description;

        Version(int id, String description) {
            this.id = id;
            this.description = description;
        }

        public int id() {
            return id;
        }

        public String description() {
            return description;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Version))
                return false;
            Version version = (Version) o;
            return id == version.id && description.equals(version.description);
        }

        @Override
        public int hashCode() {
            return 31 * id + description.hashCode();
        }

        @Override
        public String toString() {
            return "Version{id=" + id + ", description='" + description + "'}";
        }
    }

    /**
     * Converter that turns a string of the form {@code "<id>.<description>"} into a {@link Version}.
     */
    class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(String value) {
            if (value == null) {
                return null;
            }
            int dot = value.indexOf('.');
            if (dot == -1) {
                throw new IllegalArgumentException("Invalid version format: " + value);
            }
            int id = Integer.parseInt(value.substring(0, dot));
            String description = value.substring(dot + 1);
            return new Version(id, description);
        }
    }

    /**
     * Configuration mapping used by the tests.
     */
    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();

        Map<Integer, String> reasons();

        Map<String, Version> versions();

        Map<String, Integer> numbers();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to guarantee isolation.
        builder = new SmallRyeConfigBuilder().withConverter(Version.class, 100, new VersionConverter());
    }

    /**
     * Creates a simple {@link ConfigSource} from a var‑args list of key/value pairs.
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new SimpleConfigSource(map);
    }

    @Test
    void registerMapping_successful() throws ConfigValidationException {
        // GIVEN – a config source that contains all properties required by the Server mapping
        SmallRyeConfig config = builder.withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).build();
        // WHEN – the mapping registration is performed
        Set<ConfigMappings.ConfigClass> configClasses = singleton(configClass(Server.class, "server"));
        registerConfigMappings(config, configClasses);
        // THEN – the mapping can be retrieved and its values are correctly populated
        Server server = config.getConfigMapping(Server.class);
        assertEquals("localhost", server.host());
        assertEquals(8080, server.port());
        assertEquals(2, server.reasons().size());
        assertEquals("OK", server.reasons().get(200));
        assertEquals("Created", server.reasons().get(201));
        assertEquals(2, server.versions().size());
        assertEquals(new Version(1, "The version 1.2.3"), server.versions().get("v1"));
        assertEquals(new Version(2, "The version 2.0.0"), server.versions().get("v2"));
        assertEquals(3, server.numbers().size());
        assertEquals(1, server.numbers().get("one"));
        assertEquals(2, server.numbers().get("two"));
        assertEquals(3, server.numbers().get("three"));
    }

    @Test
    void registerMapping_emptyConfigClasses_noEffect() throws ConfigValidationException {
        // GIVEN – a config that would be valid if a mapping were supplied
        SmallRyeConfig config = builder.withSources(config("server.host", "localhost", "server.port", "8080")).build();
        // WHEN – we call registerConfigMappings with an empty set
        registerConfigMappings(config, Set.of());
        // THEN – no mapping is registered and attempting to retrieve it yields an empty Optional
        // (SmallRyeConfig provides getConfigMappingOptional for this purpose)
        assertTrue(config.getConfigMappingOptional(Server.class).isEmpty(), "Expected no mapping to be present when registerConfigMappings is called with an empty set");
    }

    @Test
    void registerMapping_validationFails() {
        // GIVEN – a config containing a property that does not belong to any mapping
        SmallRyeConfig config = builder.withSources(config("server.host", "localhost", "server.port", "8080", "server.unmapped", "unmapped")).build();
        // WHEN / THEN – registration throws ConfigValidationException with a meaningful message
        ConfigValidationException exception = assertThrows(ConfigValidationException.class, () -> {
            // Register the mapping – this will trigger validation of the configuration
            registerConfigMappings(config, singleton(configClass(Server.class, "server")));
        });
        assertTrue(exception.getMessage().contains("server.unmapped does not map to any root"), "Exception message should mention the unmapped property");
    }

    @Test
    void registerMapping_nullConfigArgument_withEmptyConfigClasses_returnsSilently() {
        // GIVEN – null config and an empty set of ConfigClass instances
        // (the guard in registerConfigMappings should prevent any dereference)
        Set<ConfigMappings.ConfigClass> empty = Collections.emptySet();
        // WHEN – method is invoked
        // THEN – no exception is thrown
        assertDoesNotThrow(() -> registerConfigMappings(null, empty));
    }

    @Test
    void registerMapping_nullConfigArgument_withNonEmptyConfigClasses_throwsNPE() {
        // GIVEN – null config and a non‑empty set
        Set<ConfigMappings.ConfigClass> configClasses = singleton(configClass(Server.class, "server"));
        // WHEN / THEN – NPE is thrown before any internal call
        NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigMappings(null, configClasses));
        assertNotNull(npe);
    }

    @Test
    void registerMapping_nullConfigClassesArgument_throwsNPE() {
        // GIVEN – a valid config instance but a null Set argument
        SmallRyeConfig config = builder.build();
        // WHEN / THEN – NPE is thrown when registerConfigMappings attempts to call isEmpty()
        NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigMappings(config, null));
        assertNotNull(npe);
    }

    @Test
    void registerMapping_configClassesContainingNullElement_propagatesNPE() {
        // GIVEN – a Set that contains a null ConfigClass element (created without using Set.of to avoid early NPE)
        Set<ConfigMappings.ConfigClass> setWithNull = new HashSet<>();
        setWithNull.add(null);
        SmallRyeConfig config = builder.build();
        // WHEN / THEN – the NPE that originates from mapConfiguration is propagated
        NullPointerException npe = assertThrows(NullPointerException.class, () -> registerConfigMappings(config, setWithNull));
        assertNotNull(npe);
    }
}