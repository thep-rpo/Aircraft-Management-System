package com.uniwa.aircraftMS.utils;

import javafx.scene.Scene;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class UiUtils {

    public static void enableCtrlBackspace(Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.BACK_SPACE) {
                if (event.getTarget() instanceof TextInputControl) {
                    TextInputControl textInput = (TextInputControl) event.getTarget();
                    int caretPosition = textInput.getCaretPosition();
                    
                    if (caretPosition > 0) {
                        String text = textInput.getText().substring(0, caretPosition);
                        int deleteTo = caretPosition - 1;

                        while (deleteTo >= 0 && Character.isWhitespace(text.charAt(deleteTo))) {
                            deleteTo--;
                        }
                        
                        while (deleteTo >= 0 && !Character.isWhitespace(text.charAt(deleteTo))) {
                            deleteTo--;
                        }
                        
                        deleteTo++;

                        textInput.deleteText(deleteTo, caretPosition);
                    }
                    event.consume(); 
                }
            }
        });
    }
}