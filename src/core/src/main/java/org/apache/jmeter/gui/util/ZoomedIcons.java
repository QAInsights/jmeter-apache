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

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.ImageIcon;
import javax.swing.JTree;
import javax.swing.UIManager;

import org.apache.jorphan.gui.JMeterUIDefaults;
import org.apiguardian.api.API;

/**
 * Scales bitmap icons with the zoom level of the UI.
 */
@API(since = "6.0", status = API.Status.INTERNAL)
public final class ZoomedIcons {
    /** Icon sets are stored in folders like {@code toolbar/22x22}. */
    private static final Pattern SIZE_FOLDER = Pattern.compile("/\\d+x\\d+/");
    private static final String LARGE_SIZE_FOLDER = "/48x48/";

    private static final Map<ImageIcon, ImageIcon> CACHE = new WeakHashMap<>();
    private static float cacheScale = 1.0f;

    private ZoomedIcons() {
    }

    /**
     * Returns the icon scaled to the current zoom level.
     * @param icon icon in its size for the default zoom level, might be {@code null}
     * @return the scaled icon, or the input icon when the zoom level is the default one
     */
    public static ImageIcon zoom(ImageIcon icon) {
        float scale = JMeterUIDefaults.INSTANCE.getScale();
        if (icon == null || Math.abs(scale - 1.0f) <= 0.01f
                || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0) {
            return icon;
        }
        synchronized (CACHE) {
            if (Float.compare(cacheScale, scale) != 0) {
                CACHE.clear();
                cacheScale = scale;
            }
            return CACHE.computeIfAbsent(icon, k -> scale(k, scale));
        }
    }

    /**
     * Returns the size that an icon of the given size has at the current zoom level.
     * @param size size at the default zoom level
     * @return size at the current zoom level
     */
    public static int zoom(int size) {
        return Math.max(1, Math.round(size * JMeterUIDefaults.INSTANCE.getScale()));
    }

    /**
     * Keeps the rows of the tree at least as high as its icons at the current zoom level.
     * It should be called every time the look and feel or the zoom level changes.
     * @param tree tree to configure
     * @param iconHeight height of the icons at the default zoom level
     */
    public static void fitTreeRows(JTree tree, int iconHeight) {
        int rowHeight = UIManager.getInt(JMeterUIDefaults.TREE_ROW_HEIGHT);
        // The look and feel computes the height for each row when rowHeight is not positive
        tree.setRowHeight(rowHeight > 0 ? Math.max(rowHeight, zoom(iconHeight)) : 0);
    }

    private static ImageIcon scale(ImageIcon icon, float scale) {
        int width = Math.max(1, Math.round(icon.getIconWidth() * scale));
        int height = Math.max(1, Math.round(icon.getIconHeight() * scale));
        Image source = icon.getImage();
        if (scale > 1.0f) {
            // Enlarging a small bitmap is blurry, so prefer the larger variant of the icon
            ImageIcon large = loadLargeVariant(icon);
            if (large != null) {
                source = large.getImage();
            }
        }
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }
        ImageIcon result = new ImageIcon(image);
        result.setDescription(icon.getDescription());
        return result;
    }

    private static ImageIcon loadLargeVariant(ImageIcon icon) {
        // ImageIcon(URL) uses the URL as the description
        String description = icon.getDescription();
        if (description == null) {
            return null;
        }
        Matcher matcher = SIZE_FOLDER.matcher(description);
        if (!matcher.find()) {
            return null;
        }
        try {
            ImageIcon large = new ImageIcon(new URL(matcher.replaceFirst(LARGE_SIZE_FOLDER)));
            return large.getIconWidth() > icon.getIconWidth() ? large : null;
        } catch (MalformedURLException e) {
            return null;
        }
    }
}
