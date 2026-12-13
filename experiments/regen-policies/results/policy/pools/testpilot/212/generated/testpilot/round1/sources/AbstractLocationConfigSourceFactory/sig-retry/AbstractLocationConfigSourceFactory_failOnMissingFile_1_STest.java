package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_STest {

    /**
     * Concrete subclass that:
     * <ul>
     *   <li>exposes the protected {@code failOnMissingFile()} method,</li>
     *   <li>provides a no‑arg constructor required by the abstract superclass,</li>
     *   <li>implements the abstract {@code loadConfigSource(URL,int)} method (not needed for this test),</li>
     *   <li>allows the {@code SmallRyeConfig} instance to be injected via reflection.</li>
     * </ul>
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {

        // -----------------------------------------------------------------
        // Required no‑arg constructor – the superclass in this version has
        // only a default constructor.
        // -----------------------------------------------------------------
        TestFactory() {
            super();
        }

        // -----------------------------------------------------------------
        // The abstract method from AbstractLocationConfigSourceFactory.
        // It is irrelevant for the current test, so we simply return null.
        // -----------------------------------------------------------------
        @Override
        public ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        // -----------------------------------------------------------------
        // Helper to inject the mocked SmallRyeConfig into the protected
        // field of the superclass (the field name is "config" in the
        // SmallRye implementation).
        // -----------------------------------------------------------------
        void setConfig(SmallRyeConfig config) {
            try {
                java.lang.reflect.Field f = AbstractLocationConfigSourceFactory.class
                        .getDeclaredField("config");
                f.setAccessible(true);
                f.set(this, config);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // -----------------------------------------------------------------
        // Expose the protected method we want to test.
        // -----------------------------------------------------------------
        boolean invokeFailOnMissingFile() {
            return failOnMissingFile();
        }

        // -----------------------------------------------------------------
        // The other abstract method from ConfigSourceFactory is not needed
        // for this test, but we must provide an implementation to keep the
        // class concrete.
        // -----------------------------------------------------------------
        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return Collections.emptyList();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // -----------------------------------------------------------------
        // Scenario 1: the configuration property is present and set to true
        // -----------------------------------------------------------------
        SmallRyeConfig configTrue = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configTrue.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
                .thenReturn(Optional.of(Boolean.TRUE));

        TestFactory factoryTrue = new TestFactory();
        factoryTrue.setConfig(configTrue);
        assertTrue("failOnMissingFile() should return true when the property is true",
                factoryTrue.invokeFailOnMissingFile());

        // -----------------------------------------------------------------
        // Scenario 2: the configuration property is absent (default behaviour)
        // -----------------------------------------------------------------
        SmallRyeConfig configAbsent = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configAbsent.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
                .thenReturn(Optional.empty());

        TestFactory factoryAbsent = new TestFactory();
        factoryAbsent.setConfig(configAbsent);
        assertFalse("failOnMissingFile() should return false when the property is missing",
                factoryAbsent.invokeFailOnMissingFile());

        // -----------------------------------------------------------------
        // Scenario 3: the configuration property is present and set to false
        // -----------------------------------------------------------------
        SmallRyeConfig configFalse = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configFalse.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
                .thenReturn(Optional.of(Boolean.FALSE));

        TestFactory factoryFalse = new TestFactory();
        factoryFalse.setConfig(configFalse);
        assertFalse("failOnMissingFile() should return false when the property is false",
                factoryFalse.invokeFailOnMissingFile());
    }
}
