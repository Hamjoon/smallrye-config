package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_failOnMissingFile_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private AbstractLocationConfigSourceFactory factory;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            // For the purpose of this test the method is irrelevant – return an empty iterable.
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not used in the tests – return null.
            return null;
        }

        @Override
        public String[] getFileExtensions() {
            // No file extensions are needed for these tests.
            return new String[0];
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code false}.
     */
    private static class OverrideFalseFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public boolean failOnMissingFile() {
            return false;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    private static class OverrideTrueFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public boolean failOnMissingFile() {
            return true;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }
    }

    /**
     * Subclass that does NOT override {@code failOnMissingFile()} but carries extra state.
     */
    private static class InheritedFactory extends AbstractLocationConfigSourceFactory {

        private final String extra;

        InheritedFactory(String extra) {
            this.extra = extra;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            return null;
        }

        @Override
        public String[] getFileExtensions() {
            return new String[0];
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factory = new TestFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes the test lifecycle explicit.
        factory = null;
    }

    @Test
    void failOnMissingFile_shouldReturnTrue() {
        // GIVEN – a concrete instance of the abstract factory (created in @BeforeEach)
        // WHEN
        boolean result = factory.failOnMissingFile();
        // THEN
        assertTrue(result, "failOnMissingFile() must return true as per contract");
    }

    @Test
    void failOnMissingFile_overrideToFalse_returnsFalse() {
        // GIVEN
        AbstractLocationConfigSourceFactory overridden = new OverrideFalseFactory();
        // WHEN
        boolean result = overridden.failOnMissingFile();
        // THEN
        assertFalse(result, "Overridden failOnMissingFile() should return false");
    }

    @Test
    void failOnMissingFile_overrideToTrue_returnsTrue() {
        // GIVEN
        AbstractLocationConfigSourceFactory overridden = new OverrideTrueFactory();
        // WHEN
        boolean result = overridden.failOnMissingFile();
        // THEN
        assertTrue(result, "Overridden failOnMissingFile() should return true");
    }

    @Test
    void failOnMissingFile_inheritedImplementation_returnsTrue() {
        // GIVEN – a subclass that adds state but does not override the method
        AbstractLocationConfigSourceFactory inherited = new InheritedFactory("some extra data");
        // WHEN
        boolean result = inherited.failOnMissingFile();
        // THEN
        assertTrue(result, "Inherited implementation should still return true");
    }

    @Test
    void failOnMissingFile_reflectionInvocation_returnsTrue() throws Exception {
        // GIVEN – an anonymous subclass instance (no override)
        AbstractLocationConfigSourceFactory anonymous = new AbstractLocationConfigSourceFactory() {

            @Override
            public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                return null;
            }

            @Override
            public String[] getFileExtensions() {
                return new String[0];
            }
        };
        // Use reflection to obtain the protected method
        Method method = AbstractLocationConfigSourceFactory.class.getDeclaredMethod("failOnMissingFile");
        // bypass protection
        method.setAccessible(true);
        // WHEN – invoke reflectively
        boolean result = (boolean) method.invoke(anonymous);
        // THEN
        assertTrue(result, "Reflectively invoked failOnMissingFile() must return true");
    }
}
