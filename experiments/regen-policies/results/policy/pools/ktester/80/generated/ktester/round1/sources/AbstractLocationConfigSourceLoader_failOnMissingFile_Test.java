package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_failOnMissingFile_Test {

    /**
     * Concrete implementation that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class OverriddenLoader extends DefaultLoader {

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    /**
     * Minimal concrete implementation used for the default‑behavior test.
     */
    static class DefaultLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Public wrapper that delegates to the protected method.
         */
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(final java.net.URL url, final int ordinal) {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class OverriddenTrueLoader extends DefaultLoader {

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    /**
     * Subclass that overrides {@code failOnMissingFile()} to return {@code false}
     *  explicitly (i.e. an explicit override that mimics the default).
     */
    static class OverriddenFalseLoader extends DefaultLoader {

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }
    }

    /**
     * Simple holder for a reflection test case.
     */
    private static class ReflectionTestCase {

        final String description;

        final AbstractLocationConfigSourceLoader loader;

        final boolean expected;

        ReflectionTestCase(String description, AbstractLocationConfigSourceLoader loader, boolean expected) {
            this.description = description;
            this.loader = loader;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Helper that uses reflection to invoke the protected {@code failOnMissingFile()}
     * method on any {@link AbstractLocationConfigSourceLoader} instance.
     *
     * @param loader the concrete loader instance
     * @return the boolean result of the protected method
     */
    private static boolean invokeFailOnMissingFileViaReflection(AbstractLocationConfigSourceLoader loader) {
        try {
            Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("failOnMissingFile");
            method.setAccessible(true);
            return (boolean) method.invoke(loader);
        } catch (Exception e) {
            throw new AssertionError("Reflection invocation failed", e);
        }
    }

    /**
     * Data provider for the reflection‑based parameterized test.
     */
    private static Stream<ReflectionTestCase> reflectionTestCases() {
        return Stream.of(new ReflectionTestCase("DefaultLoader (no override)", new DefaultLoader(), false), new ReflectionTestCase("OverriddenTrueLoader (override to true)", new OverriddenTrueLoader(), true));
    }

    @Test
    @DisplayName("Default implementation should NOT fail on missing file")
    void defaultFailOnMissingFileIsFalse() {
        DefaultLoader loader = new DefaultLoader();
        assertFalse(loader.isFailOnMissingFile(), "The default implementation of failOnMissingFile() should return false");
    }

    @Test
    @DisplayName("Overridden implementation should fail on missing file")
    void overriddenFailOnMissingFileIsTrue() {
        OverriddenLoader loader = new OverriddenLoader();
        assertTrue(loader.isFailOnMissingFile(), "When overridden, failOnMissingFile() should return true");
    }

    @Test
    @DisplayName("Overridden implementation should fail on missing file (true)")
    void overriddenTrueFailOnMissingFileIsTrue() {
        OverriddenTrueLoader loader = new OverriddenTrueLoader();
        assertTrue(loader.isFailOnMissingFile(), "When overridden to true, failOnMissingFile() should return true");
    }

    @Test
    @DisplayName("Explicitly overridden to false should still return false")
    void overriddenFalseFailOnMissingFileIsFalse() {
        OverriddenFalseLoader loader = new OverriddenFalseLoader();
        assertFalse(loader.isFailOnMissingFile(), "An explicit override returning false must behave like the default");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reflectionTestCases")
    @DisplayName("Reflection invocation of failOnMissingFile()")
    void failOnMissingFileViaReflection(ReflectionTestCase tc) {
        boolean actual = invokeFailOnMissingFileViaReflection(tc.loader);
        assertEquals(tc.expected, actual, "Reflection call should return the same value as the concrete implementation");
    }
}