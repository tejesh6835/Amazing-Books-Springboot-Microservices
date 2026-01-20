package com.amazingbooks.issue.repo;

import com.amazingbooks.issue.model.IssueRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findByIsbn(String isbn);

    List<IssueRecord> findByCustId(String custId);

    void deleteByCustId(String custId);
}
