package io.smallrye.config;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.NoSuchElementException;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructGroup_Test {

    /**
     * The underlying configuration source (not used directly in the tests).
     */
    private final SmallRyeConfig config;

    /**
     * Roots that may be used by the mapping process (not used directly in the tests).
     */
    private final Map<String, String> roots;

    /**
     * Current naming strategy – may be {@code null} initially.
     */
    private ConfigMapping.NamingStrategy namingStrategy;

    /**
     * Simple configuration mapping interface used only for the test.
     */
    interface MyConfig {

        String foo();
    }

    // -----------------------------------------------------------------------
    interface MyConfigGroup {

        String foo();
    }

    interface EmptyConfigGroup {

        String bar();
    }

    interface FaultyConfigGroup {
    }

    interface DifferentStrategyGroup {
    }

    interface ValidConfigGroup {
    }

    interface NullMappingGroup {
    }

    interface SameStrategyGroup {
    }

    interface NewStrategyGroup {
    }

    interface TypedConfigGroup {

        String value();
    }

    interface IllegalArgumentConfigGroup {
    }

    interface MissingElementConfigGroup {
    }

    interface InvocationTargetConfigGroup {
    }

    interface MismatchConfigGroup {
    }

    // -----------------------------------------------------------------------
    private static ConfigMapping.NamingStrategy getNamingStrategy(ConfigMappingContext ctx) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
            f.setAccessible(true);
            return (ConfigMapping.NamingStrategy) f.get(ctx);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static void setNamingStrategy(ConfigMappingContext ctx, ConfigMapping.NamingStrategy ns) {
        try {
            Field f = ConfigMappingContext.class.getDeclaredField("namingStrategy");
            f.setAccessible(true);
            f.set(ctx, ns);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Apply a naming strategy to the context. The default implementation simply
     * returns the supplied strategy unchanged. Sub‑classes or generated code may
     * override this to provide a concrete strategy.
     *
     * @param ns the current naming strategy (may be {@code null})
     * @return the (potentially new) naming strategy
     */
    public ConfigMapping.NamingStrategy applyNamingStrategy(ConfigMapping.NamingStrategy ns) {
        // Default behaviour – identity. Tests replace this method with a spy,
        // so the real implementation is irrelevant for the test outcomes.
        return ns;
    }

    /**
     * Construct a configuration‑mapping group.
     *
     * @param <T>        the type of the mapping interface
     * @param groupClass the mapping interface class
     * @return an instance of {@code groupClass} produced by {@link ConfigMappingLoader}
     * @throws NullPointerException   if {@code groupClass} is {@code null} or the loader
     *                                 returns {@code null}
     * @throws ClassCastException     if the loader returns an object that does not
     *                                 implement {@code groupClass}
     * @throws RuntimeException       any runtime exception thrown by the loader or
     *                                 {@code applyNamingStrategy} is propagated unchanged
     */
//     public <T> T constructGroup(Class<T> groupClass) {
//         // 1. Validate argument
//         if (groupClass == null) {
//             throw new NullPointerException("groupClass must not be null");
//         }
//         // 2. Apply naming strategy – only update the field if the call succeeds
//         ConfigMapping.NamingStrategy original = this.namingStrategy;
//         ConfigMapping.NamingStrategy updated;
//         try {
//             updated = applyNamingStrategy(original);
//             // successful – store the new strategy (may be the same instance)
//             this.namingStrategy = updated;
//         } catch (RuntimeException | Error e) {
//             // keep the original strategy and re‑throw
//             this.namingStrategy = original;
//             throw e;
//         }
//         // 3. Delegate to the loader
//         Object mappingObject = ConfigMappingLoader.configMappingObject(groupClass, this);
//         // 4. Guard against a null return value
//         if (mappingObject == null) {
//             throw new NullPointerException("ConfigMappingLoader returned null for " + groupClass.getName());
//         }
//         // 5. Cast to the requested type – a ClassCastException is expected if the
//         //    object does not implement the interface.
//         return groupClass.cast(mappingObject);
//     }

    @Test
    void constructGroup_shouldReturnMappingObjectAndApplyNamingStrategy() {
        // ----- arrange ---------------------------------------------------------
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext realContext = new ConfigMappingContext(config, Collections.emptyMap());
        ConfigMappingContext contextSpy = spy(realContext);
        ConfigMapping.NamingStrategy dummyStrategy = mock(ConfigMapping.NamingStrategy.class);
        doReturn(dummyStrategy).when(contextSpy).applyNamingStrategy(any());
        try (MockedStatic<ConfigMappingLoader> loaderMock = mockStatic(ConfigMappingLoader.class)) {
            MyConfig expectedMapping = mock(MyConfig.class);
            loaderMock.when(() -> ConfigMappingLoader.configMappingObject(MyConfig.class, contextSpy)).thenReturn(expectedMapping);
            // ----- act -----------------------------------------------------------
            MyConfig actual = contextSpy.constructGroup(MyConfig.class);
            // ----- assert --------------------------------------------------------
            assertSame(expectedMapping, actual, "constructGroup must return the object from ConfigMappingLoader");
            verify(contextSpy).applyNamingStrategy(isNull());
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_nonNullNamingStrategy_successfulConstruction() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext real = new ConfigMappingContext(config, Collections.emptyMap());
        ConfigMappingContext ctx = spy(real);
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        ConfigMapping.NamingStrategy after = mock(ConfigMapping.NamingStrategy.class);
        doReturn(after).when(ctx).applyNamingStrategy(eq(original));
        MyConfigGroup expected = mock(MyConfigGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(MyConfigGroup.class, ctx)).thenReturn(expected);
            // act
            MyConfigGroup result = ctx.constructGroup(MyConfigGroup.class);
            // assert
            assertSame(expected, result, "Returned object must be the one from ConfigMappingLoader");
            verify(ctx).applyNamingStrategy(eq(original));
            assertSame(after, getNamingStrategy(ctx), "NamingStrategy field must be updated with the value returned by applyNamingStrategy");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_nullNamingStrategy_successfulConstruction() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        // namingStrategy is null by default
        ConfigMapping.NamingStrategy supplied = mock(ConfigMapping.NamingStrategy.class);
        doReturn(supplied).when(ctx).applyNamingStrategy(isNull());
        EmptyConfigGroup expected = mock(EmptyConfigGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(EmptyConfigGroup.class, ctx)).thenReturn(expected);
            // act
            EmptyConfigGroup result = ctx.constructGroup(EmptyConfigGroup.class);
            // assert
            assertSame(expected, result);
            verify(ctx).applyNamingStrategy(isNull());
            assertSame(supplied, getNamingStrategy(ctx), "NamingStrategy should be set to the instance returned by applyNamingStrategy(null)");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_loaderThrowsRuntimeException_propagatesAndKeepsStrategy() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        RuntimeException thrown = new RuntimeException("boom");
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(FaultyConfigGroup.class, ctx)).thenThrow(thrown);
            // act & assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> ctx.constructGroup(FaultyConfigGroup.class));
            assertSame(thrown, ex, "Exception from loader must be propagated");
            // namingStrategy must stay unchanged
            assertSame(original, getNamingStrategy(ctx), "NamingStrategy must remain unchanged after exception");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_applyNamingStrategyReturnsDifferentInstance_updatesField() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        ConfigMapping.NamingStrategy newStrategy = mock(ConfigMapping.NamingStrategy.class);
        doReturn(newStrategy).when(ctx).applyNamingStrategy(eq(original));
        DifferentStrategyGroup expected = mock(DifferentStrategyGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(DifferentStrategyGroup.class, ctx)).thenReturn(expected);
            // act
            DifferentStrategyGroup result = ctx.constructGroup(DifferentStrategyGroup.class);
            // assert
            assertSame(expected, result);
            assertSame(newStrategy, getNamingStrategy(ctx), "NamingStrategy field must be replaced with the new instance");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_nullArgument_throwsNullPointerException() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());
        // act & assert
        assertThrows(NullPointerException.class, () -> ctx.constructGroup(null));
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_applyNamingStrategyThrowsRuntimeException_propagatesAndKeepsStrategy() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        RuntimeException thrown = new RuntimeException("apply failed");
        doThrow(thrown).when(ctx).applyNamingStrategy(eq(original));
        ValidConfigGroup expected = mock(ValidConfigGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(ValidConfigGroup.class, ctx)).thenReturn(expected);
            // act & assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> ctx.constructGroup(ValidConfigGroup.class));
            assertSame(thrown, ex);
            // namingStrategy must stay original
            assertSame(original, getNamingStrategy(ctx));
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_loaderReturnsNull_throwsNullPointerException() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        ConfigMapping.NamingStrategy after = mock(ConfigMapping.NamingStrategy.class);
        doReturn(after).when(ctx).applyNamingStrategy(eq(original));
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(NullMappingGroup.class, ctx)).thenReturn(null);
            // act & assert
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ctx.constructGroup(NullMappingGroup.class));
            // namingStrategy must have been updated before the NPE is thrown
            assertSame(after, getNamingStrategy(ctx));
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_applyNamingStrategyReturnsSameInstance_keepsReference() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        doReturn(original).when(ctx).applyNamingStrategy(eq(original));
        SameStrategyGroup expected = mock(SameStrategyGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(SameStrategyGroup.class, ctx)).thenReturn(expected);
            // act
            SameStrategyGroup result = ctx.constructGroup(SameStrategyGroup.class);
            // assert
            assertSame(expected, result);
            assertSame(original, getNamingStrategy(ctx), "NamingStrategy reference must stay the same");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_nullNamingStrategy_applyNamingStrategySuppliesConcrete_updatesField() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        // namingStrategy is null
        ConfigMapping.NamingStrategy supplied = mock(ConfigMapping.NamingStrategy.class);
        doReturn(supplied).when(ctx).applyNamingStrategy(isNull());
        NewStrategyGroup expected = mock(NewStrategyGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(NewStrategyGroup.class, ctx)).thenReturn(expected);
            // act
            NewStrategyGroup result = ctx.constructGroup(NewStrategyGroup.class);
            // assert
            assertSame(expected, result);
            assertSame(supplied, getNamingStrategy(ctx), "NamingStrategy must be set to the concrete instance returned");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_mappingObjectImplementsInterface_canCastSuccessfully() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        doReturn(mock(ConfigMapping.NamingStrategy.class)).when(ctx).applyNamingStrategy(any());
        TypedConfigGroup mapping = mock(TypedConfigGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(TypedConfigGroup.class, ctx)).thenReturn(mapping);
            // act
            TypedConfigGroup result = ctx.constructGroup(TypedConfigGroup.class);
            // assert
            assertSame(mapping, result);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_loaderThrowsIllegalArgumentException_propagates() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());
        IllegalArgumentException iae = new IllegalArgumentException("bad");
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(IllegalArgumentConfigGroup.class, ctx)).thenThrow(iae);
            // act & assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ctx.constructGroup(IllegalArgumentConfigGroup.class));
            assertSame(iae, ex);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_loaderThrowsNoSuchElementException_propagates() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());
        NoSuchElementException nsee = new NoSuchElementException("missing");
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(MissingElementConfigGroup.class, ctx)).thenThrow(nsee);
            // act & assert
            NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> ctx.constructGroup(MissingElementConfigGroup.class));
            assertSame(nsee, ex);
        }
    }

    // -----------------------------------------------------------------------
//     @Test
//     void constructGroup_loaderThrowsUndeclaredThrowableException_propagates() {
//         // arrange
//         SmallRyeConfig config = mock(SmallRyeConfig.class);
//         ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());
//         InvocationTargetException ite = new InvocationTargetException(new Exception("inner"));
//         UndeclaredThrowableException ute = new UndeclaredThrowableException(ite);
//         try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
//             loader.when(() -> ConfigMappingLoader.configMappingObject(InvocationTargetConfigGroup.class, ctx)).thenThrow(ute);
//             // act & assert
//             UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> ctx.constructGroup(InvocationTargetConfigGroup.class));
//             assertSame(ute, ex);
//         }
//     }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_applyNamingStrategyThrowsNullPointerException_propagates() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy original = mock(ConfigMapping.NamingStrategy.class);
        setNamingStrategy(ctx, original);
        NullPointerException npe = new NullPointerException("null inside apply");
        doThrow(npe).when(ctx).applyNamingStrategy(eq(original));
        ValidConfigGroup expected = mock(ValidConfigGroup.class);
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(ValidConfigGroup.class, ctx)).thenReturn(expected);
            // act & assert
            NullPointerException ex = assertThrows(NullPointerException.class, () -> ctx.constructGroup(ValidConfigGroup.class));
            assertSame(npe, ex);
            assertSame(original, getNamingStrategy(ctx), "NamingStrategy must stay unchanged after exception");
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void constructGroup_mappingObjectTypeMismatch_throwsClassCastException() {
        // arrange
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        ConfigMappingContext ctx = spy(new ConfigMappingContext(config, Collections.emptyMap()));
        ConfigMapping.NamingStrategy dummy = mock(ConfigMapping.NamingStrategy.class);
        doReturn(dummy).when(ctx).applyNamingStrategy(any());
        // Loader returns an object that does NOT implement MismatchConfigGroup
        String wrongObject = "I am not a config group";
        try (MockedStatic<ConfigMappingLoader> loader = mockStatic(ConfigMappingLoader.class)) {
            loader.when(() -> ConfigMappingLoader.configMappingObject(MismatchConfigGroup.class, ctx)).thenReturn(wrongObject);
            // act & assert
            ClassCastException ex = assertThrows(ClassCastException.class, () -> ctx.constructGroup(MismatchConfigGroup.class));
            // namingStrategy should still have been updated
            assertSame(dummy, getNamingStrategy(ctx));
        }
    }
}