package org.codehaus.plexus.util;

/*
 * Copyright The Codehaus Foundation.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import java.util.regex.PatternSyntaxException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <p>MatchPatternTest class.</p>
 *
 * @author Kristian Rosenvold
 * @since 3.4.0
 */
class MatchPatternTest {

    @Test
    void getSource() {
        MatchPattern mp = MatchPattern.fromString("ABC*");
        assertEquals("ABC*", mp.getSource());
        mp = MatchPattern.fromString("%ant[some/ABC*]");
        assertEquals("some/ABC*", mp.getSource());
        mp = MatchPattern.fromString("%regex[[ABC].*]");
        assertEquals("[ABC].*", mp.getSource());
    }

    @Test
    void matchPath() {
        MatchPattern mp = MatchPattern.fromString("ABC*");
        assertTrue(mp.matchPath("ABCD", true));
    }

    @Test
    void invalidRegexFailsOnEveryMatch() {
        MatchPattern mp = MatchPattern.fromString("%regex[(]");

        assertThrows(PatternSyntaxException.class, () -> mp.matchPath("a", true));
        assertThrows(PatternSyntaxException.class, () -> mp.matchPath("a", true));
    }

    /**
     * @see <a href="https://github.com/codehaus-plexus/plexus-utils/issues/63">Issue #63</a>
     */
    @Test
    void matchPatternStart() {
        MatchPattern mp = MatchPattern.fromString("ABC*");

        assertTrue(mp.matchPatternStart("ABCD", true));
        assertFalse(mp.matchPatternStart("AbCD", true));

        assertTrue(mp.matchPatternStart("ABCD", false));
        assertTrue(mp.matchPatternStart("AbCD", false));

        assertFalse(mp.matchPatternStart("XXXX", true));
        assertFalse(mp.matchPatternStart("XXXX", false));
    }

    @Test
    void tokenizePathToString() {
        String[] expected = {"hello", "world"};
        String[] actual = MatchPattern.tokenizePathToString("hello/world", "/");
        assertArrayEquals(expected, actual);

        actual = MatchPattern.tokenizePathToString("/hello/world", "/");
        assertArrayEquals(expected, actual);

        actual = MatchPattern.tokenizePathToString("/hello/world/", "/");
        assertArrayEquals(expected, actual);
    }

    @Test
    void fromStringWithSeparator() {
        MatchPattern mp = MatchPattern.fromString("a;b;*", ";");
        assertArrayEquals(new String[] {"a", "b", "*"}, mp.getTokenizedPathString());
        assertTrue(mp.matchPath("a;b;c", true));
        assertFalse(mp.matchPath("a;c;c", true));
    }

    @Test
    void matchPatternStartUsesPatternSeparator() {
        MatchPattern mp = MatchPattern.fromString("a;b;**", ";");
        assertTrue(mp.matchPatternStart("a;b", true));
        assertFalse(mp.matchPatternStart("a;c", true));
    }

    @Test
    void toStringShowsParsedPattern() {
        assertEquals("[ABC*]", MatchPattern.fromString("ABC*").toString());
        assertEquals(
                "[some, ABC*]", MatchPattern.fromString("%ant[some/ABC*]", "/").toString());
        assertEquals("[some/ABC*]", MatchPattern.fromString("some/ABC*", ";").toString());
        assertEquals(
                "%regex[[ABC].*]", MatchPattern.fromString("%regex[[ABC].*]").toString());
    }

    @Test
    void tokenizedMatchPathIgnoresLeadingSeparator() {
        MatchPattern relative = MatchPattern.fromString("**/*Name", "/");
        assertTrue(relative.matchPath("/testName", MatchPattern.tokenizePathToCharArray("/testName", "/"), true));
        assertFalse(relative.matchPath("/testName", true));

        MatchPattern absolute = MatchPattern.fromString("/abs/**", "/");
        assertTrue(absolute.matchPath("abs/x", MatchPattern.tokenizePathToCharArray("abs/x", "/"), true));
        assertFalse(absolute.matchPath("abs/x", true));
    }

    @Test
    void tokenizedMatchPathAgreesWithMatchPatterns() {
        MatchPatterns patterns = MatchPatterns.withSeparator("/", "**/*Name", "%regex[.*\\.java]");
        for (String name : new String[] {"testName", "/testName", "/a/b/C.java", "a/other.txt"}) {
            char[][] tokens = MatchPattern.tokenizePathToCharArray(name, "/");
            boolean any = false;
            for (MatchPattern pattern : patterns.getPatterns()) {
                any |= pattern.matchPath(name, tokens, true);
            }
            assertEquals(patterns.matches(name, true), any, name);
        }
    }

    @Test
    void tokenizePathToCharArray() {
        for (String path : new String[] {"hello/world", "/hello/world", "/hello/world/", "hello//world"}) {
            String[] expected = MatchPattern.tokenizePathToString(path, "/");
            char[][] actual = MatchPattern.tokenizePathToCharArray(path, "/");
            assertEquals(expected.length, actual.length, path);
            for (int i = 0; i < expected.length; i++) {
                assertEquals(expected[i], new String(actual[i]), path);
            }
        }
    }
}
