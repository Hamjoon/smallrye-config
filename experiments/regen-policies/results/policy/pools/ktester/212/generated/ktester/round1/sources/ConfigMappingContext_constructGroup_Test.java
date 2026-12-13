package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import io.smallrye.config.ConfigMapping.NamingStrategy;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructGroup_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    SmallRyeConfig // constructor dependency
    mockConfig;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder // constructor dependency
    mockBuilder;

    /**
     * The context under test – created as a spy so we can verify internal calls.
     */
    ConfigMappingContext contextSpy;

    /**
     * Mocked static class {@link ConfigMappingLoader}.
     */
    MockedStatic<ConfigMappingLoader> configLoaderMock;

    /**
     * Dummy object that the static loader will return.
     */
    DummyConfig dummyInstance;

    /**
     * Minimal configuration‑mapping interface used only for type information.
     * No methods are required for this test because the actual mapping logic
     * is replaced by a static mock.
     */
    interface DummyConfig {
        // Marker interface – real mapping interfaces would contain getters.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a dummy instance that will be returned by the static loader.
        dummyInstance = mock(DummyConfig.class);
        // Mock the static method ConfigMappingLoader.configMappingObject(...)
        configLoaderMock = mockStatic(ConfigMappingLoader.class);
        configLoaderMock.when(() -> ConfigMappingLoader.configMappingObject(any(Class.class), any(ConfigMappingContext.class))).thenAnswer(invocation -> dummyInstance);
        // Build the context and spy on it to verify internal method calls.
        ConfigMappingContext realContext = new ConfigMappingContext(mockConfig, mockBuilder);
        contextSpy = spy(realContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock.
        if (configLoaderMock != null) {
            configLoaderMock.close();
        }
    }

    /**
     * Sets a private field on {@code contextSpy} using reflection.
     *
     * @param fieldName name of the field
     * @param value     value to set
     */
    private void setPrivateField(String fieldName, Object value) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(contextSpy, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the current value of a private field via reflection.
     *
     * @param fieldName name of the field
     * @return the field value
     */
    private Object getPrivateField(String fieldName) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(contextSpy);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void constructGroup_returnsObjectFromLoader_andAppliesNamingAndBeanStyle() {
        // GIVEN – an interface type that would normally represent a config mapping.
        Class<DummyConfig> iface = DummyConfig.class;
        // WHEN – the method under test is invoked.
        DummyConfig result = contextSpy.constructGroup(iface);
        // THEN – the returned object is exactly the one supplied by the static loader.
        assertSame(dummyInstance, result, "constructGroup should return the object produced by ConfigMappingLoader");
        // AND – the context applied its naming strategy and bean‑style‑getter flag.
        verify(contextSpy, times(1)).applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        verify(contextSpy, times(1)).applyBeanStyleGetters(false);
    }

    @Test
    void constructGroup_customNamingStrategy_isForwarded() {
        // GIVEN – change namingStrategy to SNAKE_CASE via reflection
        setPrivateField("namingStrategy", NamingStrategy.SNAKE_CASE);
        // WHEN
        DummyConfig result = contextSpy.constructGroup(DummyConfig.class);
        // THEN
        assertSame(dummyInstance, result);
        verify(contextSpy).applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        verify(contextSpy).applyBeanStyleGetters(false);
    }

    @Test
    void constructGroup_beanStyleGettersEnabled_isForwarded() {
        // GIVEN – enable beanStyleGetters via reflection
        setPrivateField("beanStyleGetters", true);
        // WHEN
        DummyConfig result = contextSpy.constructGroup(DummyConfig.class);
        // THEN
        assertSame(dummyInstance, result);
        verify(contextSpy).applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        verify(contextSpy).applyBeanStyleGetters(true);
    }

//     @Test
//     void constructGroup_bothFieldsCustomized_areForwarded() {
//         // GIVEN – set both fields to non‑default values
//         setPrivateField("namingStrategy", NamingStrategy.UPPERCASE);
//         setPrivateField("beanStyleGetters", true);
//         // WHEN
//         DummyConfig result = contextSpy.constructGroup(DummyConfig.class);
//         // THEN
//         assertSame(dummyInstance, result);
//         verify(contextSpy).applyNamingStrategy(NamingStrategy.UPPERCASE);
//         verify(contextSpy).applyBeanStyleGetters(true);
//     }

    @Test
    void constructGroup_nullNamingStrategy_isPassedAsNull() {
        // GIVEN – force namingStrategy to null
        setPrivateField("namingStrategy", null);
        // WHEN
        DummyConfig result = contextSpy.constructGroup(DummyConfig.class);
        // THEN
        assertSame(dummyInstance, result);
        verify(contextSpy).applyNamingStrategy(null);
        verify(contextSpy).applyBeanStyleGetters(false);
    }

    @Test
    void constructGroup_ConfigMappingLoaderThrows_exceptionPropagatesAndNoApplyCalls() {
        // GIVEN – static loader throws RuntimeException
        RuntimeException thrown = new RuntimeException("loader failure");
        configLoaderMock.when(() -> ConfigMappingLoader.configMappingObject(any(Class.class), any(ConfigMappingContext.class))).thenThrow(thrown);
        // WHEN / THEN – exception propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextSpy.constructGroup(DummyConfig.class));
        assertSame(thrown, ex, "Exception from ConfigMappingLoader must be propagated");
        // AND – apply* methods must NOT be invoked
        verify(contextSpy, never()).applyNamingStrategy(any());
        verify(contextSpy, never()).applyBeanStyleGetters(anyBoolean());
    }

    @Test
    void constructGroup_nullInterfaceType_throwsNullPointerException() {
        // GIVEN – null argument
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> contextSpy.constructGroup(null), "Passing null as interfaceType should result in NPE");
    }

    @Test
    void constructGroup_loaderReturnsNull_returnsNullAfterApplying() {
        // GIVEN – loader returns null
        configLoaderMock.when(() -> ConfigMappingLoader.configMappingObject(any(Class.class), any(ConfigMappingContext.class))).thenReturn(null);
        // WHEN
        Object result = contextSpy.constructGroup(DummyConfig.class);
        // THEN
        assertNull(result, "When loader returns null, constructGroup must return null");
        verify(contextSpy).applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        verify(contextSpy).applyBeanStyleGetters(false);
    }

    @Test
    void constructGroup_loaderReturnsUnexpectedType_isReturnedUnchanged() {
        // GIVEN – loader returns an Object that does not implement the requested interface
        Object unexpected = new Object();
        configLoaderMock.when(() -> ConfigMappingLoader.configMappingObject(any(Class.class), any(ConfigMappingContext.class))).thenReturn(unexpected);
        // WHEN
        Object result = contextSpy.constructGroup(DummyConfig.class);
        // THEN
        assertSame(unexpected, result, "The exact object from the loader must be returned");
        verify(contextSpy).applyNamingStrategy(NamingStrategy.KEBAB_CASE);
        verify(contextSpy).applyBeanStyleGetters(false);
    }

    @Test
    void constructGroup_namingStrategyFieldRemainsUnchangedAfterCall() {
        // GIVEN – set a custom namingStrategy
        setPrivateField("namingStrategy", NamingStrategy.SNAKE_CASE);
        // WHEN
        contextSpy.constructGroup(DummyConfig.class);
        // THEN – the field still holds the custom value
        Object after = getPrivateField("namingStrategy");
        assertSame(NamingStrategy.SNAKE_CASE, after, "constructGroup must not modify the namingStrategy field");
    }

    @Test
    void constructGroup_beanStyleGettersFieldRemainsUnchangedAfterCall() {
        // GIVEN – enable beanStyleGetters
        setPrivateField("beanStyleGetters", true);
        // WHEN
        contextSpy.constructGroup(DummyConfig.class);
        // THEN – the field still holds true
        Object after = getPrivateField("beanStyleGetters");
        assertEquals(true, after, "constructGroup must not modify the beanStyleGetters field");
    }
}