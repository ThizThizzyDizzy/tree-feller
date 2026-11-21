package com.thizthizzydizzy.treefeller.core.identifier;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/** Marks resource identifiers without treating ordinary user strings as registry keys. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Identifier{
    IdentifierType value();
}
