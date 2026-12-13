package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_failOnMissingFile_1_STest {

    // Minimal concrete subclass exposing the protected failOnMissingFile() method
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        private final SmallRyeConfig config;

        TestFactory(SmallRyeConfig config) {
            this.config = config;
        }

        @Override
        protected SmallRyeConfig getConfig() {
            return config;
        }

        // Abstract method(s) required by AbstractLocationConfigSourceFactory – stubbed for the test
        @Override
        protected List<ConfigSource> getConfigSources(String location, boolean optional) {
            return Collections.emptyList();
        }
    }

    @Test
    public void testFailOnMissingFile() {
        // Case 1: property is present and true → should return true
        SmallRyeConfig configTrue = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configTrue.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
               .thenReturn(Optional.of(Boolean.TRUE));

        TestFactory factoryTrue = new TestFactory(configTrue);
        assertTrue("failOnMissingFile() should return true when the config property is true",
                factoryTrue.failOnMissingFile());

        // Case 2: property is absent → should fall back to false
        SmallRyeConfig configAbsent = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(configAbsent.getOptionalValue("smallrye.config.fail-on-missing-file", Boolean.class))
               .thenReturn(Optional.empty());

        TestFactory factoryAbsent = new TestFactory(configAbsent);
        assertFalse("failOnMissingFile() should return false when the config property is missing",
                factoryAbsent.failOnMissingFile());
    }
}
