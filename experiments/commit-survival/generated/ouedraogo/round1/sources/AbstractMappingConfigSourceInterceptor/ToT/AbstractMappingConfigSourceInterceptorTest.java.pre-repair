package io.smallrye.config;

import io.smallrye.config.AbstractMappingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractMappingConfigSourceInterceptorTest {

    /**
     * Simple concrete implementation of {@link ConfigSourceInterceptorContext}
     * used only for the {@code iterateNames} tests.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterable<String> names;

        SimpleContext(Iterable<String> names) {
            this.names = names;
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }

        // The following methods are not needed for the tests of {@code iterateNames}
        @Override public ConfigValue proceed(String name) { return null; }
        @Override public ConfigValue restart(String name) { return null; }
    }

    /**
     * Minimal concrete subclass of {@link AbstractMappingConfigSourceInterceptor}
     * required because the abstract class does not implement {@code getValue}.
     */
    private static AbstractMappingConfigSourceInterceptor interceptorOf(Function<String, String> mapping) {
        return new AbstractMappingConfigSourceInterceptor(mapping) {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                // Not used in the current test suite
                return null;
            }
        };
    }

    private static AbstractMappingConfigSourceInterceptor interceptorOf(Map<String, String> map) {
        return new AbstractMappingConfigSourceInterceptor(map) {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                // Not used in the current test suite
                return null;
            }
        };
    }

    private static Set<String> toSet(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        while (iterator.hasNext()) {
            set.add(iterator.next());
        }
        return set;
    }

    @Test
    public void iterateNames_addsMappedAndOriginalNames() {
        // mapping: "a" -> "b", everything else -> identity
        Function<String, String> mapping = name -> "a".equals(name) ? "b" : name;
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(mapping);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Arrays.asList("a", "c"));
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        assertThat(result, containsInAnyOrder("a", "b", "c"));
    }

    @Test
    public void iterateNames_withNullMappingUsesIdentity() {
        // Passing null should fall back to Function.identity()
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf((Function<String, String>) null);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.singletonList("x"));
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // identity mapping → only the original name appears once
        assertThat(result, contains("x"));
    }

    @Test
    public void iterateNames_mappingReturnsNullDoesNotAddNull() {
        // mapping returns null for "skip", identity otherwise
        Function<String, String> mapping = name -> "skip".equals(name) ? null : name;
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(mapping);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Arrays.asList("skip", "y"));
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        // "skip" should be present, but no null entry
        assertThat(result, containsInAnyOrder("skip", "y"));
        assertThat(result, not(hasItem(nullValue())));
    }

    @Test
    public void iterateNames_withEmptyIteratorReturnsEmptyResult() {
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(name -> name);
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyList());

        Set<String> result = toSet(interceptor.iterateNames(ctx));

        assertThat(result, is(empty()));
    }

    @Test
    public void mapConstructor_usesProvidedMappingsAndFallsBackToIdentity() {
        Map<String, String> map = new HashMap<>();
        map.put("orig", "mapped");
        // "other" is not in the map → should fall back to the original name
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(map);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Arrays.asList("orig", "other"));
        Set<String> result = toSet(interceptor.iterateNames(ctx));

        assertThat(result, containsInAnyOrder("orig", "mapped", "other"));
    }

    @Test
    public void getMapping_returnsTheExactFunctionInstanceProvided() {
        Function<String, String> mapping = name -> "fixed";
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(mapping);

        assertThat(interceptor.getMapping(), sameInstance(mapping));
    }

    @Test
    public void getMapping_fromMapConstructorBehavesAccordingToMap() {
        Map<String, String> map = Collections.singletonMap("k", "v");
        AbstractMappingConfigSourceInterceptor interceptor = interceptorOf(map);

        // The function returned by getMapping should map according to the map
        Function<String, String> fn = interceptor.getMapping();
        assertThat(fn.apply("k"), is("v"));
        // key not present → identity fallback
        assertThat(fn.apply("unknown"), is("unknown"));
    }
}
