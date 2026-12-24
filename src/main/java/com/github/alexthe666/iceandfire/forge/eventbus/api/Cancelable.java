package com.github.alexthe666.iceandfire.forge.eventbus.api;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Inherited
public @interface Cancelable {
}
