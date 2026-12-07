package com.example.promptlab.repository;

import com.example.promptlab.entity.TestSet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestSetRepository extends JpaRepository<TestSet, Long> {
}
