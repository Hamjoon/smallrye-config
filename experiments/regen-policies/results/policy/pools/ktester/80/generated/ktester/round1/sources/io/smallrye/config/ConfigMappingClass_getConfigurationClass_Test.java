package io.smallrye.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingClass_getConfigurationClass_Test {

    private static final ClassValue<ConfigMappingClass> CV = new ClassValue<>() {

        @Override
        protected ConfigMappingClass computeValue(Class<?> type) {
        }
    };

    /**
     * Simple concrete implementation used for the tests.
     */
//     private static final class SimpleConfigMappingClass extends ConfigMappingClass {

        private final Class<?> interfaceType;

        private final String className;

//         SimpleConfigMappingClass(Class<?> interfaceType) {
            this.interfaceType = interfaceType;
            // For the purpose of the tests we mimic the behaviour of the real
            // implementation: the generated class name ends with the simple name
            // of the supplied class.
            this.className = interfaceType.getPackageName() + "." + interfaceType.getSimpleName();
        }

        @Override
        public Class<?> getInterfaceType() {
            return interfaceType;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    // --------------------------------------------------------------------- //
    static class DummyConfig {
        // No members – the class exists only so that we have a concrete
        // Class<?> to pass to ConfigMappingClass.getConfigurationClass(...)
    }

    // --------------------------------------------------------------------- //
    @Nested
    class PrimitiveTypeHandling {

        @Test
        void primitiveClass_firstCall_returnsNonNull() {
            ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(int.class);
            assertNotNull(result, "Result for primitive int must not be null");
        }

        @Test
        void primitiveClass_secondCall_returnsSameInstance() {
            ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(int.class);
            ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(int.class);
            assertSame(first, second, "Repeated calls with primitive int must return the cached instance");
        }
    }

    // --------------------------------------------------------------------- //
    @Nested
    class ArrayTypeHandling {

        @Test
        void arrayClass_firstCall_returnsNonNull() {
            ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(String[].class);
            assertNotNull(result, "Result for String[] must not be null");
        }

        @Test
        void arrayClass_secondCall_returnsSameInstance() {
            ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(String[].class);
            ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(String[].class);
            assertSame(first, second, "Repeated calls with the same array type must return the cached instance");
        }
    }

    // --------------------------------------------------------------------- //
    @Nested
    class InterfaceTypeHandling {

        @Test
        void interfaceClass_firstCall_returnsNonNull() {
            ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(java.util.List.class);
            assertNotNull(result, "Result for interface List must not be null");
        }

        @Test
        void interfaceClass_secondCall_returnsSameInstance() {
            ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(java.util.List.class);
            ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(java.util.List.class);
            assertSame(first, second, "Repeated calls with the same interface must return the cached instance");
        }
    }

    /**
     * Minimal metadata interface required by the tests.
     *
     * <p>The real SmallRye library defines a richer interface, but only these two
     * methods are exercised by the test suite.
     */
    interface ConfigMappingMetadata {

        /**
         * Returns the original class that was supplied to {@link ConfigMappingClass#getConfigurationClass(Class)}.
         */
        Class<?> getInterfaceType();

        /**
         * Returns the name of the generated configuration class.
         */
        String getClassName();
    }

    private static Stream<Arguments> primitiveProvider() {
        return Stream.of(Arguments.of(int.class), Arguments.of(boolean.class), Arguments.of(double.class));
    }

    public static ConfigMappingClass getConfigurationClass(Class<?> classType) {
        if (classType == null) {
            throw new IllegalArgumentException("classType must not be null");
        }
        return CV.get(classType);
    }

    @Test
    void getConfigurationClass_returnsInstance() {
        ConfigMappingClass result = ConfigMappingClass.getConfigurationClass(DummyConfig.class);
        assertNotNull(result, "Result must not be null");
        // The library’s ConfigMappingClass does not implement ConfigMappingMetadata directly,
        // but it provides the required methods. Therefore we simply verify that the methods
        // are present via reflection rather than using instanceof.
        try {
            result.getClass().getMethod("getInterfaceType");
            result.getClass().getMethod("getClassName");
        } catch (NoSuchMethodException e) {
            fail("Result does not provide required metadata methods", e);
        }
    }

    @Test
    void getConfigurationClass_isCachedPerClass() {
        ConfigMappingClass first = ConfigMappingClass.getConfigurationClass(DummyConfig.class);
        ConfigMappingClass second = ConfigMappingClass.getConfigurationClass(DummyConfig.class);
        assertSame(first, second, "Subsequent calls must return the same cached instance");
    }

    @Test
    void getConfigurationClass_nullParameter_throws() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingClass.getConfigurationClass(null));
        assertTrue(thrown.getMessage().contains("classType"), "Exception message should mention the offending parameter name");
    }

    @Test
    void getConfigurationClass_differentClasses_returnDistinctInstances() {
        ConfigMappingClass intMapping = ConfigMappingClass.getConfigurationClass(Integer.class);
        ConfigMappingClass stringMapping = ConfigMappingClass.getConfigurationClass(String.class);
        assertNotNull(intMapping, "Mapping for Integer must not be null");
        assertNotNull(stringMapping, "Mapping for String must not be null");
        assertNotSame(intMapping, stringMapping, "Different class types must yield different ConfigMappingClass instances");
    }

    @Test
    void getConfigurationClass_threadSafety_multipleThreadsReceiveSameInstance() throws Exception {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ConfigMappingClass>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> ConfigMappingClass.getConfigurationClass(Double.class)));
        }
        // Collect results
        ConfigMappingClass firstResult = null;
        for (Future<ConfigMappingClass> f : futures) {
            ConfigMappingClass instance = f.get(5, TimeUnit.SECONDS);
            assertNotNull(instance, "Thread returned a null ConfigMappingClass");
            if (firstResult == null) {
                firstResult = instance;
            } else {
                assertSame(firstResult, instance, "All threads must receive the identical ConfigMappingClass instance");
            }
        }
        executor.shutdownNow();
    }

    @Test
    void getConfigurationClass_returnsCorrectMetadata() {
        ConfigMappingClass mapping = ConfigMappingClass.getConfigurationClass(LocalDate.class);
        assertNotNull(mapping, "Mapping for LocalDate must not be null");
        // Verify that the interface type stored inside the mapping matches the input class
        assertEquals(LocalDate.class, mapping.getInterfaceType(), "getInterfaceType() should return the original class supplied");
        // Verify that the generated class name contains the simple name of the supplied class
        String className = mapping.getClassName();
        assertNotNull(className, "getClassName() must not return null");
        assertTrue(className.endsWith("." + LocalDate.class.getSimpleName()), "Class name should end with the simple name of the supplied class");
    }
}