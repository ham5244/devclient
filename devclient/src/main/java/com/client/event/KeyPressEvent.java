package com.client.event;

/** A key pressed with no screen open. The name looks like "key.keyboard.r". */
public record KeyPressEvent(String keyName) {
}
