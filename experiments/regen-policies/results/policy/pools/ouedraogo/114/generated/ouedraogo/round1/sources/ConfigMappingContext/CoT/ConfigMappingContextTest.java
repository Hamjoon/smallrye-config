package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    private SmallRyeConfig configMock;
    private ConfigMappingContext context;

    @Before
    public void setUp() {
        configMock = Mockito.mock(SmallRyeConfig.class);
        // The constructor of ConfigMappingContext will call matchPropertiesWithEnv which iterates over
        // configMock.getConfigSources(EnvConfigSource.class).  We return an empty list to keep the logic simple.
        Mockito.when(configMock.getConfigSources(Mockito.any(Class.class))).thenReturn(Collections.emptyList());

        // Use an empty roots map – the constructor will not try to build any root objects.
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        context = new ConfigMappingContext(configMock, emptyRoots);
    }

    /*** 1. List of public methods ***/
    // The following public methods are present in ConfigMappingContext:
    //  - <T> T constructGroup(Class<T> interfaceType)
    //  - <T> ObjectCreator<T> constructObject(String path)
    //  - <T> Converter<T> getConverterInstance(Class<? extends Converter<? extends T>> converterType)
    //  - NamingStrategy applyNamingStrategy(NamingStrategy namingStrategy)
    //  - String applyRootPath(String rootPath)
    //  - StringBuilder applyNameBuilder(String rootPath)
    //  - StringBuilder getNameBuilder()
    //  - void reportProblem(RuntimeException problem)
    //  - List<Problem> getProblems()
    //  - Map<Class<?>, Map<String, ConfigMappingObject>> getRootsMap()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testApplyNamingStrategy_WithNonNull() {
        NamingStrategy result = context.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertEquals(NamingStrategy.VERBATIM, result);
    }

    @Test
    public void testApplyNamingStrategy_WithNullWhenNotSet() {
        // Reset context to a fresh one where namingStrategy is not yet defined
        ConfigMappingContext fresh = new ConfigMappingContext(configMock, Collections.emptyMap());
        NamingStrategy result = fresh.applyNamingStrategy(null);
        // Default is KEBAB_CASE as per implementation
        assertEquals(NamingStrategy.KEBAB_CASE, result);
    }

    @Test
    public void testApplyNamingStrategy_WithNullWhenAlreadySet() {
        context.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        NamingStrategy result = context.applyNamingStrategy(null);
        // Should keep the previously set strategy
        assertEquals(NamingStrategy.SNAKE_CASE, result);
    }

    @Test
    public void testApplyRootPath() {
        String root = "my.root";
        String returned = context.applyRootPath(root);
        assertEquals(root, returned);
    }

    @Test
    public void testApplyNameBuilderAndGetNameBuilder() {
        String root = "initial.root";
        context.applyNameBuilder(root);
        StringBuilder sb = context.getNameBuilder();
        assertEquals(root, sb.toString());

        // Apply a second root – the builder should be replaced, not appended
        String newRoot = "new.root";
        context.applyNameBuilder(newRoot);
        assertEquals(newRoot, context.getNameBuilder().toString());
    }

    @Test
    public void testReportProblemAndGetProblems() {
        RuntimeException ex = new IllegalArgumentException("bad");
        context.reportProblem(ex);
        List<Problem> problems = context.getProblems();
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(), containsString("bad"));
    }

    @Test
    public void testConstructObjectReturnsObjectCreator() {
        ObjectCreator<String> creator = context.constructObject("some.path");
        assertNotNull(creator);
    }

    @Test
    public void testGetRootsMapInitiallyEmpty() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertTrue(rootsMap.isEmpty());
    }

    /*** 3. Edge‑case & exception handling tests ***/

    // Helper converter classes for exception scenarios
    public static class InstantiationFailConverter implements Converter<String> {
        public InstantiationFailConverter() throws InstantiationException {
            throw new InstantiationException("cannot instantiate");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static abstract class AbstractConverter implements Converter<String> {
        // No constructor – attempting to instantiate will cause InstantiationException
        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class IllegalAccessConverter implements Converter<String> {
        private IllegalAccessConverter() { /* private constructor */ }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class NoDefaultConstructorConverter implements Converter<String> {
        public NoDefaultConstructorConverter(String dummy) { }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class InvocationTargetExceptionConverter implements Converter<String> {
        public InvocationTargetExceptionConverter() throws Exception {
            throw new Exception("wrapped checked");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test(expected = InstantiationError.class)
    public void testGetConverterInstance_InstantiationException() {
        // The constructor throws InstantiationException – the code translates it to InstantiationError
        context.getConverterInstance(InstantiationFailConverter.class);
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstance_IllegalAccessException() {
        // Private constructor -> IllegalAccessException -> IllegalAccessError
        context.getConverterInstance(IllegalAccessConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstance_NoSuchMethodException() {
        // No no‑arg constructor -> NoSuchMethodException -> NoSuchMethodError
        context.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    @Test
    public void testGetConverterInstance_InvocationTargetException_Runtime() {
        // Constructor throws a RuntimeException; should be re‑thrown as that RuntimeException
        try {
            context.getConverterInstance(RuntimeExceptionThrowingConverter.class);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertEquals("runtime from ctor", e.getMessage());
        }
    }

    @Test
    public void testGetConverterInstance_InvocationTargetException_Error() {
        // Constructor throws an Error; should be re‑thrown as that Error
        try {
            context.getConverterInstance(ErrorThrowingConverter.class);
            fail("Expected Error");
        } catch (Error e) {
            assertEquals("error from ctor", e.getMessage());
        }
    }

    @Test
    public void testGetConverterInstance_InvocationTargetException_Checked() {
        // Constructor throws a checked exception; should be wrapped in UndeclaredThrowableException
        try {
            context.getConverterInstance(InvocationTargetExceptionConverter.class);
            fail("Expected UndeclaredThrowableException");
        } catch (UndeclaredThrowableException e) {
            assertTrue(e.getCause() instanceof Exception);
            assertEquals("wrapped checked", e.getCause().getMessage());
        }
    }

    // Runtime‑exception‑throwing converter for the test above
    public static class RuntimeExceptionThrowingConverter implements Converter<String> {
        public RuntimeExceptionThrowingConverter() {
            throw new RuntimeException("runtime from ctor");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    public static class ErrorThrowingConverter implements Converter<String> {
        public ErrorThrowingConverter() {
            throw new Error("error from ctor");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @Test
    public void testGetConverterInstance_CachesInstance() {
        Converter<String> first = context.getConverterInstance(SimpleStringConverter.class);
        Converter<String> second = context.getConverterInstance(SimpleStringConverter.class);
        assertSame("Subsequent calls must return the cached instance", first, second);
    }

    public static class SimpleStringConverter implements Converter<String> {
        public SimpleStringConverter() {}
        @Override
        public String convert(String value) { return value; }
    }

    /*** 4. constructGroup interaction with ConfigMappingLoader ***/
    @Test
    public void testConstructGroup_UsesConfigMappingLoader() {
        // Mock the static ConfigMappingLoader method
        try (MockedStatic<ConfigMappingLoader> mocked = Mockito.mockStatic(ConfigMappingLoader.class)) {
            DummyMappingObject dummy = new DummyMappingObject();
            mocked.when(() -> ConfigMappingLoader.configMappingObject(Mockito.eq(DummyInterface.class), Mockito.any()))
                  .thenReturn(dummy);

            DummyInterface result = context.constructGroup(DummyInterface.class);
            assertSame(dummy, result);
        }
    }

    // Minimal interface and implementation to act as a mapping object
    public interface DummyInterface extends ConfigMappingObject {}
    public static class DummyMappingObject implements DummyInterface {}

    /*** 5. verify that applyNamingStrategy default is KEBAB_CASE ***/
    @Test
    public void testDefaultNamingStrategyIsKebabCase() {
        ConfigMappingContext fresh = new ConfigMappingContext(configMock, Collections.emptyMap());
        assertEquals(NamingStrategy.KEBAB_CASE, fresh.applyNamingStrategy(null));
    }
}
