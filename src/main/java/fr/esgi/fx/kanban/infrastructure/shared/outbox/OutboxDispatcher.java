package fr.esgi.fx.kanban.infrastructure.shared.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.fx.kanban.application.task.listeners.TaskAssignedListener;
import fr.esgi.fx.kanban.domain.task.events.TaskAssignedEvent;

/**
 * Routes an {@link OutboxRow} to the right listener based on its {@code type}.
 * Adding a new event type means: register the listener in the constructor +
 * add a new case to the switch. The relay knows nothing about specific event types.
 */
public final class OutboxDispatcher {

    private final ObjectMapper objectMapper;
    private final TaskAssignedListener taskAssignedListener;

    public OutboxDispatcher(ObjectMapper objectMapper, TaskAssignedListener taskAssignedListener) {
        this.objectMapper = objectMapper;
        this.taskAssignedListener = taskAssignedListener;
    }

    public void dispatch(OutboxRow entry) throws Exception {
        switch (entry.type()) {
            case "TaskAssignedEvent" ->
                    taskAssignedListener.handle(objectMapper.readValue(entry.payload(), TaskAssignedEvent.class));
            default ->
                    throw new IllegalArgumentException("Unknown outbox event type: " + entry.type());
        }
    }
}
