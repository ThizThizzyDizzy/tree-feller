package com.thizthizzydizzy.treefeller.core.config;
public interface ISpecialConfigObject{
    public Object asSimplified();
    /** Validate native identity after an object-form definition has been populated. */
    default void validate(){}
}
