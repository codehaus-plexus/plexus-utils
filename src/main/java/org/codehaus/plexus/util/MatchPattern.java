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
     * Gets the source pattern for this matchpattern.
     * @return the source string without Ant or Regex pattern markers.
     * @since 3.6.0
     */
    public String getSource() {
        return regexPattern == null ? source : regexPattern;
    }

    public boolean matchPath(String str, boolean isCaseSensitive) {
        if (regexPattern != null) {
            return matchRegex(str);
        } else {
            return SelectorUtils.matchAntPathPattern(this, str, separator, isCaseSensitive);
        }
    }

    boolean matchPath(String str, char[][] strDirs, boolean isCaseSensitive) {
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

    /**
     * @since 3.6.0
     */
    public static String[] tokenizePathToString(String path, String separator) {
        List<String> ret = new ArrayList<>();
        StringTokenizer st = new StringTokenizer(path, separator);
        while (st.hasMoreTokens()) {
            ret.add(st.nextToken());
        }
        return ret.toArray(new String[0]);
    }

    static char[][] tokenizePathToCharArray(String path, String separator) {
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
     * @since 3.6.5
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
