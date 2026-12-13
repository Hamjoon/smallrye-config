package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverValidator_10_SBTest {

    /**
     * A simple {@link ConfigValidator} implementation used only for the test.
     */
    public static class DummyValidator implements ConfigValidator {
        @Override
        public void validate(Config config) {
            // no‑op
        }
    }

    @Test
    public void testDiscoverValidator() throws Exception {
        // -------------------------------------------------
        // 1.  When a validator is present via ServiceLoader
        // -------------------------------------------------
        Path servicesDir = Files.createTempDirectory("services");
        Path metaInf = Files.createDirectories(servicesDir.resolve("META-INF/services"));
        Path serviceFile = metaInf.resolve(ConfigValidator.class.getName());

        // write the fully‑qualified name of the dummy validator (the binary name uses $ for nested classes)
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
            out.println(DummyValidator.class.getName());
        }

        // a class loader that can see the temporary META‑INF/services directory
        URLClassLoader withValidatorCl = new URLClassLoader(new URL[] { servicesDir.toUri().toURL() },
                Thread.currentThread().getContextClassLoader());

        SmallRyeConfigBuilder builderWithValidator = new SmallRyeConfigBuilder()
                .withClassLoader(withValidatorCl);

        ConfigValidator discovered = builderWithValidator.discoverValidator();

        assertNotNull("Validator should be discovered", discovered);
        assertTrue("Discovered validator must be an instance of DummyValidator",
                discovered instanceof DummyValidator);

        // -------------------------------------------------
        // 2.  When no validator is provided
        // -------------------------------------------------
        // a class loader that does NOT contain any META‑INF/services entry
        URLClassLoader emptyCl = new URLClassLoader(new URL[0],
                Thread.currentThread().getContextClassLoader());

        SmallRyeConfigBuilder builderWithoutValidator = new SmallRyeConfigBuilder()
                .withClassLoader(emptyCl);

        ConfigValidator discoveredEmpty = builderWithoutValidator.discoverValidator();

        assertNotNull("Result must never be null", discoveredEmpty);
        assertSame("When no validator is found, EMPTY should be returned",
                ConfigValidator.EMPTY, discoveredEmpty);
    }
}
