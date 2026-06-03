package io.home.test.util;

import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class W {
    public static <T> Supplier<T> trace(Supplier<T> f) { return f; }
    public static <T> Consumer<T> trace(Consumer<T> f) { return f; }
    public static Runnable trace(Runnable f) { return f; }
    public static <T> Future<T> trace(Future<T> f) { return f; }
    public static <T, R> Function<T, R> trace(Function<T, R> f) { return f; }
}
