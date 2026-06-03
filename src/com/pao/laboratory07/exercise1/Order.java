package com.pao.laboratory07.exercise1;

import com.pao.laboratory07.exercise1.exceptions.CannotCancelFinalOrderException;
import com.pao.laboratory07.exercise1.exceptions.CannotRevertInitialOrderStateException;
import com.pao.laboratory07.exercise1.exceptions.OrderIsAlreadyFinalException;

import java.util.ArrayDeque;
import java.util.Deque;

public class Order {
    private OrderState state;
    private final Deque<OrderState> history = new ArrayDeque<>();

    public Order(OrderState state) {
        this.state = state;
    }

    public OrderState getState() {
        return state;
    }

    public void nextState() throws OrderIsAlreadyFinalException {
        if (state.isFinal()) {
            throw new OrderIsAlreadyFinalException();
        }
        history.push(state);
        state = state.next();
    }

    public void cancel() throws CannotCancelFinalOrderException {
        if (state.isFinal()) {
            throw new CannotCancelFinalOrderException();
        }
        history.push(state);
        state = OrderState.CANCELED;
    }

    public void undoState() throws CannotRevertInitialOrderStateException {
        if (history.isEmpty()) {
            throw new CannotRevertInitialOrderStateException();
        }
        state = history.pop();
    }
}
