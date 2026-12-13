package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.net.URL;
import java.lang.reflect.Method;

class AbstractLocationConfigSourceLoader_failOnMissingFile_Test {

    /**
     * Concrete test implementation that overrides {@code failOnMissingFile()} to return {@code true}.
     */
    static class OverriddenLoader extends DefaultLoader {

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }
    }

    /**
     * Concrete test implementation that does not override {@code failOnMissingFile()}.
     */
    static class DefaultLoader extends AbstractLocationConfigSourceLoader {

        @Override
        protected String[] getFileExtensions() {
            // Not relevant for this test
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not relevant for this test
            return null;
        }

        /**
         * Expose the protected method for direct testing.
         */
        public boolean publicFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /**
     * Subclass that returns a flag supplied via constructor.
     */
    static class FlaggedLoader extends DefaultLoader {

        private final boolean flag;

        FlaggedLoader(boolean flag) {
            this.flag = flag;
        }

        @Override
        protected boolean failOnMissingFile() {
            return flag;
        }
    }

    /**
     * Subclass that overrides the method but delegates to {@code super}.
     */
    static class DelegatingLoader extends DefaultLoader {

        @Override
        protected boolean failOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    @Test
    @DisplayName("Default implementation of failOnMissingFile() returns false")
    void testDefaultFailOnMissingFileReturnsFalse() {
        // GIVEN
        DefaultLoader loader = new DefaultLoader();
        // WHEN
        boolean result = loader.publicFailOnMissingFile();
        // THEN
        assertFalse(result, "The default failOnMissingFile() should return false");
    }

    @Test
    @DisplayName("Overridden implementation of failOnMissingFile() returns true")
    void testOverriddenFailOnMissingFileReturnsTrue() {
        // GIVEN
        OverriddenLoader loader = new OverriddenLoader();
        // WHEN
        boolean result = loader.publicFailOnMissingFile();
        // THEN
        assertTrue(result, "An overridden failOnMissingFile() should return true");
    }

    @Test
    @DisplayName("Reflection access to failOnMissingFile() on default loader")
    void testReflectionAccessDefaultLoader() throws Exception {
        // GIVEN
        DefaultLoader loader = new DefaultLoader();
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("failOnMissingFile");
        method.setAccessible(true);
        // WHEN
        boolean result = (boolean) method.invoke(loader);
        // THEN
        assertFalse(result, "Reflective call on default implementation should return false");
    }

    @Test
    @DisplayName("Anonymous subclass default behaviour (no override)")
    void testAnonymousSubclassDefaultBehaviour() throws Exception {
        // GIVEN: anonymous subclass that does not override failOnMissingFile()
        AbstractLocationConfigSourceLoader anonymous = new AbstractLocationConfigSourceLoader() {

            @Override
            protected String[] getFileExtensions() {
                return new String[0];
            }

            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                return null;
            }
        };
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("failOnMissingFile");
        method.setAccessible(true);
        // WHEN
        boolean result = (boolean) method.invoke(anonymous);
        // THEN
        assertFalse(result, "Anonymous subclass should inherit default false value");
    }

    @Test
    @DisplayName("Conditional override – true branch")
    void testConditionalOverrideTrue() {
        // GIVEN
        FlaggedLoader loader = new FlaggedLoader(true);
        // WHEN
        boolean result = loader.publicFailOnMissingFile();
        // THEN
        assertTrue(result, "FlaggedLoader with flag=true should return true");
    }

    @Test
    @DisplayName("Conditional override – false branch")
    void testConditionalOverrideFalse() {
        // GIVEN
        FlaggedLoader loader = new FlaggedLoader(false);
        // WHEN
        boolean result = loader.publicFailOnMissingFile();
        // THEN
        assertFalse(result, "FlaggedLoader with flag=false should return false");
    }

    @Test
    @DisplayName("Override that delegates to super returns default false")
    void testOverrideDelegatesToSuper() {
        // GIVEN
        DelegatingLoader loader = new DelegatingLoader();
        // WHEN
        boolean result = loader.publicFailOnMissingFile();
        // THEN
        assertFalse(result, "DelegatingLoader should forward to super and return false");
    }

    @Test
    @DisplayName("Reflection on overridden method returns true")
    void testReflectionOnOverriddenMethod() throws Exception {
        // GIVEN
        OverriddenLoader loader = new OverriddenLoader();
        Method method = AbstractLocationConfigSourceLoader.class.getDeclaredMethod("failOnMissingFile");
        method.setAccessible(true);
        // WHEN
        boolean result = (boolean) method.invoke(loader);
        // THEN
        assertTrue(result, "Reflective call on overridden implementation should return true");
    }
}
