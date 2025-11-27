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

import java.util.UUID;


public class Player implements Comparable<Player> {
    private final String id;
    private       String name;
    private       Long   score;


    public Player(final String propertyString) {
        this(propertyString.split(",")[0], propertyString.split(",")[1], Long.valueOf(propertyString.split(",")[2]));
    }
    public Player(final String name, final Long score) {
        this(UUID.randomUUID().toString(), name, score);
    }
    public Player(final String id, final String name, final Long score) {
        this.id    = id;
        this.name  = name;
        this.score = score;
    }


    @Override public int compareTo(final Player player) {
        return Long.compare(player.score, this.score);
    }

    public String toPropertyString() {
        return new StringBuilder(this.id).append(",").append(this.name).append(",").append(this.score).toString();
    }

    @Override public String toString() {
        return new StringBuilder().append("{ ")
                                  .append("\"id\"").append(":").append(id).append(",")
                                  .append("\"name\"").append(":").append(name).append(",")
                                  .append("\"score\"").append(":").append(score)
                                  .append(" }")
                                  .toString();
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public Long getScore() { return score; }
}

