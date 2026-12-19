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

import java.awt.Component;
import java.io.File;
import java.util.Arrays;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileFilter;

import org.apache.jmeter.gui.GuiPackage;
import org.apache.jmeter.gui.JMeterFileFilter;
import org.apache.jorphan.util.StringUtilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class implementing a file open dialogue
 */
public final class FileDialoger {
    private static final String LAST_DIR_PREFS_KEY = "file_dialog.last_directory"; //$NON-NLS-1$

    /**
     * The last directory visited by the user while choosing Files.
     */
    private static String lastJFCDirectory = null;

    private static boolean preferencesLoaded = false;

    private static JFileChooser jfc;

    private static final Logger LOG = LoggerFactory.getLogger(FileDialoger.class);

    /**
     * Prevent instantiation of utility class.
     */
    private FileDialoger() {
    }

    /**
     * Prompts the user to choose a file or a directory from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     */
    public static JFileChooser promptToOpenFile() {
        return promptToOpenFile((String)null);
    }

    /**
     * Prompts the user to choose a file or a directory from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     * @param existingFileName The name of a file with path. If the filename points
     *             to an existing file, the directory in which it lies, will be used
     *             as the starting point for the returned JFileChooser.
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     */
    public static JFileChooser promptToOpenFile(String existingFileName) {
        return promptToOpenFile(new String[0], existingFileName);
    }

    /**
     * Prompts the user to choose a file or a directory from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     * @param existingFileName The name of a file with path. If the filename points
     *             to an existing file, the directory in which it lies, will be used
     *             as the starting point for the returned JFileChooser.
     * @param onlyDirectories If true, only directories are displayed in the FileChooser
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     */
    public static JFileChooser promptToOpenFile(String existingFileName, boolean onlyDirectories) {
        return promptToOpenFile(new String[0], existingFileName, onlyDirectories);
    }


    /**
     * Prompts the user to choose a file or a directory from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     * @param exts The list of allowed file extensions. If empty, any
     *             file extension is allowed
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     */
    public static JFileChooser promptToOpenFile(String[] exts) {
        return promptToOpenFile(exts, null);
    }

    /**
     * Prompts the user to choose a file or a directory from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     * @param exts The list of allowed file extensions. If empty, any
     *             file extension is allowed
     * @param existingFileName The name of a file with path. If the filename points
     *             to an existing file, the directory in which it lies, will be used
     *             as the starting point for the returned JFileChooser.
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     */
    public static JFileChooser promptToOpenFile(String[] exts, String existingFileName) {
        return promptToOpenFile(exts, existingFileName, false);
    }

    /**
    * Prompts the user to choose a file or a directory from their filesystems for our own
    * devious uses. This method maintains the last directory the user visited
    * before dismissing the dialog. This does NOT imply they actually chose a
    * file from that directory, only that they closed the dialog there. It is
    * the caller's responsibility to check to see if the selected file is
    * non-null.
    * @param exts The list of allowed file extensions. If empty, any
    *             file extension is allowed
    * @param existingFileName The name of a file with path. If the filename points
    *             to an existing file, the directory in which it lies, will be used
    *             as the starting point for the returned JFileChooser.
     * @param onlyDirectories If true, only directories are displayed in the FileChooser
    *
    * @return the JFileChooser that interacted with the user, after they are
    *         finished using it - null if no file was chosen
    */
    public static JFileChooser promptToOpenFile(String[] exts, String existingFileName, boolean onlyDirectories) {
        return promptToOpenFile(GuiPackage.getInstance().getMainFrame(), exts, existingFileName, onlyDirectories);
    }

    /**
    * Prompts the user to choose a file or a directory from their filesystems for our own
    * devious uses. This method maintains the last directory the user visited
    * before dismissing the dialog. This does NOT imply they actually chose a
    * file from that directory, only that they closed the dialog there. It is
    * the caller's responsibility to check to see if the selected file is
    * non-null.
    * @param parentComponent Component parent of current element
    * @param exts The list of allowed file extensions. If empty, any
    *             file extension is allowed
    * @param existingFileName The name of a file with path. If the filename points
    *             to an existing file, the directory in which it lies, will be used
    *             as the starting point for the returned JFileChooser.
    * @param onlyDirectories If true, only directories are displayed in the FileChooser
    *
    * @return the JFileChooser that interacted with the user, after they are
    *         finished using it - null if no file was chosen
    */
    public static JFileChooser promptToOpenFile(Component parentComponent, String[] exts, String existingFileName, boolean onlyDirectories) {
        JFileChooser chooser = getFileChooser();
        if (onlyDirectories) {
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        } else {
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        }
        setCurrentDirOnJFC(chooser, existingFileName, getLastJFCDirectory(), System.getProperty("user.dir"));
        clearFileFilters(chooser);
        if (exts != null && exts.length > 0) {
            JMeterFileFilter currentFilter = new JMeterFileFilter(exts);
            chooser.addChoosableFileFilter(currentFilter);
            chooser.setAcceptAllFileFilterUsed(true);
            chooser.setFileFilter(currentFilter);
        }
        int retVal = chooser.showOpenDialog(parentComponent);
        if (retVal == JFileChooser.APPROVE_OPTION) {
            String rememberedDir = directoryToRemember(chooser, onlyDirectories);
            if (rememberedDir != null) {
                setLastJFCDirectory(rememberedDir);
            }
            return chooser;
        }
        File currentDir = chooser.getCurrentDirectory();
        if (currentDir != null) {
            lastJFCDirectory = currentDir.getAbsolutePath();
            preferencesLoaded = true;
        }
        return null;
    }

    private static void setCurrentDirOnJFC(JFileChooser chooser, String... dirNames) {
        File initialDir = resolveInitialDirectory(dirNames);
        if (initialDir != null) {
            chooser.setCurrentDirectory(initialDir);
            return;
        }
        LOG.info("No valid initial directory found for: {}",
                    Arrays.asList(dirNames));
        chooser.setCurrentDirectory(null);
    }

    static File resolveInitialDirectory(String... dirNames) {
        for (String dirName : dirNames) {
            if (StringUtilities.isBlank(dirName)) {
                continue;
            }
            File possibleDir = new File(dirName);
            if (possibleDir.exists() && possibleDir.canRead()) {
                return possibleDir;
            }
        }
        return null;
    }

    static String directoryToRemember(JFileChooser chooser, boolean onlyDirectories) {
        if (!onlyDirectories) {
            File selected = chooser.getSelectedFile();
            if (selected != null) {
                File parent = selected.getAbsoluteFile().getParentFile();
                if (parent != null && parent.isDirectory()) {
                    return parent.getAbsolutePath();
                }
            }
        }
        File currentDir = chooser.getCurrentDirectory();
        return currentDir != null ? currentDir.getAbsolutePath() : null;
    }

    static boolean isValidDirectory(String path) {
        if (StringUtilities.isBlank(path)) {
            return false;
        }
        File dir = new File(path);
        return dir.isDirectory() && dir.canRead();
    }

    static String readLastDirectory(Preferences prefs) {
        String saved = prefs.get(LAST_DIR_PREFS_KEY, null);
        return isValidDirectory(saved) ? saved : null;
    }

    static void writeLastDirectory(Preferences prefs, String directory) {
        if (isValidDirectory(directory)) {
            prefs.put(LAST_DIR_PREFS_KEY, directory);
        }
    }

    private static String loadLastDirectoryFromPreferences() {
        try {
            Preferences prefs = Preferences.userNodeForPackage(FileDialoger.class);
            return readLastDirectory(prefs);
        } catch (SecurityException | IllegalStateException e) {
            LOG.warn("Could not restore last directory from preferences", e);
            return null;
        }
    }

    private static void saveLastDirectoryToPreferences(String directory) {
        if (!isValidDirectory(directory)) {
            return;
        }
        try {
            Preferences prefs = Preferences.userNodeForPackage(FileDialoger.class);
            writeLastDirectory(prefs, directory);
            prefs.flush();
        } catch (BackingStoreException | SecurityException | IllegalStateException e) {
            LOG.warn("Could not save last directory to preferences", e);
        }
    }

    private static JFileChooser getFileChooser() {
        if (jfc == null) {
            jfc = new JFileChooser();
        }
        return jfc;
    }

    private static void clearFileFilters(JFileChooser chooser) {
        FileFilter[] filters = chooser.getChoosableFileFilters();
        for (FileFilter filter : filters) {
            chooser.removeChoosableFileFilter(filter);
        }
    }

    /**
     * Prompts the user to choose a file from their filesystems for our own
     * devious uses. This method maintains the last directory the user visited
     * before dismissing the dialog. This does NOT imply they actually chose a
     * file from that directory, only that they closed the dialog there. It is
     * the caller's responsibility to check to see if the selected file is
     * non-null.
     * @param filename  The name of a file with path. If the filename points
     *             to an existing file, the directory in which it lies, will be used
     *             as the starting point for the returned JFileChooser.
     *
     * @return the JFileChooser that interacted with the user, after they are
     *         finished using it - null if no file was chosen
     * @see #promptToOpenFile()
     */
    public static JFileChooser promptToSaveFile(String filename) {
        return promptToSaveFile(filename, null);
    }

    /**
     * Get a JFileChooser with a new FileFilter.
     *
     * @param filename file name
     * @param extensions list of extensions
     * @return the FileChooser - null if no file was chosen
     */
    public static JFileChooser promptToSaveFile(String filename, String[] extensions) {
        JFileChooser chooser = getFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        String lastDir = getLastJFCDirectory();
        setCurrentDirOnJFC(chooser, lastDir, System.getProperty("user.dir", "")); //$NON-NLS-1$ //$NON-NLS-2$
        File currentDir = chooser.getCurrentDirectory();
        String baseDir = currentDir != null ? currentDir.getAbsolutePath() : lastDir;
        String ext = ".jmx";//$NON-NLS-1$
        if (filename != null) {
            chooser.setDialogTitle(filename);
            chooser.setSelectedFile(filename.lastIndexOf(File.separator) > 0 ?
                    new File(filename) :
                    new File(baseDir, filename));
            int i = -1;
            if ((i = filename.lastIndexOf('.')) > -1) {//$NON-NLS-1$
                ext = filename.substring(i);
            }
        }
        clearFileFilters(chooser);
        if (extensions != null) {
            chooser.addChoosableFileFilter(new JMeterFileFilter(extensions));
        } else {
            chooser.addChoosableFileFilter(new JMeterFileFilter(new String[] { ext }));
        }

        int retVal = chooser.showSaveDialog(GuiPackage.getInstance().getMainFrame());
        chooser.setDialogTitle(null);
        if (retVal == JFileChooser.APPROVE_OPTION) {
            String rememberedDir = directoryToRemember(chooser, false);
            if (rememberedDir != null) {
                setLastJFCDirectory(rememberedDir);
            }
            return chooser;
        }
        File updatedDir = chooser.getCurrentDirectory();
        if (updatedDir != null) {
            lastJFCDirectory = updatedDir.getAbsolutePath();
            preferencesLoaded = true;
        }
        return null;
    }

    /**
     *
     * @return The last directory visited by the user while choosing Files
     */
    public static String getLastJFCDirectory() {
        if (!preferencesLoaded) {
            preferencesLoaded = true;
            if (lastJFCDirectory == null) {
                lastJFCDirectory = loadLastDirectoryFromPreferences();
            }
        }
        return lastJFCDirectory;
    }

    /**
     *
     * @param lastJFCDirectory The last directory visited by the user while choosing Files
     */
    public static void setLastJFCDirectory(String lastJFCDirectory) {
        FileDialoger.lastJFCDirectory = lastJFCDirectory;
        preferencesLoaded = true;
        saveLastDirectoryToPreferences(lastJFCDirectory);
    }
}
