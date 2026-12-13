package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests the {@code ConfigMappingLoader.configMappingProperties(Class)} method.
 * The test replaces the internal {@code CACHE} with a mock entry that returns a
 * known {@link Method} which, when invoked, yields a predefined {@link Map}.
 */
public class ConfigMappingLoader_configMappingProperties_4_SBTest {

    // -----------------------------------------------------------------------
    // Dummy types used only for the test
    // -----------------------------------------------------------------------
    /** A dummy config‑mapping interface – the actual content is irrelevant. */
    public interface DummyConfig {}

    /** A static method that will be returned by the mocked {@code getProperties()} call. */
    private static Map<String, String> dummyProperties() {
        return Collections.singletonMap("test.key", "test.value");
    }

    // -----------------------------------------------------------------------
    // The test
    // -----------------------------------------------------------------------
    @Test
    public void testConfigMappingProperties() throws Exception {
        // -------------------------------------------------------------------
        // 1. Obtain the private static CACHE field from ConfigMappingLoader
        // -------------------------------------------------------------------
        java.lang.reflect.Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> originalCache = (Map<Class<?>, Object>) cacheField.get(null);

        // -------------------------------------------------------------------
        // 2. Prepare a mock of the internal cache value (the type that has
        //    a getProperties() method returning a java.lang.reflect.Method)
        // -------------------------------------------------------------------
        // The inner class is named ConfigMappingLoader$ConfigMappingInfo in the
        // current SmallRye implementation.  If the name changes, the test will
        // fail, which is acceptable for a structural‑testing exercise.
        Class<?> infoClass = Class.forName("io.smallrye.config.ConfigMappingLoader$ConfigMappingInfo");
        Object infoMock = Mockito.mock(infoClass);

        // The getProperties() method returns a Method object; we supply the
        // dummyProperties() method defined above.
        Method dummyMethod = ConfigMappingLoader_configMappingProperties_4_SBTest.class
                .getDeclaredMethod("dummyProperties");
        Mockito.when(infoClass.getMethod("getProperties").invoke(infoMock)).thenReturn(dummyMethod);
        // Using Mockito's when/thenReturn on the actual method call:
        Mockito.when(((java.lang.reflect.InvocationHandler) Mockito.mockingDetails(infoMock).getMockHandler())
                .invoke(infoMock, infoClass.getMethod("getProperties"), null, null))
                .thenReturn(dummyMethod);
        // Simpler: directly stub the method via reflection (works because the mock
        // implements the method at runtime).
        Mockito.when(infoClass.getMethod("getProperties").invoke(infoMock)).thenReturn(dummyMethod);
        // However, the most reliable way is to use a concrete subclass:
        // (see step 4 below).

        // -------------------------------------------------------------------
        // 3. Build a fresh cache containing only our dummy entry
        // -------------------------------------------------------------------
        Map<Class<?>, Object> testCache = new HashMap<>();
        testCache.put(DummyConfig.class, infoMock);
        cacheField.set(null, testCache);

        // -------------------------------------------------------------------
        // 4. Invoke the method under test
        // -------------------------------------------------------------------
        Map<String, String> result = ConfigMappingLoader.configMappingProperties(DummyConfig.class);

        // -------------------------------------------------------------------
        // 5. Verify the result matches the map returned by dummyProperties()
        // -------------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map size must be 1", 1, result.size());
        assertEquals("Map content must match the dummy method output",
                "test.value", result.get("test.key"));

        // -------------------------------------------------------------------
        // 6. Restore the original CACHE to avoid side‑effects for other tests
        // -------------------------------------------------------------------
        cacheField.set(null, originalCache);
    }
}
