package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_STest {

    /**
     * Concrete subclass that exposes the protected {@code failOnMissingFile()} method.
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        TestFactory(SmallRyeConfig config) {
            super(config);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            // Not needed for this test
            return Collections.emptyList();
        }

        boolean invokeFailOnMissingFile() {
            return failOnMissingFile();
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

        TestFactory factoryTrue = new TestFactory(configTrue);
        assertTrue("failOnMissingFile() should return true when the property is true",
                factoryTrue.invokeFailOnMissingFile());

        // -----------------------------------------------------------------
        // Scenario 2: the configuration property is absent (default behaviour)
        // -----------------------------------------------------------------
        SmallRyeConfig configAbsent = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configAbsent.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
                .thenReturn(Optional.empty());

        TestFactory factoryAbsent = new TestFactory(configAbsent);
        assertFalse("failOnMissingFile() should return false when the property is missing",
                factoryAbsent.invokeFailOnMissingFile());

        // -----------------------------------------------------------------
        // Scenario 3: the configuration property is present and set to false
        // -----------------------------------------------------------------
        SmallRyeConfig configFalse = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configFalse.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
                .thenReturn(Optional.of(Boolean.FALSE));

        TestFactory factoryFalse = new TestFactory(configFalse);
        assertFalse("failOnMissingFile() should return false when the property is false",
                factoryFalse.invokeFailOnMissingFile());
    }
}
