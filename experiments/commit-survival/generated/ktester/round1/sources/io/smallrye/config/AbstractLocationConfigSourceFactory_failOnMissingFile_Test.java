package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.net.URL;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_failOnMissingFile_Test {

    private static TestFactory factory;

    private static DefaultFactory defaultFactory;

    private static OverrideFalseFactory falseFactory;

    private static OverrideSuperFactory superFactory;

    private static TwoLevelFactory twoLevelFactory;

    /**
     * Concrete implementation used only for testing the protected method.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            // The actual logic is irrelevant for this test; return an empty iterable.
            return Collections.emptyList();
        }

        // The abstract method from AbstractLocationConfigSourceLoader must be implemented.
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not needed for these tests – return null.
            return null;
        }

        // Correct signature: must return a String[].
        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }
    }

    /**
     * Concrete implementation used only for testing the default implementation.
     */
    private static class DefaultFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            // Irrelevant for these tests.
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        // Correct signature.
        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }

        /**
         * Expose the protected method as public for the test.
         */
        public boolean exposeFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Subclass that overrides the method to return {@code false}.
     */
    private static class OverrideFalseFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        // Correct signature.
        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }

        public boolean exposeFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Subclass that overrides the method but delegates to {@code super}.
     */
    private static class OverrideSuperFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            // Explicitly call the super implementation.
            return super.failOnMissingFile();
        }

        // Correct signature.
        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }

        public boolean exposeFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Intermediate abstract class that returns {@code false}.
     */
    private static abstract class IntermediateFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        // Correct signature.
        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }
    }

    /**
     * Concrete subclass that finally returns {@code true}.
     */
    private static class TwoLevelFactory extends IntermediateFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        protected boolean failOnMissingFile() {
            // Override again to return true.
            return true;
        }

        public boolean exposeFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the concrete factories once for the whole test suite.
        factory = new TestFactory();
        defaultFactory = new DefaultFactory();
        falseFactory = new OverrideFalseFactory();
        superFactory = new OverrideSuperFactory();
        twoLevelFactory = new TwoLevelFactory();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references.
        factory = null;
        defaultFactory = null;
        falseFactory = null;
        superFactory = null;
        twoLevelFactory = null;
    }

    @Test
    void failOnMissingFile_shouldReturnTrue() {
        // given – the factory has been instantiated in @BeforeAll
        // when
        boolean result = factory.failOnMissingFile();
        // then
        Assertions.assertTrue(result, "failOnMissingFile() must return true according to the contract");
    }

    @Test
    void failOnMissingFile_defaultImplementation_shouldReturnTrue() {
        // given – a factory that does not override the method
        // when
        boolean result = defaultFactory.exposeFailOnMissingFile();
        // then
        Assertions.assertTrue(result, "Default implementation must return true");
    }

    @Test
    void failOnMissingFile_overriddenToFalse_shouldReturnFalse() {
        // given – a subclass that overrides the method to return false
        // when
        boolean result = falseFactory.exposeFailOnMissingFile();
        // then
        Assertions.assertFalse(result, "Overridden implementation should return false");
    }

    @Test
    void failOnMissingFile_overriddenCallingSuper_shouldReturnTrue() {
        // given – a subclass that overrides the method but delegates to super
        // when
        boolean result = superFactory.exposeFailOnMissingFile();
        // then
        Assertions.assertTrue(result, "Calling super.failOnMissingFile() should return true");
    }

    @Test
    void failOnMissingFile_twoLevelInheritance_mostDerivedReturnsTrue() {
        // given – a two‑level inheritance hierarchy where the most derived class returns true
        // when
        boolean result = twoLevelFactory.exposeFailOnMissingFile();
        // then
        Assertions.assertTrue(result, "Most derived implementation should return true, overriding the intermediate false");
    }
}
