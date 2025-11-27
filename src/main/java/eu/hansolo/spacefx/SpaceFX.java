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

package eu.hansolo.spacefx;

import eu.hansolo.spacefx.manager.InputHandler;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

//import static com.gluonhq.attach.util.Platform.isDesktop;
import static eu.hansolo.spacefx.Config.HEIGHT;
import static eu.hansolo.spacefx.Config.WIDTH;


public class SpaceFX extends Application {
    private static final boolean IS_BROWSER = false;
    private              SpaceFXView     view;
    private              InputHandler    inputHandler;

    @Override public void init() {
        // Input handling now managed by InputHandler
    }

    @Override public void start(Stage stage) {
        view = new SpaceFXView(stage);
        Scene scene = new Scene(view, WIDTH, HEIGHT);
        //scene.getStylesheets().add(SpaceFX.class.getResource(isDesktop() ? "spacefx.css" : "spacefx-mobile.css").toExternalForm());
        scene.getStylesheets().add(SpaceFX.class.getResource("spacefx.css").toExternalForm());

        // Setup input handling via InputHandler (use the one created by view)
        inputHandler = view.getInputHandler();
        inputHandler.setupKeyboardHandlers(scene);

        //stage.setMaximized(!isDesktop());
        stage.setScene(scene);
        //if (isDesktop() { stage.setResizable(false); }
        stage.setResizable(false);
        stage.show();
    }

    @Override public void stop() {
        if (!IS_BROWSER) {
            Platform.exit();
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
