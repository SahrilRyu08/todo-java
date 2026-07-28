package org.ryu.todo.todojava.task;

import lombok.RequiredArgsConstructor;
import org.ryu.todo.todojava.task.dto.PageResponse;
import org.ryu.todo.todojava.user.User;
import org.ryu.todo.todojava.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;


    public TaskResponse create(Long userId, TaskRequest request) {
        User user = userRepository.getReferenceById(userId);
        Task task = Task.builder()
                .user(user)
                .title(request.title())
                .description(request.description())
                .status(request.status() != null ? request.status() : TaskStatus.PENDING)
                .dueDate(request.dueDate())
                .build();
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskResponse getOne(Long userId, Long taskId) {
        Task task = findOwnedTask(userId, taskId);
        return TaskResponse.from(task);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> search(Long userId, TaskStatus status, String keyword, Pageable pageable) {
        Page<Task> page = taskRepository.search(userId, status, blankToNull(keyword), pageable);
        return PageResponse.from(page.map(TaskResponse::from));
    }



    public TaskResponse update(Long userId, Long taskId, TaskRequest request) {
        Task task = findOwnedTask(userId, taskId);
        task.setTitle(request.title());
        task.setDescription(request.description());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        task.setDueDate(request.dueDate());
        return TaskResponse.from(task);
    }

    public void delete(Long userId, Long taskId) {
        if (!taskRepository.existsByIdAndUserId(userId,taskId)) {
            throw new TaskNotFoundException(taskId);
        }
        taskRepository.deleteById(taskId);
    }

    private Task findOwnedTask(Long userId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        if (!task.getUser().getId().equals(userId)) {
            throw  new TaskNotFoundException(taskId);
        }
        return task;
    }

    private String blankToNull(String keyword) {
        return (keyword == null || keyword.isBlank() ? "" : keyword.trim());
    }
}
