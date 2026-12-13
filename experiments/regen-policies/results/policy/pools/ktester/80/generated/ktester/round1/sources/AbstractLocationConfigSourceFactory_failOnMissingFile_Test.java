package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.net.URL;

@ExtendWith(MockitoExtension.class)
class AbstractLocationConfigSourceFactory_failOnMissingFile_Test {

    private TestFactory factory;

    /**
     * Concrete implementation used only for testing the protected method.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            // The actual logic is irrelevant for this test – we just need a concrete class.
            return Collections.emptyList();
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Dummy implementation – not used in these tests.
            return null;
        }

        @Override
        public String[] getFileExtensions() {
            // No file extensions are needed for the tests.
            return new String[0];
        }
    }

    private static class OverrideFalseFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected boolean failOnMissingFile() {
            return false;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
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

    private static class OverrideTrueFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected boolean failOnMissingFile() {
            return true;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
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

    private static class FieldDrivenFactory extends AbstractLocationConfigSourceFactory {

        // mutable field that decides the return value
        boolean fail = true;

        @Override
        protected boolean failOnMissingFile() {
            return fail;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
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

    private static class SuperCallingFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected boolean failOnMissingFile() {
            // delegate to the super implementation
            return super.failOnMissingFile();
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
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
        // Create a fresh instance for each test to avoid state leakage.
        factory = new TestFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance reference.
        factory = null;
    }

    @Test
    void failOnMissingFile_shouldReturnTrue() {
        // given – the factory instance is already created in @BeforeEach
        // when
        boolean result = factory.failOnMissingFile();
        // then
        assertTrue(result, "failOnMissingFile() must return true according to its contract");
    }

    @Test
    void inheritedImplementation_withoutOverride_returnsTrue() {
        // given – an anonymous subclass that does not override failOnMissingFile()
        AbstractLocationConfigSourceFactory anonymous = new AbstractLocationConfigSourceFactory() {

            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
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
        // when
        boolean result = anonymous.failOnMissingFile();
        // then
        assertTrue(result, "Inherited implementation should still return true");
    }

    @Test
    void reflectionInvokeProtectedMethod_returnsTrue() throws Exception {
        // given
        Method m = AbstractLocationConfigSourceFactory.class.getDeclaredMethod("failOnMissingFile");
        m.setAccessible(true);
        // when
        boolean result = (boolean) m.invoke(factory);
        // then
        assertTrue(result, "Reflective call must return true for the default implementation");
    }

    @Test
    void overriddenImplementation_returnsFalse() {
        // given
        OverrideFalseFactory f = new OverrideFalseFactory();
        // when
        boolean result = f.failOnMissingFile();
        // then
        assertFalse(result, "Overridden method should return false");
    }

    @Test
    void overriddenImplementation_explicitTrue_returnsTrue() {
        // given
        OverrideTrueFactory f = new OverrideTrueFactory();
        // when
        boolean result = f.failOnMissingFile();
        // then
        assertTrue(result, "Explicitly overridden method should return true");
    }

    @Test
    void fieldDrivenOverride_setToFalse_returnsFalse() {
        // given
        FieldDrivenFactory f = new FieldDrivenFactory();
        // change the internal state
        f.fail = false;
        // when
        boolean result = f.failOnMissingFile();
        // then
        assertFalse(result, "When the field is false, the method should return false");
    }

    @Test
    void fieldDrivenOverride_setToTrue_returnsTrue() {
        // given
        FieldDrivenFactory f = new FieldDrivenFactory();
        // ensure true
        f.fail = true;
        // when
        boolean result = f.failOnMissingFile();
        // then
        assertTrue(result, "When the field is true, the method should return true");
    }

    @Test
    void reflectionOnOverriddenMethod_returnsFalse() throws Exception {
        // given
        OverrideFalseFactory f = new OverrideFalseFactory();
        Method m = OverrideFalseFactory.class.getDeclaredMethod("failOnMissingFile");
        m.setAccessible(true);
        // when
        boolean result = (boolean) m.invoke(f);
        // then
        assertFalse(result, "Reflective call on overridden method should return false");
    }

    @Test
    void superMethodInvocation_returnsTrue() {
        // given
        SuperCallingFactory f = new SuperCallingFactory();
        // when
        boolean result = f.failOnMissingFile();
        // then
        assertTrue(result, "Calling super.failOnMissingFile() should return true");
    }
}
