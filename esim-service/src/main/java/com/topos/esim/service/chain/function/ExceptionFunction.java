package com.topos.esim.service.chain.function;

@FunctionalInterface
public interface ExceptionFunction<T, R>  {

    R apply(T t) throws Exception;
}
