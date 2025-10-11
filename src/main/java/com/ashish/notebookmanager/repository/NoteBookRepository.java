package com.ashish.notebookmanager.repository;

import com.ashish.notebookmanager.entities.NoteBook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface NoteBookRepository extends JpaRepository<NoteBook, Integer> {
    public Page<NoteBook> findAll(Pageable page);
}
