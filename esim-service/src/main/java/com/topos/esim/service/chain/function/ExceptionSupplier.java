package com.topos.esim.service.chain.function;

@FunctionalInterface
public interface ExceptionSupplier<T>  {
    T get() throws Exception;
}
