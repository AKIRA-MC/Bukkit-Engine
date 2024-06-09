package fr.akiramc.bukkit.util;

import java.util.Objects;

/**
 * Represents an operation that accepts four input arguments and returns no result. This is the four-arity
 * specialization of {@link java.util.function.Consumer}.
 *
 * @param <T> The type of the first argument to the operation
 * @param <U> The type of the second argument to the operation
 * @param <V> The type of the third argument to the operation
 * @param <W> The type of the fourth argument to the operation
 */
@FunctionalInterface
public interface QuadConsumer<T, U, V, W> {
    void accept(T t, U u, V v, W w);

    default QuadConsumer<T, U, V, W> andThen(QuadConsumer<? super T, ? super U, ? super V, ? super W> after) {
        Objects.requireNonNull(after);
        return (T t, U u, V v, W w) -> {
            accept(t, u, v, w);
            after.accept(t, u, v, w);
        };
    }
}