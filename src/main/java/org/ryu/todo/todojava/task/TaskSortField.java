package org.ryu.todo.todojava.task;

import java.util.Set;

public class TaskSortField {

    public static final Set<String> ALLOWED = Set.of(
            "createdAt", "updatedAt", "dueDate", "title", "status"
    );

    public static final String DEFAULT  = "createdAt";

    private TaskSortField() {

    }

    public static boolean isAllowed(String field) {
        return ALLOWED.contains(field);
    }
}
