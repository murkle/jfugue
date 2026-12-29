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

package org.jfugue.pattern;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * File I/O helpers for saving and loading {@link Pattern} files on desktop JVMs,
 * separated from core {@link Pattern} for web/GWT compatibility.
 */
public final class PatternIO {

    private PatternIO() {
    }

    public static Pattern save(Pattern pattern, File file) throws IOException {
        return save(pattern, file, (String) null);
    }

    public static Pattern save(Pattern pattern, File file, String... comments) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        if (comments != null && comments.length > 0 && comments[0] != null) {
            writer.write("# \n");
            for (String comment : comments) {
                writer.write("# ");
                writer.write(comment);
                writer.write("\n");
            }
            writer.write("# \n\n");
        }
        writer.write(pattern.toString());
        writer.close();
        return pattern;
    }

    public static Pattern load(File file) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        Pattern pattern = new Pattern();
        String line = null;
        while ((line = reader.readLine()) != null) {
            if (!line.startsWith("#")) {
                pattern.add(line);
            }
        }
        reader.close();
        return pattern;
    }
}
