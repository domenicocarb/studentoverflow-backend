package com.studentoverflow.dto.response;

import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

// Wrapper paginato standard per tutte le liste:
// { "content": [...], "page": 0, "size": 20, "totalElements": 100, "totalPages": 5 }
@Getter
public class PageResponse<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    // Costruisce il DTO a partire dall'oggetto Page di Spring Data JPA
    public PageResponse(Page<T> page) {
        this.content       = page.getContent();
        this.page          = page.getNumber();
        this.size          = page.getSize();
        this.totalElements = page.getTotalElements();
        this.totalPages    = page.getTotalPages();
    }

    // Factory method per una pagina già mappata su un tipo diverso
    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(page);
    }
}
