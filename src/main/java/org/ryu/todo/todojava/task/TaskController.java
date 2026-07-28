package org.ryu.todo.todojava.task;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ryu.todo.todojava.security.UserPrincipal;
import org.ryu.todo.todojava.task.dto.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TaskRequest request
            ) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(principal.getId(), request));

    }


    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getOne(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(taskService.getOne(principal.getId(),id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<TaskResponse>> search(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
            ) {

        pageable.getSort().forEach(order -> {
            if (!TaskSortField.isAllowed(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field: " + order.getProperty());
            }
        });

        return ResponseEntity.ok(taskService.search(principal.getId(), status,keyword,pageable));

    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request
    ) {
        return ResponseEntity.ok(taskService.update(principal.getId(),id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TaskResponse> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id
    ) {
        taskService.delete(principal.getId(),id);
        return ResponseEntity.noContent().build();
    }




}
