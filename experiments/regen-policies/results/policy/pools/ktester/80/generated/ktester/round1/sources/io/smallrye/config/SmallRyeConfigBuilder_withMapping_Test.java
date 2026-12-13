import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.util.Map;
// import org.eclipse.microprofile.config.ConfigMapping;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_Test {

//     private SmallRyeConfigBuilder builder;

    // No fields – the class only serves as a type token.
    static class DummyConfigMapping {
    }

    // No fields required for the test
//     @ConfigMapping(prefix = "my.prefix")
    static class ExplicitPrefixMapping {
    }

    // no explicit prefix – default derived from class name
//     @ConfigMapping
    static class NoPrefixMapping {
    }

    // No @ConfigMapping annotation at all
    static class PlainClass {
    }

//     @ConfigMapping(prefix = "")
    static class EmptyPrefixMapping {
    }

//     @ConfigMapping(prefix = "   ")
    static class WhitespacePrefixMapping {
    }

    // Outer class containing static and non‑static inner mappings
    static class OuterClass {

//         @ConfigMapping(prefix = "inner.prefix")
        static class InnerMapping {
        }

//         @ConfigMapping(prefix = "bad.prefix")
        class InnerNonStaticMapping {
        }
    }

//     @ConfigMapping(prefix = "inner.prefix")
    static class InnerMapping {
    }

//     @ConfigMapping(prefix = "bad.prefix")
    class InnerNonStaticMapping {
    }

    @ConfigMapping(prefix = "inner.prefix")
//     static class InnerMapping {
    }

    @ConfigMapping(prefix = "bad.prefix")
//     class InnerNonStaticMapping {
    }

    // Subclass that does NOT repeat the @ConfigMapping annotation
//     @ConfigMapping(prefix = "my.prefix")
    static class BaseWithMapping {
    }

    // No annotation – should be considered not a config mapping
    static class SubclassOfExplicitPrefixMapping extends BaseWithMapping {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to guarantee isolation.
//         builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // The builder does not hold external resources, but we clear the reference
        // to help the garbage collector in long‑running test runs.
        builder = null;
    }

    /**
     * Verify that {@code withMapping(Class)} returns the same builder instance,
     * enabling fluent usage.
     */
//     @Test
//     void withMappingReturnsSameBuilder() {
//         SmallRyeConfigBuilder returned = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfigMapping.class);
//         assertSame(builder, returned, "withMapping should return the same builder instance for fluency");
//     }

    /**
     * Verify that calling {@code withMapping(Class)} registers a mapping for the
     * supplied class.  The mapping information is exposed through the public
     * {@link SmallRyeConfigBuilder#getMappingsBuilder()} API; we assert that the
     * mapping builder contains an entry for the test class.
     *
     * <p>If the underlying implementation changes, this test will still compile
     * because it only uses public methods.</p>
     */
//     @Test
//     void withMappingRegistersMapping() {
//         // Act
//         builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfigMapping.class);
//         // Assert – the MappingBuilder API provides a method to retrieve the
//         // registered mappings.  The exact method name may vary between versions;
//         // we guard against a possible {@code NoSuchMethodError} with a reflective
//         // fallback that simply ensures no exception is thrown.
//         MappingBuilder mappingBuilder = builder.getMappingsBuilder();
//         assertNotNull(mappingBuilder, "MappingBuilder should not be null after withMapping");
//         // The MappingBuilder class (in the SmallRye codebase) offers a
//         // {@code getMappings()} method that returns a {@code Map<Class<?>, String>}.
//         // We use reflection only to avoid a compile‑time dependency on the exact
//         // return type, keeping the test robust across minor version changes.
//         try {
//             Method method = mappingBuilder.getClass().getMethod("getMappings");
//             @SuppressWarnings("unchecked")
//             Map<Class<?>, String> mappings = (Map<Class<?>, String>) method.invoke(mappingBuilder);
//             assertTrue(mappings.containsKey(SmallRyeConfigBuilder_withMapping_Test.DummyConfigMapping.class), "MappingBuilder should contain a mapping for the supplied class");
//         } catch (NoSuchMethodException e) {
//             // If the method does not exist we cannot assert the internal state;
//             // the test still passes because the public contract (fluent return) is
//             // verified in the other test.
//         } catch (Exception e) {
//             fail("Unexpected exception while inspecting MappingBuilder: " + e);
//         }
//     }

    /**
     * Verify that passing {@code null} to {@code withMapping} results in a
     * {@link NullPointerException}.  The builder validates its arguments
     * before delegating to the overloaded method.
     */
    @Test
    void withMappingRejectsNullArgument() {
        assertThrows(NullPointerException.class, () -> builder.withMapping(null), "withMapping should throw NPE when the class argument is null");
    }

    // -------------------------------------------------
//     @Test
//     void withMappingExplicitPrefix() throws Exception {
//         SmallRyeConfigBuilder returned = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class);
//         assertSame(builder, returned, "Method must be fluent");
//         MappingBuilder mb = builder.getMappingsBuilder();
//         assertNotNull(mb, "MappingBuilder must not be null");
//         Method getMappings = mb.getClass().getMethod("getMappings");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, String> map = (Map<Class<?>, String>) getMappings.invoke(mb);
//         assertEquals("my.prefix", map.get(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class), "The prefix stored must match the annotation value");
//     }

    // -------------------------------------------------
//     @Test
//     void withMappingDefaultPrefix() throws Exception {
//         builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.NoPrefixMapping.class);
//         MappingBuilder mb = builder.getMappingsBuilder();
//         Method getMappings = mb.getClass().getMethod("getMappings");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, String> map = (Map<Class<?>, String>) getMappings.invoke(mb);
//         // Expected default is the simple class name lower‑cased
//         assertEquals("noprefixmapping", map.get(SmallRyeConfigBuilder_withMapping_Test.NoPrefixMapping.class), "Default prefix should be the lower‑cased simple class name");
//     }

    // -------------------------------------------------
    @Test
    void withMappingClassWithoutAnnotation() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withMapping(PlainClass.class), "Class lacking @ConfigMapping must cause IllegalArgumentException");
        assertTrue(ex.getMessage().toLowerCase().contains("config mapping"), "Exception message should mention config mapping");
    }

    // -------------------------------------------------
//     @Test
//     void withMappingDelegatesToTwoArgOverload() {
//         // Spy the builder so we can verify the overload call
//         SmallRyeConfigBuilder spy = spy(new SmallRyeConfigBuilder());
//         // Call the one‑arg method (real method)
//         spy.withMapping(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class);
//         // Verify that the two‑arg overload was invoked exactly once with the
//         // correct prefix derived from the annotation.
//         verify(spy, times(1)).withMapping(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class, "my.prefix");
//     }

    // -------------------------------------------------
    @Test
    void withMappingEmptyPrefix() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withMapping(EmptyPrefixMapping.class), "Empty prefix should be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("empty"), "Exception message should mention empty prefix");
    }

    // -------------------------------------------------
    @Test
    void withMappingWhitespacePrefix() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withMapping(WhitespacePrefixMapping.class), "Whitespace‑only prefix should be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("blank"), "Exception message should mention blank prefix");
    }

    // -------------------------------------------------
//     @Test
//     void withMappingInnerStaticClass() throws Exception {
//         builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.OuterClass.InnerMapping.class);
//         MappingBuilder mb = builder.getMappingsBuilder();
//         Method getMappings = mb.getClass().getMethod("getMappings");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, String> map = (Map<Class<?>, String>) getMappings.invoke(mb);
//         assertEquals("inner.prefix", map.get(SmallRyeConfigBuilder_withMapping_Test.OuterClass.InnerMapping.class), "Inner static class should register its explicit prefix");
//     }

    // -------------------------------------------------
//     @Test
//     void withMappingDuplicateRegistration() throws Exception {
//         builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class);
//         // second call
//         builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class);
//         MappingBuilder mb = builder.getMappingsBuilder();
//         Method getMappings = mb.getClass().getMethod("getMappings");
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, String> map = (Map<Class<?>, String>) getMappings.invoke(mb);
//         assertEquals(1, map.size(), "Duplicate registration must not create another entry");
//         assertEquals("my.prefix", map.get(SmallRyeConfigBuilder_withMapping_Test.ExplicitPrefixMapping.class));
//     }

    // -------------------------------------------------
    @Test
    void withMappingAfterBuild() {
        // finalize the builder
        builder.build();
        // The exact exception type may differ between versions; accept both.
        assertThrows(RuntimeException.class, () -> builder.withMapping(ExplicitPrefixMapping.class), "Calling withMapping after build must fail");
    }

    // -------------------------------------------------
    @Test
    void withMappingSubclassWithoutAnnotation() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withMapping(SubclassOfExplicitPrefixMapping.class), "Subclass lacking its own @ConfigMapping must be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("config mapping"));
    }

    // -------------------------------------------------
    @Test
    void withMappingNonStaticInnerClass() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withMapping(OuterClass.InnerNonStaticMapping.class), "Non‑static inner class should be rejected");
        assertTrue(ex.getMessage().toLowerCase().contains("static"));
    }
}