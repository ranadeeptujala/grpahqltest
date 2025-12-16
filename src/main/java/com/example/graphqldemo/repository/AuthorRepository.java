package com.example.graphqldemo.repository;

import com.example.graphqldemo.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {
    
    // For batch loading - solves N+1 problem
    List<Author> findAllByIdIn(List<Long> ids);
}

