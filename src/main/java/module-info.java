module spacefx {

    // Java
    requires java.base;

    // Java-FX
    requires javafx.base;
    requires javafx.graphics;
    requires javafx.controls;
    requires javafx.media;
    //requires jpro.webapi;
    //requires one.jpro.sound;

    exports eu.hansolo.spacefx;
    exports eu.hansolo.spacefx.entity;
    exports eu.hansolo.spacefx.weapon;
    exports eu.hansolo.spacefx.effect;
    exports eu.hansolo.spacefx.bonus;
    exports eu.hansolo.spacefx.manager;
}