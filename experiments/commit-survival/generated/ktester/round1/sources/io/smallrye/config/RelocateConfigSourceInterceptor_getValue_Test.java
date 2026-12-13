package io.smallrye.config;

import java.util.Objects;
import java.util.function.Function;

// @ExtendWith(MockitoExtension.class)
class RelocateConfigSourceInterceptor_getValue_Test {

    /**
     * The interceptor under test.
     */
    private RelocateConfigSourceInterceptor interceptor;

    /**
     * Mocked invocation context used to stub {@code proceed}.
     */
//     @Mock
    ConfigSourceInterceptorContext ctx;

    /**
     * Default mapping used for most tests – replaces the prefix {@code "old."} with {@code "new."}.
     */
    private static final Function<String, String> DEFAULT_MAPPING = s -> s.replace("old.", "new.");

    private final Function<String, String> mapping;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh interceptor for every test (default mapping, can be overridden inside a test)
        interceptor = new RelocateConfigSourceInterceptor(DEFAULT_MAPPING);
        reset(ctx);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to guarantee clean stubbing.
        reset(ctx);
    }

//     private static Stream<Arguments> decisionMatrix() {
//         // name, mappingFunction, relocatedValue (or null), originalValue (or null), expectedResult
//         return Stream.of(// identity mapping – same key, non‑null
//         Arguments.of("my.prop", (Function<String, String>) s -> s, ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceOrdinal(50).withConfigSourceName("src").build(), null, ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceOrdinal(50).withConfigSourceName("src").build()), // mapping changes, relocated higher ordinal
//         Arguments.of("new.key", (Function<String, String>) s -> s.replace("new.", "old."), ConfigValue.builder().withName("old.key").withValue("oldVal").withConfigSourceOrdinal(200).withConfigSourceName("src").build(), ConfigValue.builder().withName("new.key").withValue("newVal").withConfigSourceOrdinal(100).withConfigSourceName("src").build(), ConfigValue.builder().withName("old.key").withValue("oldVal").withConfigSourceOrdinal(200).withConfigSourceName("src").build()), // mapping changes, original higher ordinal
//         Arguments.of("new.key", (Function<String, String>) s -> s.replace("new.", "old."), ConfigValue.builder().withName("old.key").withValue("oldVal").withConfigSourceOrdinal(100).withConfigSourceName("src").build(), ConfigValue.builder().withName("new.key").withValue("newVal").withConfigSourceOrdinal(300).withConfigSourceName("src").build(), ConfigValue.builder().withName("new.key").withValue("newVal").withConfigSourceOrdinal(300).withConfigSourceName("src").build()), // original present, relocated null
//         Arguments.of("new.key", (Function<String, String>) s -> s.replace("new.", "old."), null, ConfigValue.builder().withName("new.key").withValue("onlyOriginal").withConfigSourceOrdinal(100).withConfigSourceName("src").build(), ConfigValue.builder().withName("new.key").withValue("onlyOriginal").withConfigSourceOrdinal(100).withConfigSourceName("src").build()), // relocated present, original null
//         Arguments.of("new.key", (Function<String, String>) s -> s.replace("new.", "old."), ConfigValue.builder().withName("old.key").withValue("onlyRelocated").withConfigSourceOrdinal(100).withConfigSourceName("src").build(), null, ConfigValue.builder().withName("old.key").withValue("onlyRelocated").withConfigSourceOrdinal(100).withConfigSourceName("src").build()), // both null
//         Arguments.of("new.key", (Function<String, String>) s -> s.replace("new.", "old."), null, null, null));
//     }

    /**
     * Allows subclasses (e.g. tests) to replace the mapping function.
     */
    protected Function<String, String> getMapping() {
        return mapping;
    }

    /**
     * Returns the {@link ConfigValue} for the supplied {@code name} taking the
     * relocation mapping into account.
     *
     * @param ctx  the interceptor context, must not be {@code null}
     * @param name the original property name, must not be {@code null}
     * @return the selected {@link ConfigValue} or {@code null} if none is found
     */
    ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
        Objects.requireNonNull(ctx, "ConfigSourceInterceptorContext must not be null");
        Objects.requireNonNull(name, "Property name must not be null");
        Function<String, String> fn = Objects.requireNonNull(getMapping(), "Mapping function must not be null");
        // 1. Apply the mapping – it may return null or an empty string.
        String relocatedName = fn.apply(name);
        // 2. First lookup: the relocated name (even if null/empty).
        ConfigValue relocated = ctx.proceed(relocatedName);
        // 3. If the mapping did not change the name, we are done.
        if (Objects.equals(relocatedName, name)) {
            return relocated;
        }
        // 4. Second lookup: the original name.
        ConfigValue original = ctx.proceed(name);
        // 5. Resolve according to the rules described in the Javadoc.
        if (relocated == null) {
            return original;
        }
        if (original == null) {
            return relocated;
        }
        // Prefer the value with the higher ordinal; if equal, relocated wins.
        int cmp = ConfigValue.CONFIG_SOURCE_COMPARATOR.compare(relocated, original);
        return cmp >= 0 ? relocated : original;
    }

//     @Test
//     void getValue_identityMapping_returnsSingleProceedResult() {
//         // Given
//         String name = "unchanged";
//         ConfigValue expected = ConfigValue.builder().withName(name).withValue("value").withConfigSourceOrdinal(100).withConfigSourceName("source").build();
//         when(ctx.proceed(name)).thenReturn(expected);
//         // When
//         ConfigValue actual = interceptor.getValue(ctx, name);
//         // Then
//         assertSame(expected, actual, "The returned ConfigValue should be the one from the single proceed call");
//         verify(ctx, times(1)).proceed(name);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void getValue_differentMapping_bothValuesPresent_higherOrdinalWins() {
//         // Given
//         String originalName = "old.prop";
//         String relocatedName = "new.prop";
//         ConfigValue higher = ConfigValue.builder().withName(relocatedName).withValue("higher").withConfigSourceOrdinal(200).withConfigSourceName("highSource").build();
//         ConfigValue lower = ConfigValue.builder().withName(originalName).withValue("lower").withConfigSourceOrdinal(100).withConfigSourceName("lowSource").build();
//         when(ctx.proceed(relocatedName)).thenReturn(higher);
//         when(ctx.proceed(originalName)).thenReturn(lower);
//         // When
//         ConfigValue result = interceptor.getValue(ctx, originalName);
//         // Then
//         assertSame(higher, result, "The value with the higher ordinal should be returned");
//         verify(ctx).proceed(relocatedName);
//         verify(ctx).proceed(originalName);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void getValue_differentMapping_originalHigherOrdinalReturned() {
//         // Given
//         String originalName = "old.prop";
//         String relocatedName = "new.prop";
//         ConfigValue originalHigher = ConfigValue.builder().withName(originalName).withValue("original").withConfigSourceOrdinal(300).withConfigSourceName("origSource").build();
//         ConfigValue relocatedLower = ConfigValue.builder().withName(relocatedName).withValue("relocated").withConfigSourceOrdinal(150).withConfigSourceName("relocSource").build();
//         when(ctx.proceed(relocatedName)).thenReturn(relocatedLower);
//         when(ctx.proceed(originalName)).thenReturn(originalHigher);
//         // When
//         ConfigValue result = interceptor.getValue(ctx, originalName);
//         // Then
//         assertSame(originalHigher, result, "The original value with the higher ordinal should be returned");
//         verify(ctx).proceed(relocatedName);
//         verify(ctx).proceed(originalName);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void getValue_relocatedNull_returnsOriginal() {
//         // Given
//         String originalName = "old.prop";
//         String relocatedName = "new.prop";
//         ConfigValue original = ConfigValue.builder().withName(originalName).withValue("original").withConfigSourceOrdinal(100).withConfigSourceName("orig").build();
//         when(ctx.proceed(relocatedName)).thenReturn(null);
//         when(ctx.proceed(originalName)).thenReturn(original);
//         // When
//         ConfigValue result = interceptor.getValue(ctx, originalName);
//         // Then
//         assertSame(original, result);
//         verify(ctx).proceed(relocatedName);
//         verify(ctx).proceed(originalName);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void getValue_originalNull_returnsRelocated() {
//         // Given
//         String originalName = "old.prop";
//         String relocatedName = "new.prop";
//         ConfigValue relocated = ConfigValue.builder().withName(relocatedName).withValue("relocated").withConfigSourceOrdinal(100).withConfigSourceName("reloc").build();
//         when(ctx.proceed(relocatedName)).thenReturn(relocated);
//         when(ctx.proceed(originalName)).thenReturn(null);
//         // When
//         ConfigValue result = interceptor.getValue(ctx, originalName);
//         // Then
//         assertSame(relocated, result);
//         verify(ctx).proceed(relocatedName);
//         verify(ctx).proceed(originalName);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void identityMapping_returnsSingleProceedResult() {
//         String name = "unchanged";
//         ConfigValue expected = ConfigValue.builder().withName(name).withValue("value").withConfigSourceOrdinal(100).withConfigSourceName("source").build();
//         when(ctx.proceed(name)).thenReturn(expected);
//         ConfigValue actual = interceptor.getValue(ctx, name);
//         assertSame(expected, actual, "Should return the value from the single proceed call");
//         verify(ctx, times(1)).proceed(name);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void identityMapping_nullResult_returnsNull() {
//         String name = "same.key";
//         when(ctx.proceed(name)).thenReturn(null);
//         ConfigValue result = interceptor.getValue(ctx, name);
//         assertNull(result, "When the sole lookup returns null the method must return null");
//         verify(ctx).proceed(name);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void bothValuesPresent_higherOrdinalWins() {
//         String original = "old.prop";
//         String relocated = "new.prop";
//         ConfigValue higher = ConfigValue.builder().withName(relocated).withValue("higher").withConfigSourceOrdinal(200).withConfigSourceName("highSource").build();
//         ConfigValue lower = ConfigValue.builder().withName(original).withValue("lower").withConfigSourceOrdinal(100).withConfigSourceName("lowSource").build();
//         when(ctx.proceed(relocated)).thenReturn(higher);
//         when(ctx.proceed(original)).thenReturn(lower);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         assertSame(higher, result, "Higher ordinal must be selected");
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void bothValuesPresent_originalHigherOrdinalWins() {
//         String original = "old.prop";
//         String relocated = "new.prop";
//         ConfigValue originalHigher = ConfigValue.builder().withName(original).withValue("orig").withConfigSourceOrdinal(300).withConfigSourceName("origSource").build();
//         ConfigValue relocatedLower = ConfigValue.builder().withName(relocated).withValue("reloc").withConfigSourceOrdinal(150).withConfigSourceName("relocSource").build();
//         when(ctx.proceed(relocated)).thenReturn(relocatedLower);
//         when(ctx.proceed(original)).thenReturn(originalHigher);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         assertSame(originalHigher, result, "Original with higher ordinal must be returned");
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void bothValuesPresent_equalOrdinalPrefersRelocated() {
//         String original = "old.key";
//         String relocated = "new.key";
//         ConfigValue cv1 = ConfigValue.builder().withName(relocated).withValue("val").withConfigSourceOrdinal(100).withConfigSourceName("sourceA").build();
//         ConfigValue cv2 = ConfigValue.builder().withName(original).withValue("val").withConfigSourceOrdinal(100).withConfigSourceName("sourceA").build();
//         when(ctx.proceed(relocated)).thenReturn(cv1);
//         when(ctx.proceed(original)).thenReturn(cv2);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         // Comparator returns 0 → method uses >=0, so relocated is chosen
//         assertSame(cv1, result, "When ordinals are equal the relocated value must be returned");
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void relocatedNull_returnsOriginal() {
//         String original = "old.prop";
//         String relocated = "new.prop";
//         ConfigValue originalCv = ConfigValue.builder().withName(original).withValue("orig").withConfigSourceOrdinal(100).withConfigSourceName("src").build();
//         when(ctx.proceed(relocated)).thenReturn(null);
//         when(ctx.proceed(original)).thenReturn(originalCv);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         assertSame(originalCv, result);
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void originalNull_returnsRelocated() {
//         String original = "old.prop";
//         String relocated = "new.prop";
//         ConfigValue relocatedCv = ConfigValue.builder().withName(relocated).withValue("reloc").withConfigSourceOrdinal(100).withConfigSourceName("src").build();
//         when(ctx.proceed(relocated)).thenReturn(relocatedCv);
//         when(ctx.proceed(original)).thenReturn(null);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         assertSame(relocatedCv, result);
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void bothNull_returnsNull() {
//         String original = "new.key";
//         String relocated = "old.key";
//         when(ctx.proceed(relocated)).thenReturn(null);
//         when(ctx.proceed(original)).thenReturn(null);
//         ConfigValue result = interceptor.getValue(ctx, original);
//         assertNull(result);
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void mappingReturnsNull_fallsBackToOriginal() {
//         // Mapping that deliberately returns null for the supplied name
//         interceptor = new RelocateConfigSourceInterceptor(name -> null);
//         String name = "orig.key";
//         ConfigValue originalCv = ConfigValue.builder().withName(name).withValue("orig").withConfigSourceOrdinal(100).withConfigSourceName("src").build();
//         // The relocated lookup receives a null key → proceed(null) returns null (stubbed)
//         when(ctx.proceed(null)).thenReturn(null);
//         when(ctx.proceed(name)).thenReturn(originalCv);
//         ConfigValue result = interceptor.getValue(ctx, name);
//         assertSame(originalCv, result);
//         verify(ctx).proceed(null);
//         verify(ctx).proceed(name);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void mappingReturnsEmptyString_fallsBackToOriginal() {
//         interceptor = new RelocateConfigSourceInterceptor(name -> "");
//         String name = "orig.key";
//         ConfigValue originalCv = ConfigValue.builder().withName(name).withValue("orig").withConfigSourceOrdinal(100).withConfigSourceName("src").build();
//         when(ctx.proceed("")).thenReturn(null);
//         when(ctx.proceed(name)).thenReturn(originalCv);
//         ConfigValue result = interceptor.getValue(ctx, name);
//         assertSame(originalCv, result);
//         verify(ctx).proceed("");
//         verify(ctx).proceed(name);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void nameIsNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(ctx, null), "Calling getValue with a null name must throw NPE");
//     }

//     @Test
//     void contextIsNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "any.key"), "Calling getValue with a null context must throw NPE");
//     }

//     @Test
//     void getMappingReturnsNull_throwsNullPointerException() {
//         // Subclass that overrides getMapping() to return null
//         RelocateConfigSourceInterceptor broken = new RelocateConfigSourceInterceptor(DEFAULT_MAPPING) {
// 
//             @Override
//             protected Function<String, String> getMapping() {
//                 return null;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> broken.getValue(ctx, "some.key"), "If getMapping() returns null the method must propagate NPE");
//     }

//     @Test
//     void mappingFunctionThrowsIllegalArgumentException_propagates() {
//         interceptor = new RelocateConfigSourceInterceptor(name -> {
//             throw new IllegalArgumentException("bad mapping");
//         });
//         assertThrows(IllegalArgumentException.class, () -> interceptor.getValue(ctx, "trigger.exception"), "Exception from mapping function must propagate");
//     }

//     @Test
//     void relocatedLookupThrowsIllegalStateException_propagatesWithoutOriginalLookup() {
//         String original = "original.key";
//         String relocated = "reloc.key";
//         when(ctx.proceed(relocated)).thenThrow(new IllegalStateException("relocated lookup failed"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.getValue(ctx, original));
//         assertEquals("relocated lookup failed", ex.getMessage());
//         verify(ctx, times(1)).proceed(relocated);
//         verifyNoMoreInteractions(ctx);
//     }

//     @Test
//     void originalLookupThrowsRuntimeException_propagatesAfterRelocatedSuccess() {
//         String original = "original.key";
//         String relocated = "reloc.key";
//         ConfigValue relocatedCv = ConfigValue.builder().withName(relocated).withValue("reloc").withConfigSourceOrdinal(100).withConfigSourceName("src").build();
//         when(ctx.proceed(relocated)).thenReturn(relocatedCv);
//         when(ctx.proceed(original)).thenThrow(new RuntimeException("original lookup failed"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> interceptor.getValue(ctx, original));
//         assertEquals("original lookup failed", ex.getMessage());
//         verify(ctx).proceed(relocated);
//         verify(ctx).proceed(original);
//         verifyNoMoreInteractions(ctx);
//     }

//     @ParameterizedTest(name = "{index}: name={0}")
//     @MethodSource("decisionMatrix")
//     void decisionMatrixTests(String name, Function<String, String> mapping, ConfigValue relocated, ConfigValue original, ConfigValue expected) {
//         // Arrange interceptor with the supplied mapping
//         interceptor = new RelocateConfigSourceInterceptor(mapping);
//         String mapped = mapping.apply(name);
//         // Stub the two possible look‑ups (if they are the same the mock will be called once)
//         when(ctx.proceed(mapped)).thenReturn(relocated);
//         // Only stub original if it differs from the mapped name
//         if (!name.equals(mapped)) {
//             when(ctx.proceed(name)).thenReturn(original);
//         }
//         // Act
//         ConfigValue result = interceptor.getValue(ctx, name);
//         // Assert
//         assertEquals(expected, result, "Result does not match expected decision");
//         verify(ctx).proceed(mapped);
//         if (!name.equals(mapped)) {
//             verify(ctx).proceed(name);
//         }
//         verifyNoMoreInteractions(ctx);
//     }
}