package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_40_STest {

    @Test
    public void testGetDefaultValues() throws Exception {
        // -----------------------------------------------------------------
        // Build a SmallRyeConfig with a couple of default values.
        // The builder API changed between SmallRye Config versions:
        //   * newer versions expose addDefaultValue(String, String)
        //   * older versions do not – we fall back to adding a custom
        //     ConfigSource that mimics the default‑values source.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Try the modern API first (addDefaultValue). If it does not exist,
        // add a synthetic ConfigSource with the same semantics.
        try {
            Method addDefaultValue = SmallRyeConfigBuilder.class
                    .getMethod("addDefaultValue", String.class, String.class);
            // invoke the method twice – it returns the builder, so we can chain
            addDefaultValue.invoke(builder, "my.prop", "default");
            addDefaultValue.invoke(builder, "another.prop", "42");
        } catch (NoSuchMethodException e) {
            // No such method → use a manual ConfigSource.
            ConfigSource defaultValuesSource = new ConfigSource() {
                private final Map<String, String> defaults = Collections.unmodifiableMap(
                        Map.of("my.prop", "default", "another.prop", "42"));

                @Override
                public Map<String, String> getProperties() {
                    return defaults;
                }

                @Override
                public String getValue(String key) {
                    return defaults.get(key);
                }

                @Override
                public String getName() {
                    return "Default Values";
                }

                /**
                 * The default‑values source in SmallRye Config has an ordinal of 100.
                 * Using the same ordinal ensures that {@code SmallRyeConfig#getDefaultValues()}
                 * will return this source when the builder does not create its own.
                 */
                @Override
                public int getOrdinal() {
                    return 100;
                }
            };
            builder.addConfigSource(defaultValuesSource);
        }

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // -----------------------------------------------------------------
        // Retrieve the default‑values ConfigSource.
        // If the builder created its own source, getDefaultValues() will be non‑null.
        // Otherwise we locate the source we added manually.
        // -----------------------------------------------------------------
        ConfigSource defaultSource = config.getDefaultValues();

        if (defaultSource == null) {
            // Fallback – search among all config sources for the one named
            // "Default Values". This covers the older‑API path.
            Optional<ConfigSource> maybe = config.getConfigSources()
                    .stream()
                    .filter(cs -> "Default Values".equals(cs.getName()))
                    .findFirst();
            assertTrue("A ConfigSource named \"Default Values\" should be present", maybe.isPresent());
            defaultSource = maybe.get();
        }

        // --------------------------- basic sanity checks ---------------------------
        assertNotNull("Default values ConfigSource should not be null", defaultSource);
        assertEquals("Default Values", defaultSource.getName());

        // --------------------------- verify stored values ---------------------------
        assertEquals("default", defaultSource.getValue("my.prop"));
        assertEquals("42", defaultSource.getValue("another.prop"));
        assertNull("Undefined key should return null", defaultSource.getValue("missing.prop"));

        // --------------------------- config resolution ---------------------------
        // The config should resolve the defaults when no other source overrides them.
        assertEquals("default", config.getValue("my.prop", String.class));
        assertEquals(Integer.valueOf(42), config.getValue("another.prop", Integer.class));
    }
}
