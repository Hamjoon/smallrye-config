package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.net.URL;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceLoader_failOnMissingFile_Test {

    /**
     * Instance that uses the default implementation (returns false).
     */
    private TestLoader defaultLoader;

    /**
     * Instance that overrides the method to return true.
     */
    private TestLoader overridingLoader;

    private ExplicitFalseLoader explicitFalseLoader;

    private ExplicitTrueLoader explicitTrueLoader;

    private FlagBasedLoader flagTrueLoader;

    private FlagBasedLoader flagFalseLoader;

    /**
     * Minimal concrete implementation used for the tests.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final boolean failOnMissing;

        TestLoader(boolean failOnMissing) {
            this.failOnMissing = failOnMissing;
        }

        /**
         * Expose the protected method for verification.
         */
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected boolean failOnMissingFile() {
            // honour the flag supplied by the test
            return failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            // No specific extensions required for these tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in the current tests – return a dummy ConfigSource
            return new ConfigSource() {

                @Override
                public String getName() {
                    return "dummy";
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public java.util.Set<String> getPropertyNames() {
                    return java.util.Collections.emptySet();
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }
            };
        }
    }

    /**
     * Minimal subclass that does **not** override {@code failOnMissingFile()}.
     * Used to verify the base implementation returns {@code false}.
     */
    static class DefaultLoader extends AbstractLocationConfigSourceLoader {

        /**
         * Expose the protected method for the test.
         */
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return dummyConfigSource(ordinal);
        }
    }

    /**
     * Subclass that explicitly overrides {@code failOnMissingFile()} to return {@code false}.
     */
    static class ExplicitFalseLoader extends AbstractLocationConfigSourceLoader {

        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return dummyConfigSource(ordinal);
        }
    }

    /**
     * Subclass that explicitly overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class ExplicitTrueLoader extends AbstractLocationConfigSourceLoader {

        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return dummyConfigSource(ordinal);
        }
    }

    /**
     * Configurable subclass – the return value of {@code failOnMissingFile()}
     * is driven by a constructor flag. This class is already present in the
     * original scaffold; it is retained and reused for the flag‑based tests.
     */
    static class FlagBasedLoader extends AbstractLocationConfigSourceLoader {

        private final boolean failOnMissing;

        FlagBasedLoader(boolean failOnMissing) {
            this.failOnMissing = failOnMissing;
        }

        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected boolean failOnMissingFile() {
            return failOnMissing;
        }

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            return dummyConfigSource(ordinal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default implementation (no override) – should return false
        // <-- initialise default loader
//         defaultLoader = new DefaultLoader();
        // overridden implementation that returns true
        overridingLoader = new TestLoader(true);
        explicitFalseLoader = new ExplicitFalseLoader();
        explicitTrueLoader = new ExplicitTrueLoader();
        flagTrueLoader = new FlagBasedLoader(true);
        flagFalseLoader = new FlagBasedLoader(false);
    }

    /**
     * Helper method that creates a minimal {@link ConfigSource} implementation.
     */
    private static ConfigSource dummyConfigSource(final int ordinal) {
        return new ConfigSource() {

            @Override
            public String getName() {
                return "dummy";
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return java.util.Collections.emptySet();
            }

            @Override
            public int getOrdinal() {
                return ordinal;
            }
        };
    }

    @Test
    @DisplayName("Default implementation AbstractLocationConfigSourceLoader_failOnMissingFile_TestfailOnMissingFile() returns false")
    void testDefaultFailOnMissingFile() {
        assertFalse(defaultLoader.isFailOnMissingFile(), "The base implementation should return false");
    }

    @Test
    @DisplayName("Overridden failOnMissingFile() can return true")
    void testOverriddenFailOnMissingFile() {
        assertTrue(overridingLoader.isFailOnMissingFile(), "The overridden implementation should return true");
    }

    @Test
    @DisplayName("Default implementation returns false")
    void testDefaultImplementation() {
        assertFalse(defaultLoader.isFailOnMissingFile(), "Base class implementation should return false");
    }

    @Test
    @DisplayName("Explicit override returning false")
    void testExplicitFalseOverride() {
        assertFalse(explicitFalseLoader.isFailOnMissingFile(), "Explicit override that returns false should yield false");
    }

    @Test
    @DisplayName("Explicit override returning true")
    void testExplicitTrueOverride() {
        assertTrue(explicitTrueLoader.isFailOnMissingFile(), "Explicit override that returns true should yield true");
    }

    @Test
    @DisplayName("Configurable subclass returns true when flag is true")
    void testFlagBasedTrue() {
        assertTrue(flagTrueLoader.isFailOnMissingFile(), "Flag‑based loader with flag true should return true");
    }

    @Test
    @DisplayName("Configurable subclass returns false when flag is false")
    void testFlagBasedFalse() {
        assertFalse(flagFalseLoader.isFailOnMissingFile(), "Flag‑based loader with flag false should return false");
    }
}