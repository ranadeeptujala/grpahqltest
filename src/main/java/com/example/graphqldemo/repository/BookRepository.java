package com.example.graphqldemo.repository;

import com.example.graphqldemo.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAuthorId(Long authorId);
    
    // For batch loading - solves N+1 problem
    List<Book> findAllByAuthorIdIn(List<Long> authorIds);
}

