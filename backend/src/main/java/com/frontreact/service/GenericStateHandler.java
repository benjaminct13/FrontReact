package com.frontreact.service;

import com.frontreact.domain.SimulationSession;
import com.frontreact.exception.NotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

@Component
@Transactional
public class GenericStateHandler {

    public <T, R> List<R> listStates(
        String sessionId,
        SessionValidator sessionValidator,
        Function<String, List<T>> finderBySessionId,
        Function<T, R> mapper
    ) {
        SimulationSession session = sessionValidator.requireSession(sessionId);
        return finderBySessionId.apply(session.getId()).stream().map(mapper).toList();
    }

    public static class ToggleSpec<T, R> {
        public final BiFunction<String, String, Optional<T>> finderBySessionIdAndKey;
        public final BiConsumer<T, Boolean> setActive;
        public final java.util.function.UnaryOperator<T> saveFunction;
        public final Function<T, R> mapper;
        public final String notFoundMessage;

        public ToggleSpec(
            BiFunction<String, String, Optional<T>> finderBySessionIdAndKey,
            BiConsumer<T, Boolean> setActive,
            java.util.function.UnaryOperator<T> saveFunction,
            Function<T, R> mapper,
            String notFoundMessage
        ) {
            this.finderBySessionIdAndKey = finderBySessionIdAndKey;
            this.setActive = setActive;
            this.saveFunction = saveFunction;
            this.mapper = mapper;
            this.notFoundMessage = notFoundMessage;
        }
    }

    public <T, R> R toggleState(
        String sessionId,
        SessionValidator sessionValidator,
        ToggleSpec<T, R> spec,
        String key,
        boolean isActive
    ) {
        sessionValidator.requireSession(sessionId);
        T state = spec.finderBySessionIdAndKey.apply(sessionId, key)
            .orElseThrow(() -> new NotFoundException(spec.notFoundMessage));
        spec.setActive.accept(state, isActive);
        T saved = spec.saveFunction.apply(state);
        return spec.mapper.apply(saved);
    }
}
