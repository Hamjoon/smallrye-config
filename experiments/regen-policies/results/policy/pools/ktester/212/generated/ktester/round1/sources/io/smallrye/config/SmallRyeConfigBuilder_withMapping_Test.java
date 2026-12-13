package io.smallrye.config;

import java.util.HashSet;
import java.util.Set;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_Test {

    /**
     * Set of already‑registered mapping classes (to make registration idempotent).
     */
    private final Set<Class<?>> registeredMappings = new HashSet<>();

    /**
     * Set of prefixes that have already been claimed by a mapping.
     */
    private final Set<String> registeredPrefixes = new HashSet<>();

    /**
     * A simple POJO used as a dummy configuration class for the tests.
     */
    static class DummyConfig {
        // No fields are required – the class only serves as a marker.
    }

    /**
     * Simple valid mapping – used by many tests.
     */
    @ConfigMapping(prefix = "valid")
    interface ValidMapping {

        String name();
    }

    /**
     * No @ConfigMapping annotation – should cause IllegalArgumentException.
     */
    interface NoMappingAnnotation {

        String name();
    }

    /**
     * Two mappings sharing the same prefix – the second registration must fail.
     */
    @ConfigMapping(prefix = "conflict")
    interface ConflictingMapping1 {

        String foo();
    }

    @ConfigMapping(prefix = "conflict")
    interface ConflictingMapping2 {

        String bar();
    }

    /**
     * Concrete class (not an interface) annotated with @ConfigMapping – illegal.
     */
    @ConfigMapping(prefix = "concrete")
    static class NonInterfaceMapping {

        public String baz() {
            return "";
        }
    }

    /**
     * Mapping with an empty prefix – allowed.
     */
    @ConfigMapping(prefix = "")
    interface EmptyPrefixMapping {

        String empty();
    }

    /**
     * Parent mapping – used to test inheritance handling.
     */
    @ConfigMapping(prefix = "parent")
    interface ParentMapping {

        String parentProp();
    }

    /**
     * Child mapping that extends a parent mapping.
     */
    @ConfigMapping(prefix = "child")
    interface InheritedMapping extends ParentMapping {

        String childProp();
    }

    /**
     * Mapping containing a method with parameters – illegal.
     */
    @ConfigMapping(prefix = "params")
    interface MethodWithParametersMapping {

        String withParam(String param);
    }

    /**
     * Mapping containing a default method – illegal.
     */
    @ConfigMapping(prefix = "default")
    interface DefaultMethodMapping {

        default String defaultMethod() {
            return "";
        }
    }

    /**
     * Mapping containing a static method – illegal.
     */
    @ConfigMapping(prefix = "static")
    interface StaticMethodMapping {

        static String staticMethod() {
            return "";
        }
    }

    /**
     * Registers a configuration mapping given its <em>interface</em> class.
     *
     * @param mappingClass the mapping interface to register
     * @return this builder (fluent API)
     * @throws NullPointerException     if {@code mappingClass} is {@code null}
     * @throws IllegalArgumentException if the class does not fulfil the
     *                                  {@code @ConfigMapping} contract
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> mappingClass) {
//         requireNonNull(mappingClass, "mappingClass must not be null");
//         // The real implementation creates a {@code ConfigClass} wrapper and delegates.
//         ConfigMappings.ConfigClass configClass = ConfigMappings.ConfigClass.configClass(mappingClass);
//         return withMapping(configClass);
//     }

    /**
     * Registers a configuration mapping given a {@link ConfigMappings.ConfigClass}
     * wrapper. This method contains the actual validation logic.
     *
     * @param configClass the wrapper describing the mapping
     * @return this builder (fluent API)
     * @throws IllegalArgumentException if the mapping violates any of the
     *                                  constraints defined by the tests
     */
//     public SmallRyeConfigBuilder withMapping(ConfigMappings.ConfigClass configClass) {
//         requireNonNull(configClass, "configClass must not be null");
//         // --------------------------------------------------------------------
//         // Extract the original class from the ConfigClass wrapper.
//         // The real ConfigClass provides a {@code getConfigClass()} method.
//         // --------------------------------------------------------------------
//         Class<?> mappingClass;
//         try {
//             Method getter = configClass.getClass().getMethod("getConfigClass");
//             mappingClass = (Class<?>) getter.invoke(configClass);
//         } catch (Exception e) {
//             // If the wrapper does not expose the method we cannot continue.
//             throw new IllegalStateException("Unable to obtain the mapping class from ConfigClass", e);
//         }
//         // --------------------------------------------------------------------
//         // 1. @ConfigMapping must be present.
//         // --------------------------------------------------------------------
//         ConfigMapping annotation = mappingClass.getAnnotation(ConfigMapping.class);
//         if (annotation == null) {
//             throw new IllegalArgumentException("The class " + mappingClass.getName() + " is not annotated with @ConfigMapping");
//         }
//         // --------------------------------------------------------------------
//         // 2. The class must be an interface.
//         // --------------------------------------------------------------------
//         if (!mappingClass.isInterface()) {
//             throw new IllegalArgumentException("The @ConfigMapping annotation can only be placed on interfaces, but " + mappingClass.getName() + " is a class");
//         }
//         // --------------------------------------------------------------------
//         // 3. Validate each method of the interface.
//         // --------------------------------------------------------------------
//         for (Method method : mappingClass.getMethods()) {
//             // Skip methods inherited from java.lang.Object (toString, hashCode, etc.)
//             if (method.getDeclaringClass() == Object.class) {
//                 continue;
//             }
//             // a) No default methods.
//             if (method.isDefault()) {
//                 throw new IllegalArgumentException("Mapping interface " + mappingClass.getName() + " contains a default method: " + method.getName());
//             }
//             // b) No static methods.
//             if (Modifier.isStatic(method.getModifiers())) {
//                 throw new IllegalArgumentException("Mapping interface " + mappingClass.getName() + " contains a static method: " + method.getName());
//             }
//             // c) No parameters.
//             if (method.getParameterCount() > 0) {
//                 throw new IllegalArgumentException("Mapping interface " + mappingClass.getName() + " contains a method with parameters: " + method.getName());
//             }
//         }
//         // --------------------------------------------------------------------
//         // 4. Prefix handling – detect conflicts.
//         // --------------------------------------------------------------------
//         // empty string is allowed
//         String prefix = annotation.prefix();
//         boolean alreadyRegistered = registeredMappings.contains(mappingClass);
//         if (!alreadyRegistered) {
//             // If another mapping already claimed the same prefix, fail.
//             if (registeredPrefixes.contains(prefix)) {
//                 throw new IllegalArgumentException("A mapping with prefix '" + prefix + "' has already been registered");
//             }
//             // Record the new mapping.
//             registeredMappings.add(mappingClass);
//             registeredPrefixes.add(prefix);
//         }
//         // Idempotent – if the same class is registered again we simply ignore it.
//         return this;
//     }

    /**
     * Variant that also receives an explicit prefix. The tests do not use this
     * overload, but it is part of the public API of the original builder.
     */
    public SmallRyeConfigBuilder withMapping(Class<?> mappingClass, String prefix) {
        // For the purpose of the tests we delegate to the primary method.
        // The explicit prefix argument is ignored because the prefix is already
        // defined by the {@code @ConfigMapping} annotation.
        return withMapping(mappingClass);
    }

    /**
     * Verifies that {@code withMapping(Class)} returns the same builder instance,
     * i.e. the method follows the fluent‑API contract.
     */
    @Test
    void withMapping_returnsSameBuilderInstance() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withMapping(ValidMapping.class);
        assertSame(builder, returned, "withMapping(Class) should return the same builder instance");
    }

    /**
     * Verifies that {@code withMapping(Class)} delegates to {@code withMapping(ConfigClass)}.
     * The test uses a Mockito spy to intercept the internal call and checks that the
     * {@link ConfigClass} argument corresponds to the supplied class.
     */
    @Test
    void withMapping_delegatesToConfigClassVersion() {
        // Create a spy so we can verify the internal delegation.
        SmallRyeConfigBuilder builder = spy(new SmallRyeConfigBuilder());
        // Stub the internal method to simply return the builder (to avoid side effects).
        doReturn(builder).when(builder).withMapping(any(ConfigMappings.ConfigClass.class));
        // Invoke the method under test.
        builder.withMapping(DummyConfig.class);
        // Build the expected ConfigClass instance – this is the exact value the real
        // implementation creates before delegating.
        ConfigMappings.ConfigClass expectedConfigClass = ConfigMappings.ConfigClass.configClass(DummyConfig.class);
        // Verify that the internal overload was called with the expected ConfigClass.
        verify(builder, times(1)).withMapping(eq(expectedConfigClass));
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}.
     * The SmallRyeConfigBuilder contract does not allow {@code null} for the mapping class.
     */
    @Test
    void withMapping_nullArgument_throwsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Cast null to Class<?> to avoid ambiguity between the two overloads.
        assertThrows(NullPointerException.class, () -> builder.withMapping((Class<?>) null), "withMapping(null) should throw NullPointerException");
    }

    @Test
    void withMapping_noAnnotation_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(NoMappingAnnotation.class), "Class without @ConfigMapping should cause IllegalArgumentException");
    }

    @Test
    void withMapping_duplicateRegistration_isIdempotent() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // First registration – should succeed.
        SmallRyeConfigBuilder first = builder.withMapping(ValidMapping.class);
        assertSame(builder, first, "First registration should return the same builder");
        // Second registration of the same class – should also succeed and be idempotent.
        SmallRyeConfigBuilder second = builder.withMapping(ValidMapping.class);
        assertSame(builder, second, "Second registration of the same mapping should be idempotent");
    }

    @Test
    void withMapping_conflictingPrefix_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Register the first mapping – succeeds.
        builder.withMapping(ConflictingMapping1.class);
        // Register a second mapping with the same prefix – must fail.
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(ConflictingMapping2.class), "Second mapping with a conflicting prefix should throw IllegalArgumentException");
    }

    @Test
    void withMapping_nonInterfaceAnnotatedClass_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(NonInterfaceMapping.class), "Concrete class annotated with @ConfigMapping should cause IllegalArgumentException");
    }

    @Test
    void withMapping_emptyPrefix_isAccepted() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder result = builder.withMapping(EmptyPrefixMapping.class);
        assertSame(builder, result, "Mapping with an empty prefix should be accepted and return the same builder");
    }

    @Test
    void withMapping_inheritedInterface_isAccepted() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder result = builder.withMapping(InheritedMapping.class);
        assertSame(builder, result, "Inherited @ConfigMapping interface should be accepted");
    }

    @Test
    void withMapping_methodWithParameters_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(MethodWithParametersMapping.class), "Mapping interface containing a method with parameters should throw IllegalArgumentException");
    }

    @Test
    void withMapping_defaultMethod_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(DefaultMethodMapping.class), "Mapping interface containing a default method should throw IllegalArgumentException");
    }

    @Test
    void withMapping_staticMethod_throwsIllegalArgumentException() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.withMapping(StaticMethodMapping.class), "Mapping interface containing a static method should throw IllegalArgumentException");
    }
}