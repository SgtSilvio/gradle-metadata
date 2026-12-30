package io.github.sgtsilvio.gradle.metadata

import org.gradle.api.provider.Provider
import java.util.Optional

internal fun <A : Any, B : Any, C : Any, R : Any> Provider<A>.zip(
    bProvider: Provider<B>,
    cProvider: Provider<C>,
    combiner: (A, B, C) -> R,
): Provider<R> = zip(bProvider) { a, b -> Pair(a, b) }.zip(cProvider) { (a, b), c -> combiner(a, b, c) }

internal fun <T : Any> Provider<T>.optional(): Provider<Optional<T>> =
    map { Optional.ofNullable(it) }.orElse(Optional.empty())
