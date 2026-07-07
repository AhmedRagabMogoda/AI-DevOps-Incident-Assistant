package com.ahmed.devopsassistant.common.response;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Flattened pagination envelope so API consumers don't need to understand
 * Spring Data's Page/Pageable types directly.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}
