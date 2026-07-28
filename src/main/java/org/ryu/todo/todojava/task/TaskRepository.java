package org.ryu.todo.todojava.task;

import org.ryu.todo.todojava.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
        select t from Task t
        where t.user.id = :userId
        and (:status is null or t.status = :status)
        and (
        :keyword is null
        or lower(t.title) like lower(concat('%', :keyword, '%'))
        )
""")
    Page<Task> search(
            @Param("userId") Long userId,
            @Param("status") TaskStatus status,
            @Param("keyword") String keyword,
            Pageable pageable);

    boolean existsByIdAndUserId(Long id, Long userId);

    Long user(User user);
}
