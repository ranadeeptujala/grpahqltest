package com.example.graphqldemo.dto;

import lombok.Data;

@Data
public class BookInput {
    private String title;
    private String isbn;
    private Integer pageCount;
    private Integer publishedYear;
    private Long authorId;
}

