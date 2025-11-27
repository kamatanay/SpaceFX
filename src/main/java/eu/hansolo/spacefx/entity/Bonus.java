/*
 * Copyright (c) 2020 by Gerrit Grunwald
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

package eu.hansolo.spacefx.entity;

import javafx.scene.image.Image;


public abstract class Bonus extends Sprite {
    protected final double  xVariation   = 2;
    protected final double  minSpeedY    = 2;
    protected final double  minRotationR = 0.1;
    public          double  imgCenterX;
    public          double  imgCenterY;
    public          double  cX;
    public          double  cY;
    public          double  rot;
    protected       boolean rotateRight;
    protected       double  vYVariation;

    public Bonus(final Image image) {
        super(image);
    }
}

