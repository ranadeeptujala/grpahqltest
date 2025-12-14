package com.example.graphqldemo.dto;

import lombok.Data;

@Data
public class AuthorInput {
    private String firstName;
    private String lastName;
    private String email;
}

