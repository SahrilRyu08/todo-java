package org.ryu.todo.todojava.config;

import org.ryu.todo.todojava.task.TaskSortField;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.config.PageableHandlerMethodArgumentResolverCustomizer;

@Configuration
public class PageableConfig {
    private static final int MAX_PAGE_SIZE = 100;

    @Bean
    public PageableHandlerMethodArgumentResolverCustomizer pageableCustomizer() {
        return pageableResolver -> {
            pageableResolver.setMaxPageSize(MAX_PAGE_SIZE);
            pageableResolver.setOneIndexedParameters(false);
            pageableResolver.setFallbackPageable(
                    PageRequest.of(0,20, Sort.by(TaskSortField.DEFAULT).descending())
            );
        };
    }
}
