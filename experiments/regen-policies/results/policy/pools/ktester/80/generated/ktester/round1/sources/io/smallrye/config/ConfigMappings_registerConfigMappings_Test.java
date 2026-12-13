package io.smallrye.config;

import static io.smallrye.config.ConfigMappings.registerConfigMappings;
import static io.smallrye.config.ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix;
import static java.util.Collections.emptySet;
import static java.util.Collections.singleton;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import org.eclipse.microprofile.config.inject.ConfigMapping;
// import org.eclipse.microprofile.config.spi.ConfigValidationException;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_registerConfigMappings_Test {

    @Mock
    SmallRyeConfig // simple mock – no behaviour required
    mockConfig;

    @Mock
    ConfigMappings.ConfigClassWithPrefix // placeholder for a mapping class
    mockConfigClass;

    static final class Version {

        final int major;

        final String description;

        Version(int major, String description) {
            this.major = major;
            this.description = description;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Version))
                return false;
            Version v = (Version) o;
            return major == v.major && description.equals(v.description);
        }

        @Override
        public int hashCode() {
            return 31 * major + description.hashCode();
        }

        @Override
        public String toString() {
            return "Version{" + "major=" + major + ", description='" + description + '\'' + '}';
        }
    }

    static class VersionConverter implements Converter<Version> {

        @Override
        public Version convert(String value) {
            // value format: "<major>.<description>"
            int dot = value.indexOf('.');
            int major = Integer.parseInt(value.substring(0, dot));
            String desc = value.substring(dot + 1);
            return new Version(major, desc);
        }
    }

    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();

        Map<Integer, String> reasons();

        Map<String, Version> versions();

        Map<String, Integer> numbers();
    }

    /**
     * Very small {@link ConfigSource} implementation that holds the supplied key/value pairs.
     * This mimics the behaviour of the original test utilities.
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Iterable<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void registerMapping_successful() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", "server.reasons.200", "OK", "server.reasons.201", "Created", "server.versions.v1", "1.The version 1.2.3", "server.versions.v2", "2.The version 2.0.0", "server.numbers.one", "1", "server.numbers.two", "2", "server.numbers.three", "3")).withConverter(Version.class, 100, new VersionConverter()).build();
        // exercise the method under test
        registerConfigMappings(config, singleton(configClassWithPrefix(Server.class, "server")));
        // verify mapping results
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
    void registerMapping_withEmptySetDoesNothing() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.key", "value")).build();
        // Should not throw and should not register anything
        registerConfigMappings(config, emptySet());
        // No mapping for a non‑existent class, ensure getConfigMapping returns null
        assertNull(config.getConfigMapping(Server.class));
    }

    @Test
    void registerMapping_validationFails() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withConverter(Version.class, 100, new VersionConverter()).withSources(config("server.host", "localhost", "server.port", "8080", // unmapped property – should trigger validation error
        "server.unmapped", "boom")).build();
        ConfigValidationException exception = assertThrows(ConfigValidationException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Server.class, "server"))));
        // The exception message should contain the unmapped key (implementation detail not required,
        // but we assert that a message is present to guarantee the exception is not empty)
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("server.unmapped"));
    }

    @Test
    void emptyConfigClasses_skipsMapping_andReturnsSilently() throws ConfigValidationException {
        // No exception must be thrown and the method must simply return.
        // Because mapConfiguration is private we cannot verify the call count,
        // but the contract states that it must NOT be invoked for an empty set.
        registerConfigMappings(mockConfig, emptySet());
    }

    @Test
    void nonEmptyConfigClasses_invokesMapping_andReturnsSilently() throws ConfigValidationException {
        // The method should call the internal mapping logic and return without
        // throwing.  If an exception is thrown the test will fail.
        Set<ConfigMappings.ConfigClassWithPrefix> set = Collections.singleton(mockConfigClass);
        registerConfigMappings(mockConfig, set);
        // No further verification possible without accessing the private method.
    }

    @Test
    void mapConfigurationThrowsConfigValidationException_propagates() {
        // Build a real SmallRyeConfig that will cause validation to fail.
        // This reproduces the behaviour of the original test suite.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("server.host", "localhost", "server.port", "8080", // unmapped property – triggers validation error
        "server.unmapped", "boom")).withConverter(Version.class, 100, new VersionConverter()).build();
        ConfigValidationException exception = assertThrows(ConfigValidationException.class, () -> registerConfigMappings(config, singleton(configClassWithPrefix(Server.class, "server"))));
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("server.unmapped"));
    }

    @Test
    void mapConfigurationThrowsUncheckedException_propagates() {
        // Using an illegal (null) prefix causes an IllegalStateException in the current SmallRyeConfig implementation.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.prefix", "value")).build();
        // The ConfigClassWithPrefix we pass has a null prefix – this will cause
        // the internal logic to hit an IllegalStateException.
        ConfigMappings.ConfigClassWithPrefix broken = configClassWithPrefix(Server.class, null);
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> registerConfigMappings(config, singleton(broken)));
        assertNotNull(ise.getMessage());
    }

    @Test
    void nullConfig_nonEmptyConfigClasses_throwsNullPointerException() {
        Set<ConfigMappings.ConfigClassWithPrefix> set = Collections.singleton(mockConfigClass);
        assertThrows(NullPointerException.class, () -> registerConfigMappings(null, set));
    }

    @Test
    void nullConfig_emptyConfigClasses_returnsSilently() throws ConfigValidationException {
        // Guard short‑circuits before the null config is dereferenced.
        registerConfigMappings(null, emptySet());
    }

    @Test
    void nullConfigClasses_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> registerConfigMappings(mockConfig, null));
    }

    @Test
    void configClassesContainsNullElement_throwsNullPointerException() {
        // The set is non‑empty, so the guard passes and the null element is
        // eventually dereferenced inside mapConfiguration, leading to NPE.
        Set<ConfigMappings.ConfigClassWithPrefix> set = Set.of((ConfigMappings.ConfigClassWithPrefix) null);
        assertThrows(NullPointerException.class, () -> registerConfigMappings(mockConfig, set));
    }
}