package com.anpr;

import com.anpr.controller.ANPRController;

/**
 * ANPRApplication — entry point.
 *
 * Compile & run (from project root):
 *   javac -d out backend/src/main/java/com/anpr/**\/*.java
 *   java  -cp out com.anpr.ANPRApplication
 *
 * Then open: http://localhost:8080
 *
 * Or use the provided run.sh / run.bat script.
 */
public class ANPRApplication {

    public static void main(String[] args) throws Exception {
        ANPRController controller = new ANPRController();
        controller.start();
    }
}
