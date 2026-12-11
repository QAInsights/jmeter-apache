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
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;

import org.apache.jorphan.gui.JMeterUIDefaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ZoomedIconsTest {
    private final ImageIcon icon = new ImageIcon(new BufferedImage(20, 10, BufferedImage.TYPE_INT_ARGB));

    @AfterEach
    void resetScale() {
        JMeterUIDefaults.INSTANCE.setScale(1.0f);
    }

    @Test
    void defaultZoomKeepsIcon() {
        assertSame(icon, ZoomedIcons.zoom(icon));
        assertNull(ZoomedIcons.zoom(null));
    }

    @Test
    void iconFollowsZoomLevel() {
        JMeterUIDefaults.INSTANCE.setScale(1.5f);
        ImageIcon zoomedIn = ZoomedIcons.zoom(icon);
        assertEquals(30, zoomedIn.getIconWidth());
        assertEquals(15, zoomedIn.getIconHeight());
        assertSame(zoomedIn, ZoomedIcons.zoom(icon), "scaled icons should be cached");

        JMeterUIDefaults.INSTANCE.setScale(0.5f);
        ImageIcon zoomedOut = ZoomedIcons.zoom(icon);
        assertEquals(10, zoomedOut.getIconWidth());
        assertEquals(5, zoomedOut.getIconHeight());
        assertEquals(11, ZoomedIcons.zoom(22));
    }
}
