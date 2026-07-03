package com.uniwa.aircraftMS.utils;

import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class UiUtils {
	
	private static double xOffset = 0;
    private static double yOffset = 0;
    
    public static void makeDraggable(Stage stage, javafx.scene.Node titleBar) {
        titleBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        titleBar.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });
    }

    public static void enableCtrlBackspace(TextInputControl... fields) {
        for (TextInputControl field : fields) {
            field.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.BACK_SPACE) {
                    int caretPosition = field.getCaretPosition();
                    
                    if (caretPosition > 0) {
                        String text = field.getText();
                        int deleteTo = caretPosition - 1;

                        while (deleteTo >= 0 && Character.isWhitespace(text.charAt(deleteTo))) {
                            deleteTo--;
                        }
                        
                        while (deleteTo >= 0 && !Character.isWhitespace(text.charAt(deleteTo))) {
                            deleteTo--;
                        }
                        
                        deleteTo++;

                        field.deleteText(deleteTo, caretPosition);
                    }
                    event.consume(); 
                }
            });
        }
    }
}