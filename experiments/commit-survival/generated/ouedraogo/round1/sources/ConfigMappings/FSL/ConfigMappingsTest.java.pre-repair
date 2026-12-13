package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Objects;

import org.junit.Test;

/**
 * Unit tests for {@link ConfigMappings} focusing on the
 * parts that can be exercised without requiring the full SmallRye
 * configuration runtime (i.e. {@code getPrefix} and the
 * {@code ConfigClassWithPrefix} value object).
 *
 * <p>The remaining public methods of {@code ConfigMappings}
 * (such as {@code registerConfigMappings}, {@code getProperties},
 * {@code getNames}, etc.) depend on a large amount of internal
 * infrastructure (static factories, {@code ConfigMappingLoader},
 * {@code ConfigMappingProvider}, etc.) that cannot be instantiated
 * in a lightweight test without pulling in the whole library.  The
 * tests below therefore provide deterministic, self‑contained
 * coverage of the logic that is directly accessible.</p>
 */
public class ConfigMappingsTest {

    /**
     * Simple configuration interface annotated with {@code @ConfigMapping}
     * used to verify that {@link ConfigMappings#getPrefix(Class)} extracts
     * the prefix value from the annotation.
     */
    @ConfigMapping(prefix = "my.prefix")
    interface AnnotatedConfig {
        // no methods – the interface is only used for its annotation
    }

    /**
     * Plain class without any {@code @ConfigMapping} annotation.
     */
    static class NoAnnotationConfig {
        // empty class – used to confirm that an absent annotation yields an empty prefix
    }

    @Test
    public void getPrefixShouldReturnAnnotationValueWhenPresent() {
        String prefix = ConfigMappings.getPrefix(AnnotatedConfig.class);
        assertThat("The prefix extracted from @ConfigMapping should match the declared value",
                prefix, is("my.prefix"));
    }

    @Test
    public void getPrefixShouldReturnEmptyStringWhenAnnotationMissing() {
        String prefix = ConfigMappings.getPrefix(NoAnnotationConfig.class);
        assertThat("When @ConfigMapping is not present the prefix must be empty",
                prefix, is(""));
    }

    @Test
    public void configClassWithPrefixFactoryUsesGetPrefix() {
        // The factory without an explicit prefix should call ConfigMappings.getPrefix(...)
        ConfigMappings.ConfigClassWithPrefix result =
                ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class);

        assertThat("Factory should set the class correctly",
                result.getKlass(), is((Class<?>) AnnotatedConfig.class));
        assertThat("Factory should set the prefix to the value returned by getPrefix",
                result.getPrefix(), is("my.prefix"));
    }

    @Test
    public void configClassWithPrefixFactoryHonoursExplicitPrefix() {
        String explicitPrefix = "explicit.prefix";
        ConfigMappings.ConfigClassWithPrefix result =
                ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationConfig.class, explicitPrefix);

        assertThat("Explicit factory must keep the supplied class",
                result.getKlass(), is((Class<?>) NoAnnotationConfig.class));
        assertThat("Explicit factory must keep the supplied prefix",
                result.getPrefix(), is(explicitPrefix));
    }

    @Test
    public void configClassWithPrefixEqualsAndHashCodeContract() {
        ConfigMappings.ConfigClassWithPrefix a =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "prefixA");
        ConfigMappings.ConfigClassWithPrefix b =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "prefixA");
        ConfigMappings.ConfigClassWithPrefix c =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "different");
        ConfigMappings.ConfigClassWithPrefix d =
                new ConfigMappings.ConfigClassWithPrefix(NoAnnotationConfig.class, "prefixA");

        // Equality
        assertTrue("Objects with same class and prefix must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertFalse("Different prefix should not be equal", a.equals(c));
        assertFalse("Different class should not be equal", a.equals(d));
        assertFalse("Object must not be equal to null", a.equals(null));
        assertFalse("Object must not be equal to an unrelated type", a.equals("string"));

        // Hash code consistency
        assertEquals("Equal objects must have the same hash code", a.hashCode(), b.hashCode());
        // Unequal objects may have different hash codes – we just check that they are *likely* different
        assertThat("Different objects should preferably have different hash codes",
                a.hashCode(), not(is(c.hashCode())));
        assertThat("Different objects should preferably have different hash codes",
                a.hashCode(), not(is(d.hashCode())));
    }

    @Test
    public void configClassWithPrefixToStringIsUseful() {
        ConfigMappings.ConfigClassWithPrefix instance =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "some.prefix");

        // The default toString generated by Object is not very helpful;
        // we simply verify that it contains the class name and the prefix,
        // which is a reasonable expectation for a value object.
        String description = instance.toString();

        assertThat(description, containsString(AnnotatedConfig.class.getName()));
        assertThat(description, containsString("some.prefix"));
    }

    @Test
    public void configClassWithPrefixImmutabilityCheck() {
        ConfigMappings.ConfigClassWithPrefix original =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "orig");

        // The class does not expose any mutators; we verify that the getters
        // always return the same references that were supplied to the constructor.
        Class<?> klass = original.getKlass();
        String prefix = original.getPrefix();

        assertSame("Getter for klass must return the same instance passed to the ctor",
                AnnotatedConfig.class, klass);
        assertEquals("Getter for prefix must return the exact string passed to the ctor",
                "orig", prefix);
    }

    @Test
    public void configClassWithPrefixHashCodeStability() {
        ConfigMappings.ConfigClassWithPrefix instance =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "stable");

        int firstHash = instance.hashCode();
        int secondHash = instance.hashCode();

        assertEquals("hashCode must be stable across multiple invocations", firstHash, secondHash);
    }

    @Test
    public void configClassWithPrefixEqualsReflexiveAndTransitive() {
        ConfigMappings.ConfigClassWithPrefix a =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "pref");
        ConfigMappings.ConfigClassWithPrefix b =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "pref");
        ConfigMappings.ConfigClassWithPrefix c =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "pref");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a equals b should be symmetric", a.equals(b) && b.equals(a));

        // Transitive
        assertTrue("If a equals b and b equals c then a equals c", a.equals(b) && b.equals(c) && a.equals(c));
    }

    @Test
    public void configClassWithPrefixNotEqualWhenBothFieldsDiffer() {
        ConfigMappings.ConfigClassWithPrefix x =
                new ConfigMappings.ConfigClassWithPrefix(AnnotatedConfig.class, "x");
        ConfigMappings.ConfigClassWithPrefix y =
                new ConfigMappings.ConfigClassWithPrefix(NoAnnotationConfig.class, "y");

        assertFalse("Instances differing in both class and prefix must not be equal", x.equals(y));
    }

    @Test
    public void configClassWithPrefixFactoryWithoutPrefixUsesAnnotation() {
        // NoAnnotationConfig has no @ConfigMapping, thus the default prefix is the empty string
        ConfigMappings.ConfigClassWithPrefix result =
                ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(NoAnnotationConfig.class);

        assertThat(result.getPrefix(), is(""));
        assertThat(result.getKlass(), is((Class<?>) NoAnnotationConfig.class));
    }

    @Test
    public void configClassWithPrefixFactoryWithPrefixOverridesAnnotation() {
        // Even if the class has an annotation, the explicit factory should respect the supplied prefix.
        ConfigMappings.ConfigClassWithPrefix result =
                ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class, "override");

        assertThat(result.getPrefix(), is("override"));
        assertThat(result.getKlass(), is((Class<?>) AnnotatedConfig.class));
    }
}
