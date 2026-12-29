/*
 * JFugue, an Application Programming Interface (API) for Music Programming
 * http://www.jfugue.org
 *
 * Copyright (C) 2003-2014 David Koelle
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

package org.jfugue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.Test;

/**
 * Verifies that {@code jfugue-core} uses only portable JRE APIs compatible with GWT
 * and other web/mobile transpilers.
 */
public class PortableApiTest {

    private static final Set<String> ALLOWED_IMPORTS = new HashSet<String>(Arrays.asList(
            "java.util.ArrayList",
            "java.util.Arrays",
            "java.util.Collections",
            "java.util.Comparator",
            "java.util.HashMap",
            "java.util.Iterator",
            "java.util.LinkedHashMap",
            "java.util.List",
            "java.util.Map",
            "java.util.Set",
            "java.util.TreeMap"
    ));

    private static final List<String> FORBIDDEN = Arrays.asList(
            "StringTokenizer",
            "java.util.regex",
            ".split(",
            ".matches(",
            "replaceAll(",
            "replaceFirst(",
            "String.format(",
            "Thread.",
            "synchronized",
            "javax.",
            "java.io.",
            "java.net.",
            "java.util.concurrent",
            "java.util.logging",
            "ResourceBundle",
            "Class.forName",
            "getDeclared",
            "System.getProperty",
            "com.google.gwt",
            "Math.rint(",
            "Math.hypot(",
            "Math.tanh(",
            "Math.log10("
    );

    @Test
    public void coreSourcesUseOnlyPortableApis() throws IOException {
        Path root = Paths.get("src/main/java");
        assertTrue("Expected src/main/java in jfugue-core", Files.isDirectory(root));

        List<String> problems = new ArrayList<String>();
        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> files = new ArrayList<Path>();
            walk.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
            for (Path file : files) {
                byte[] raw = Files.readAllBytes(file);
                for (byte b : raw) {
                    if (b == 0) {
                        problems.add(root.relativize(file) + ": contains NUL byte");
                        break;
                    }
                }
                List<String> lines = Arrays.asList(new String(raw, StandardCharsets.UTF_8).split("\n"));
                boolean inBlockComment = false;
                for (int i = 0; i < lines.size(); i++) {
                    String line = lines.get(i).trim();
                    if (inBlockComment) {
                        if (line.contains("*/")) {
                            inBlockComment = false;
                        }
                        continue;
                    }
                    if (line.startsWith("/*")) {
                        if (!line.contains("*/")) {
                            inBlockComment = true;
                        }
                        continue;
                    }
                    if (line.startsWith("//") || line.isEmpty()) {
                        continue;
                    }
                    int lineComment = line.indexOf("//");
                    if (lineComment >= 0) {
                        line = line.substring(0, lineComment).trim();
                    }
                    String location = root.relativize(file) + ":" + (i + 1) + ": ";
                    if (line.startsWith("import ")) {
                        String imported = line.substring(7, line.length() - 1).trim();
                        if (!imported.startsWith("org.jfugue.")
                                && !imported.startsWith("org.staccato.")
                                && !ALLOWED_IMPORTS.contains(imported)) {
                            problems.add(location + line);
                        }
                        continue;
                    }
                    for (String forbidden : FORBIDDEN) {
                        int idx = line.indexOf(forbidden);
                        if (idx >= 0) {
                            if (forbidden.startsWith("Math.")
                                    && idx > 0
                                    && Character.isJavaIdentifierPart(line.charAt(idx - 1))) {
                                continue;
                            }
                            if (forbidden.equals(".split(") && line.contains("StaccatoUtil.split(")) {
                                continue;
                            }
                            if (forbidden.equals(".matches(")
                                    && !line.contains("Pattern")
                                    && !line.contains("Matcher")
                                    && !line.contains("\"")) {
                                continue;
                            }
                            problems.add(location + line);
                        }
                    }
                }
            }
        }
        assertEquals("", String.join("\n", problems));
    }

    @Test
    public void gwtModuleDescriptorsPresent() {
        assertTrue(Files.isRegularFile(Paths.get("src/main/resources/org/jfugue/JFugue.gwt.xml")));
        assertTrue(Files.isRegularFile(Paths.get("src/main/resources/org/staccato/Staccato.gwt.xml")));
    }
}
