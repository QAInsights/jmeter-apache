/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to you under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.jmeter.gui.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import javax.swing.JFileChooser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class FileDialogerTest {

    @TempDir
    Path tempDir;

    private Preferences prefs;

    @BeforeEach
    public void setUp() {
        prefs = Preferences.userRoot().node("/org/apache/jmeter/test/filedialoger-" + UUID.randomUUID());
    }

    @AfterEach
    public void tearDown() throws BackingStoreException {
        prefs.removeNode();
    }

    @Test
    public void writeAndReadLastDirectoryRoundTrip() {
        String dir = tempDir.toAbsolutePath().toString();
        FileDialoger.writeLastDirectory(prefs, dir);
        assertEquals(dir, FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void readLastDirectoryReturnsNullWhenUnset() {
        assertNull(FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void readLastDirectoryReturnsNullWhenDirectoryWasDeleted() throws IOException {
        Path deletedDir = Files.createDirectory(tempDir.resolve("deleted"));
        FileDialoger.writeLastDirectory(prefs, deletedDir.toAbsolutePath().toString());
        Files.delete(deletedDir);

        assertNull(FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void readLastDirectoryReturnsNullWhenPathIsRegularFile() throws IOException {
        Path regularFile = Files.createFile(tempDir.resolve("plan.jmx"));
        prefs.put("file_dialog.last_directory", regularFile.toAbsolutePath().toString());

        assertNull(FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void readLastDirectoryReturnsNullWhenPathIsBlank() {
        prefs.put("file_dialog.last_directory", "");
        assertNull(FileDialoger.readLastDirectory(prefs));

        prefs.put("file_dialog.last_directory", "   ");
        assertNull(FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void writeLastDirectoryDoesNotOverwriteWithInvalidPaths() throws IOException {
        String validDir = tempDir.toAbsolutePath().toString();
        Path regularFile = Files.createFile(tempDir.resolve("plan.jmx"));
        Path missingDir = tempDir.resolve("does-not-exist");

        FileDialoger.writeLastDirectory(prefs, validDir);
        FileDialoger.writeLastDirectory(prefs, null);
        FileDialoger.writeLastDirectory(prefs, "  ");
        FileDialoger.writeLastDirectory(prefs, missingDir.toAbsolutePath().toString());
        FileDialoger.writeLastDirectory(prefs, regularFile.toAbsolutePath().toString());

        assertEquals(validDir, FileDialoger.readLastDirectory(prefs));
    }

    @Test
    public void resolveInitialDirectoryPicksFirstExistingReadableCandidate() throws IOException {
        Path existingFile = Files.createFile(tempDir.resolve("test.jmx"));
        Path savedDir = Files.createDirectory(tempDir.resolve("saved"));
        Path fallbackDir = Files.createDirectory(tempDir.resolve("fallback"));
        String missing = tempDir.resolve("missing").toAbsolutePath().toString();

        File resolvedFile = FileDialoger.resolveInitialDirectory(
                null,
                "  ",
                missing,
                existingFile.toAbsolutePath().toString(),
                savedDir.toAbsolutePath().toString(),
                fallbackDir.toAbsolutePath().toString());
        assertEquals(existingFile.toFile(), resolvedFile);

        File resolvedSaved = FileDialoger.resolveInitialDirectory(
                missing,
                savedDir.toAbsolutePath().toString(),
                fallbackDir.toAbsolutePath().toString());
        assertEquals(savedDir.toFile(), resolvedSaved);

        File resolvedFallback = FileDialoger.resolveInitialDirectory(
                null,
                "",
                missing,
                fallbackDir.toAbsolutePath().toString());
        assertEquals(fallbackDir.toFile(), resolvedFallback);

        assertNull(FileDialoger.resolveInitialDirectory(null, "  ", missing));
    }

    @Test
    public void directoryToRememberPrefersSelectedFileParentAndRespectsOnlyDirectories() throws IOException {
        Path subDir = Files.createDirectory(tempDir.resolve("sub"));
        Path selectedFile = Files.createFile(subDir.resolve("plan.jmx"));
        JFileChooser chooser;
        try {
            chooser = new JFileChooser();
        } catch (HeadlessException e) {
            assumeFalse(GraphicsEnvironment.isHeadless(), "Headless environment does not support JFileChooser");
            throw e;
        }

        chooser.setSelectedFile(selectedFile.toFile());
        chooser.setCurrentDirectory(tempDir.toFile());
        assertEquals(subDir.toAbsolutePath().toString(), FileDialoger.directoryToRemember(chooser, false));

        chooser.setSelectedFile(subDir.toFile());
        chooser.setCurrentDirectory(tempDir.toFile());
        assertEquals(tempDir.toAbsolutePath().toString(), FileDialoger.directoryToRemember(chooser, true));

        chooser.setSelectedFile(null);
        chooser.setCurrentDirectory(tempDir.toFile());
        assertEquals(tempDir.toAbsolutePath().toString(), FileDialoger.directoryToRemember(chooser, false));
    }
}
