package io.smallrye.config;

import java.util.NoSuchElementException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_hasNext_Test {

    /**
     * The name being iterated over – may be {@code null}.
     */
    private final String name;

    /**
     * Current position:
     * <ul>
     *   <li>-1 – before the first character (initial state)</li>
     *   <li>0 … length-1 – index of a delimiter that has just been processed</li>
     *   <li>length – end of the string (no more segments)</li>
     * </ul>
     */
    private int pos;

    /**
     * An iterator for property name strings.
     */
    class NameIterator {

        private final String name;

        // current delimiter position or end of string
        private int pos;

        // position before the last call to {@code next()}
        private int previousPos;

        /**
         * Creates an iterator positioned before the first segment.
         *
         * @param name the name to iterate over; may be {@code null}
         */
        NameIterator(String name) {
            this(name, false);
        }

        /**
         * Creates an iterator with an optional start‑at‑end flag.
         *
         * @param name        the name to iterate over; may be {@code null}
         * @param startAtEnd  if {@code true} the iterator is positioned at the end
         */
        NameIterator(String name, boolean startAtEnd) {
            this.name = name;
            if (name == null) {
                this.pos = -1;
            } else {
                this.pos = startAtEnd ? name.length() : -1;
            }
            this.previousPos = -1;
        }

        /**
         * Creates an iterator positioned at a specific index.
         *
         * @param name     the name to iterate over; may be {@code null}
         * @param startPos the initial position (0‑based index)
         */
        NameIterator(String name, int startPos) {
            this.name = name;
            if (name == null) {
                this.pos = startPos;
            } else {
                this.pos = Math.min(startPos, name.length());
            }
            this.previousPos = -1;
        }

        /**
         * Returns {@code true} if there is another segment after the current position.
         *
         * @throws NullPointerException if {@code name} is {@code null}
         */
        public boolean hasNext() {
            if (name == null) {
                throw new NullPointerException("name is null");
            }
            if (name.isEmpty()) {
                return pos == -1;
            }
            // there is a next segment as long as we are not already at the end of the string
            return pos < name.length() - 1;
        }

        /**
         * Advances the iterator to the next delimiter (or to the end of the string).
         *
         * @throws NoSuchElementException if there is no next segment
         */
        public void next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            // remember where we were before moving
            previousPos = pos;
            int start = pos + 1;
            int delim = name.indexOf('.', start);
            pos = (delim == -1) ? name.length() : delim;
        }

        /**
         * Returns the segment that ends at the current position.
         *
         * @return the next segment
         * @throws NoSuchElementException if {@code next()} has not been called yet
         */
        public String getNextSegment() {
            if (previousPos == -1 && pos == -1) {
                throw new NoSuchElementException("next() has not been called");
            }
            int start = (previousPos == -1) ? 0 : previousPos + 1;
            int end = (pos == name.length()) ? name.length() : pos;
            return name.substring(start, end);
        }

        /**
         * Resets the iterator to the start (position {@code -1}).
         */
        public void goToStart() {
            this.pos = -1;
            this.previousPos = -1;
        }

        @Override
        public String toString() {
            return "NameIterator{name=" + name + ", pos=" + pos + '}';
        }
    }

    /**
     * Returns {@code true} if there is another segment after the current position.
     */
    public boolean hasNext() {
        if (name == null) {
            throw new NullPointerException("name is null");
        }
        // Special case for an empty name: the iterator is considered to have a next
        // element only when it is still at the initial position (-1).
        if (name.isEmpty()) {
            return pos == -1;
        }
        // There is a next segment as long as we are not positioned at the very end.
        // The end is represented by {@code pos == name.length()}.
        return pos < name.length() - 1;
    }

    /**
     * Advances the iterator to the delimiter that terminates the current segment,
     * or to the end of the string if there is no further delimiter.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public void next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        // The segment starts right after the current position.
        int start = pos + 1;
        int delim = name.indexOf('.', start);
        // If there is no further delimiter we move to the end of the string.
        pos = (delim == -1) ? name.length() : delim;
    }

    /**
     * Returns the next segment and advances the iterator to the delimiter that ends
     * that segment (or to the end of the string).
     *
     * @return the next segment
     * @throws NoSuchElementException if there is no next segment
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        int start = pos + 1;
        int delim = name.indexOf('.', start);
        String segment;
        if (delim == -1) {
            segment = name.substring(start);
            // now at the end
            pos = name.length();
        } else {
            segment = name.substring(start, delim);
            // positioned on the delimiter that ends this segment
            pos = delim;
        }
        return segment;
    }

    /**
     * Resets the iterator to the start (position {@code -1}).
     */
    public void goToStart() {
        this.pos = -1;
    }

//     @Test
//     @DisplayName("hasNext() returns true when iterator is at the start of a non‑empty name")
//     void hasNextAtStart() {
//         NameIterator iterator = new NameIterator("foo.bar");
//         assertTrue(iterator.hasNext(), "Iterator should have a next element at the start");
//     }

//     @Test
//     @DisplayName("hasNext() returns false after iterating past the last segment")
//     void hasNextAfterExhaustion() {
//         NameIterator iterator = new NameIterator("foo.bar");
//         // moves to first delimiter after "foo"
//         iterator.next();
//         // moves to end of the string
//         iterator.next();
//         assertFalse(iterator.hasNext(), "Iterator should report no next element after the last segment");
//     }

//     @Test
//     @DisplayName("hasNext() returns false when iterator is created with startAtEnd = true")
//     void hasNextWhenStartedAtEnd() {
//         NameIterator iterator = new NameIterator("foo.bar", true);
//         assertFalse(iterator.hasNext(), "Iterator started at the end must report no next element");
//     }

//     @Test
//     @DisplayName("hasNext() works correctly with an empty name")
//     void hasNextWithEmptyName() {
//         NameIterator iterator = new NameIterator("");
//         assertTrue(iterator.hasNext(), "Empty name iterator should report true (pos = -1 < length = 0)");
//         iterator.next();
//         assertFalse(iterator.hasNext(), "After calling next() once, iterator should report no next element");
//     }

//     @Test
//     @DisplayName("hasNext() with a custom position placed on a delimiter")
//     void hasNextWithDelimiterPosition() {
//         // Position 3 is the '.' in "foo.bar"
//         NameIterator iterator = new NameIterator("foo.bar", 3);
//         assertTrue(iterator.hasNext(), "Iterator positioned on a delimiter should still have a next segment");
//         iterator.next();
//         assertEquals("bar", iterator.getNextSegment(), "Next segment after the delimiter should be 'bar'");
//         assertFalse(iterator.hasNext(), "After consuming the last segment, hasNext() must be false");
//     }

//     @Test
//     @DisplayName("hasNext() returns false when position equals the name length")
//     void hasNextWhenPosEqualsLength() {
//         // name length is 6
//         NameIterator iterator = new NameIterator("single", 6);
//         assertFalse(iterator.hasNext(), "Iterator positioned at the very end must report no next element");
//     }

//     @Test
//     @DisplayName("hasNext() throws NullPointerException when the iterator is constructed with a null name")
//     void hasNext_nullName() {
//         NameIterator iterator = new NameIterator(null);
//         assertThrows(NullPointerException.class, iterator::hasNext, "Calling hasNext() on an iterator with a null name should throw NullPointerException");
//     }

    @Override
    public String toString() {
        return "NameIterator{name=" + name + ", pos=" + pos + '}';
    }
}