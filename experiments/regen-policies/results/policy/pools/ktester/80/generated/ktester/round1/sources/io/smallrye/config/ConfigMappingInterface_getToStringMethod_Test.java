package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getToStringMethod_Test {

    private static Constructor<ConfigMappingInterface> ctor;

    /**
     * Dummy interface used only as a placeholder for the constructor argument.
     */
    interface DummyConfig {
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the package‑private constructor via reflection and make it accessible.
        ctor = ConfigMappingInterface.class.getDeclaredConstructor(Class.class, ConfigMappingInterface[].class, Property[].class);
        ctor.setAccessible(true);
    }

    /**
     * Verifies that when a {@link Property} marked as the to‑string method is supplied,
     * {@link ConfigMappingInterface#getToStringMethod()} returns that exact instance.
     */
    @Test
    void getToStringMethod_returnsProvidedToStringProperty() {
        // Mock a ToStringMethod that also behaves as a Property and reports itself as the to‑string method
        ToStringMethod toStringMethodMock = mock(ToStringMethod.class);
        when(toStringMethodMock.isToStringMethod()).thenReturn(true);
        // Another ordinary property that is *not* the to‑string method
        Property otherProperty = mock(Property.class);
        when(otherProperty.isToStringMethod()).thenReturn(false);
        // Construct the ConfigMappingInterface with the above properties
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { otherProperty, toStringMethodMock });
        // The getter should return the mock we supplied
        assertSame(toStringMethodMock, mapping.getToStringMethod(), "The toStringMethod returned by getToStringMethod() should be the one supplied in the constructor");
    }

    /**
     * Verifies that when no {@link Property} is marked as the to‑string method,
     * {@link ConfigMappingInterface#getToStringMethod()} falls back to {@link ToStringMethod#NONE}.
     */
    @Test
    void getToStringMethod_returnsNoneWhenNoToStringPropertyProvided() {
        // Property that is not a to‑string method
        Property prop = mock(Property.class);
        when(prop.isToStringMethod()).thenReturn(false);
        // Construct the ConfigMappingInterface without any to‑string property
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { prop });
        // The getter should return the constant NONE
        assertSame(ToStringMethod.NONE, mapping.getToStringMethod(), "When no toString property is supplied the mapping should use ToStringMethod.NONE");
    }

    /**
     * Null ToStringMethod – create an instance via reflection, force the
     * {@code toStringMethod} field to {@code null}, and verify the getter returns {@code null}.
     */
    @Test
    void getToStringMethod_returnsNullWhenFieldIsNull() throws Exception {
        // Construct a minimal instance (no properties, no super‑types)
        ConfigMappingInterface mapping = ctor.newInstance(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Use reflection to set the private field to null
        Field f = ConfigMappingInterface.class.getDeclaredField("toStringMethod");
        f.setAccessible(true);
        f.set(mapping, null);
        // The getter should now return null
        assertNull(mapping.getToStringMethod(), "When the internal toStringMethod field is null, getToStringMethod() must return null");
    }

    /**
     * Non‑null ToStringMethod – inject a concrete {@link ToStringMethod}
     * implementation and verify the getter returns the same instance.
     */
    @Test
    void getToStringMethod_returnsSuppliedConcreteImplementation() throws Exception {
        // Use the existing NONE instance as the concrete implementation.
        // ToStringMethod.NONE already implements Property, so we can pass it directly.
        ToStringMethod concrete = ToStringMethod.NONE;
        ConfigMappingInterface mapping = ctor.newInstance(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { concrete });
        // Verify that the getter returns exactly the instance we injected.
        assertSame(concrete, mapping.getToStringMethod(), "The getter must return the exact ToStringMethod instance supplied during construction");
    }

    /**
     * ToStringMethod Identity – ensure repeated calls return the same object reference.
     */
    @Test
    void getToStringMethod_identityIsPreservedAcrossCalls() throws Exception {
        // Mock ToStringMethod (which also implements Property)
        ToStringMethod mockMethod = mock(ToStringMethod.class);
        when(mockMethod.isToStringMethod()).thenReturn(true);
        ConfigMappingInterface mapping = ctor.newInstance(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { mockMethod });
        // First call
        ToStringMethod first = mapping.getToStringMethod();
        // Second call
        ToStringMethod second = mapping.getToStringMethod();
        // Identity check
        assertSame(first, second, "Multiple invocations of getToStringMethod() must return the same object (reference equality)");
        // Additionally verify identity hash codes are equal
        assertEquals(System.identityHashCode(first), System.identityHashCode(second), "Identity hash codes should match for the returned instances");
    }

    /**
     * Concurrent Access – multiple threads call {@code getToStringMethod()} concurrently.
     * All threads must receive the same instance and no exception should be thrown.
     */
    @Test
    void getToStringMethod_concurrentAccessReturnsSameInstance() throws Exception {
        // Use the NONE instance as the concrete ToStringMethod implementation.
        ToStringMethod impl = ToStringMethod.NONE;
        ConfigMappingInterface mapping = ctor.newInstance(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { impl });
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ToStringMethod>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(mapping::getToStringMethod));
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // Verify every result is the same instance
        ToStringMethod expected = mapping.getToStringMethod();
        for (Future<ToStringMethod> f : futures) {
            assertSame(expected, f.get(), "All concurrent calls must return the identical ToStringMethod instance");
        }
    }

    /**
     * Getter Does Not Alter Internal State – repeated calls must never change the stored value.
     */
    @Test
    void getToStringMethod_multipleCallsDoNotAlterState() throws Exception {
        // Use the NONE instance as the concrete implementation.
        ToStringMethod impl = ToStringMethod.NONE;
        ConfigMappingInterface mapping = ctor.newInstance(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[] { impl });
        // Call the getter many times
        for (int i = 0; i < 20; i++) {
            assertSame(impl, mapping.getToStringMethod(), "Getter must consistently return the original instance on iteration " + i);
        }
    }
}
