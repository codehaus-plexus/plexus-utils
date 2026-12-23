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

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;
import java.util.regex.Pattern;

/**
 * <p>Describes a match target for SelectorUtils.</p>
 *
 * <p>Significantly more efficient than using strings, since re-evaluation and re-tokenizing is avoided.</p>
 *
 * @author Kristian Rosenvold
 */
public final class MatchPattern {
    private final String source;

    private final String regexPattern;

    // Compiled on first use, so that an invalid expression is still reported when a path is matched
    private volatile Pattern compiledRegex;

    private final String separator;

    private final String[] tokenized;

    private final char[][] tokenizedChar;

    private MatchPattern(String source, String separator) {
        regexPattern = SelectorUtils.isRegexPrefixedPattern(source)
                ? source.substring(
                        SelectorUtils.REGEX_HANDLER_PREFIX.length(),
                        source.length() - SelectorUtils.PATTERN_HANDLER_SUFFIX.length())
                : null;
        this.source = SelectorUtils.isAntPrefixedPattern(source)
                ? source.substring(
                        SelectorUtils.ANT_HANDLER_PREFIX.length(),
                        source.length() - SelectorUtils.PATTERN_HANDLER_SUFFIX.length())
                : source;
        this.separator = separator;
        tokenized = tokenizePathToString(this.source, separator);
        tokenizedChar = new char[tokenized.length][];
        for (int i = 0; i < tokenized.length; i++) {
            tokenizedChar[i] = tokenized[i].toCharArray();
        }
    }

    /**
     * Gets the source pattern for this match pattern.
     * @return the source string without Ant or Regex pattern markers.
     */
    public String getSource() {
        return regexPattern == null ? source : regexPattern;
    }

    /**
     * <p>Checks whether a path matches this pattern.</p>
     *
     * <p>For an Ant pattern, the pattern and the path must agree on a leading separator: {@code **}{@code /*.txt}
     * does not match {@code /a.txt}. {@link #matchPath(String, char[][], boolean)} and
     * {@link MatchPatterns#matches(String, boolean)} ignore a leading separator.</p>
     *
     * @param str the path to match
     * @param isCaseSensitive whether Ant pattern segments are compared case sensitively
     * @return {@code true} if the path matches this pattern
     */
    public boolean matchPath(String str, boolean isCaseSensitive) {
        if (regexPattern != null) {
            return matchRegex(str);
        } else {
            return SelectorUtils.matchAntPathPattern(this, str, separator, isCaseSensitive);
        }
    }

    /**
     * <p>Checks whether a path that is already split into segments matches this pattern. This gives the same
     * result as {@link MatchPatterns#matches(String, char[][], boolean)} for a set that holds only this
     * pattern.</p>
     *
     * <p>For an Ant pattern only {@code strDirs} is compared, so a leading separator in the pattern or in the
     * path is ignored: {@code **}{@code /*.txt} matches both {@code a.txt} and {@code /a.txt}. For a regex
     * pattern only {@code str} is used.</p>
     *
     * @param str the path to match
     * @param strDirs the segments of {@code str}, as returned by {@link #tokenizePathToCharArray(String, String)}
     * @param isCaseSensitive whether Ant pattern segments are compared case sensitively
     * @return {@code true} if the path matches this pattern
     * @since 4.3.1
     */
    public boolean matchPath(String str, char[][] strDirs, boolean isCaseSensitive) {
        if (regexPattern != null) {
            return matchRegex(str);
        } else {
            return SelectorUtils.matchAntPathPattern(getTokenizedPathChars(), strDirs, isCaseSensitive);
        }
    }

    private boolean matchRegex(String str) {
        Pattern pattern = compiledRegex;
        if (pattern == null) {
            pattern = Pattern.compile(regexPattern);
            compiledRegex = pattern;
        }
        return pattern.matcher(str).matches();
    }

    public boolean matchPatternStart(String str, boolean isCaseSensitive) {
        if (regexPattern != null) {
            // FIXME: ICK! But we can't do partial matches for regex, so we have to reserve judgement until we have
            // a file to deal with, or we can definitely say this is an exclusion...
            return true;
        } else {
            String altStr = str.replace('\\', '/');

            return SelectorUtils.matchAntPathPatternStart(this, str, separator, isCaseSensitive)
                    || SelectorUtils.matchAntPathPatternStart(this, altStr, "/", isCaseSensitive);
        }
    }

    public String[] getTokenizedPathString() {
        return tokenized;
    }

    public char[][] getTokenizedPathChars() {
        return tokenizedChar;
    }

    public boolean startsWith(String string) {
        return source.startsWith(string);
    }

    public static String[] tokenizePathToString(String path, String separator) {
        List<String> ret = new ArrayList<>();
        StringTokenizer st = new StringTokenizer(path, separator);
        while (st.hasMoreTokens()) {
            ret.add(st.nextToken());
        }
        return ret.toArray(new String[0]);
    }

    /**
     * Splits a path into segments for {@link #matchPath(String, char[][], boolean)} and
     * {@link MatchPatterns#matches(String, char[][], boolean)}. Empty segments are dropped, so a leading,
     * trailing or repeated separator does not produce a segment.
     *
     * @param path the path to split
     * @param separator the separator characters, as for {@link #tokenizePathToString(String, String)}
     * @return the segments of the path
     * @since 4.3.1
     */
    public static char[][] tokenizePathToCharArray(String path, String separator) {
        String[] tokenizedName = tokenizePathToString(path, separator);
        char[][] tokenizedNameChar = new char[tokenizedName.length][];
        for (int i = 0; i < tokenizedName.length; i++) {
            tokenizedNameChar[i] = tokenizedName[i].toCharArray();
        }
        return tokenizedNameChar;
    }

    public static MatchPattern fromString(String source) {
        return new MatchPattern(source, File.separator);
    }

    /**
     * Creates a pattern whose path segments are separated by {@code separator} instead of
     * {@link File#separator}. Use it to match paths that do not follow the conventions of the
     * running platform, such as {@code /}-separated names on Windows.
     *
     * @param source the pattern, optionally wrapped in {@code %ant[...]} or {@code %regex[...]}
     * @param separator the separator used by the pattern and by the paths it is matched against
     * @return the pattern
     * @since 4.2.1
     */
    public static MatchPattern fromString(String source, String separator) {
        return new MatchPattern(source, separator);
    }

    /**
     * Describes the pattern as it was parsed: {@code %regex[...]} with the regular expression for a regex
     * pattern, otherwise the list of path segments the pattern was split into, such as {@code [some, ABC*]}.
     * A pattern written with a different separator than the one it was created with shows up as one segment.
     *
     * @return the parsed form of the pattern
     */
    @Override
    public String toString() {
        return regexPattern == null
                ? Arrays.toString(tokenized)
                : SelectorUtils.REGEX_HANDLER_PREFIX + regexPattern + SelectorUtils.PATTERN_HANDLER_SUFFIX;
    }
}
