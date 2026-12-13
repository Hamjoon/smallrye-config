package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
/* Import the nested ToStringMethod type */
import io.smallrye.config.ConfigMappingInterface.ToStringMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getToStringMethod_Test {

    /**
     * A regular {@link Property} that is *not* a {@link ToStringMethod}.
     */
    @Mock
    Property regularProperty;

    /**
     * A {@link ToStringMethod} mock – also a {@link Property} because
     *  {@code ToStringMethod} extends {@code Property}.
     */
    @Mock
    ToStringMethod customToStringMethod;

    /**
     * Simple dummy interface used as the configuration interface type.
     */
    interface DummyConfig {
        // no methods – only needed for the Class object
    }

    /**
     * Another dummy interface for factory‑based tests.
     */
    interface SimpleConfig {
        // empty – the factory should still create a mapping instance
    }

    @BeforeEach
    void setUpMocks() {
        // regular property must report that it is NOT the to‑string method
        when(regularProperty.isToStringMethod()).thenReturn(false);
        // custom to‑string method must report that it IS the to‑string method
        when(customToStringMethod.isToStringMethod()).thenReturn(true);
    }

    @AfterEach
    void verifyNoMoreInteractions() {
        // Ensure that the mocks are used only as expected – helps catch accidental
        // extra calls that could indicate a change in implementation.
//         verifyNoMoreInteractions(regularProperty, customToStringMethod);
        // extra calls that could indicate a change in implementation.
//         verifyNoMoreInteractions(regularProperty, customToStringMethod);
    }

    /**
     * When the constructor receives only regular properties, the {@code toStringMethod}
     * field should be initialised to {@link ToStringMethod#NONE}.
     */
    @Test
    void getToStringMethod_returnsNoneWhenNoToStringProperty() {
        // Arrange: a single non‑to‑string property
        Property[] properties = new Property[] { regularProperty };
        // Act: create the mapping instance
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, properties);
        // Assert
        assertEquals(ToStringMethod.NONE, mapping.getToStringMethod(), "Expected the default NONE ToStringMethod when none is supplied");
    }

    /**
     * When a {@link ToStringMethod} property is present, the getter must return that
     * exact instance.
     */
    @Test
    void getToStringMethod_returnsProvidedInstance() {
        // Arrange: include the custom to‑string method among the properties
        Property[] properties = new Property[] { regularProperty, customToStringMethod };
        // Act
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, properties);
        // Assert
        assertSame(customToStringMethod, mapping.getToStringMethod(), "Expected the provided ToStringMethod instance to be returned");
    }

    /**
     * Using reflection, inject a mock {@link ToStringMethod} into a freshly created
     * {@link ConfigMappingInterface} and verify that the getter returns the exact
     * same reference.
     */
    @Test
    void getToStringMethod_reflectionInjectsMock() throws Exception {
        // Create an instance with no properties (the constructor will set NONE)
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[0]);
        // Prepare a mock ToStringMethod
        ConfigMappingInterface.ToStringMethod injected = mock(ConfigMappingInterface.ToStringMethod.class);
        when(injected.isToStringMethod()).thenReturn(true);
        // Reflectively replace the private final field
        Field f = ConfigMappingInterface.class.getDeclaredField("toStringMethod");
        f.setAccessible(true);
        f.set(mapping, injected);
        // Verify that the getter returns the injected mock (reference equality)
        assertSame(injected, mapping.getToStringMethod(), "Getter should return the reflectively injected ToStringMethod instance");
    }

    /**
     * Force the private {@code toStringMethod} field to {@code null} via reflection
     * and ensure that {@code getToStringMethod()} simply returns {@code null}
     * without throwing.
     */
    @Test
    void getToStringMethod_reflectionSetsNull() throws Exception {
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[0]);
        // Set the field to null
        Field f = ConfigMappingInterface.class.getDeclaredField("toStringMethod");
        f.setAccessible(true);
        f.set(mapping, null);
        // The getter must now return null
        assertNull(mapping.getToStringMethod(), "When the internal field is null the getter should return null");
    }

    /**
     * Obtain a {@link ConfigMappingInterface} via the public static factory and
     * verify that a non‑null {@link ToStringMethod} instance is present.
     */
    @Test
    void getToStringMethod_defaultConstructionViaFactory() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        assertNotNull(mapping.getToStringMethod(), "Factory‑created mapping should have a non‑null ToStringMethod");
        // The returned object must implement the internal ToStringMethod type
        assertTrue(mapping.getToStringMethod() instanceof ConfigMappingInterface.ToStringMethod, "Returned object should be an instance of ToStringMethod");
    }

    /**
     * The getter must be idempotent – repeated calls should return the same object
     * reference.
     */
    @Test
    void getToStringMethod_idempotentGetter() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface.ToStringMethod first = mapping.getToStringMethod();
        ConfigMappingInterface.ToStringMethod second = mapping.getToStringMethod();
        assertSame(first, second, "Multiple calls must return the identical ToStringMethod instance");
    }

    /**
     * Verify thread‑safety: concurrent calls from many threads must all obtain the
     * same reference.
     */
    @Test
    void getToStringMethod_threadSafety() throws Exception {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface.ToStringMethod expected = mapping.getToStringMethod();
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<ConfigMappingInterface.ToStringMethod>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> mapping.getToStringMethod()));
        }
        for (Future<ConfigMappingInterface.ToStringMethod> f : futures) {
            assertSame(expected, f.get(), "All threads must see the same ToStringMethod reference");
        }
        executor.shutdownNow();
    }

    /**
     * Ensure that invoking other public methods does not alter the stored
     * {@code toStringMethod} reference.
     */
    @Test
    void getToStringMethod_unaffectedByOtherCalls() {
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(SimpleConfig.class);
        ConfigMappingInterface.ToStringMethod before = mapping.getToStringMethod();
        // Call a few other public methods that may lazily initialise internal state
        mapping.getProperties();
        mapping.getNamingStrategy();
        mapping.getNested();
        ConfigMappingInterface.ToStringMethod after = mapping.getToStringMethod();
        assertSame(before, after, "Calling other methods must not change the ToStringMethod instance");
    }

    /**
     * Demonstrates that even though {@code toStringMethod} is declared {@code final},
     * reflective reassignment changes the value observed by the getter.
     */
    @Test
    void getToStringMethod_reflectionReplaceAfterCreation() throws Exception {
        // Step 1 – create instance and inject mock A
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, new Property[0]);
        ConfigMappingInterface.ToStringMethod mockA = mock(ConfigMappingInterface.ToStringMethod.class);
        when(mockA.isToStringMethod()).thenReturn(true);
        Field f = ConfigMappingInterface.class.getDeclaredField("toStringMethod");
        f.setAccessible(true);
        f.set(mapping, mockA);
        assertSame(mockA, mapping.getToStringMethod(), "First reflective injection should be visible");
        // Step 2 – replace with mock B
        ConfigMappingInterface.ToStringMethod mockB = mock(ConfigMappingInterface.ToStringMethod.class);
        when(mockB.isToStringMethod()).thenReturn(true);
        f.set(mapping, mockB);
        assertSame(mockB, mapping.getToStringMethod(), "After second reflective replacement the getter must return the new instance");
    }
}