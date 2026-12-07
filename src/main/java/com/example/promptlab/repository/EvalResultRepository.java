package com.example.promptlab.repository;

import com.example.promptlab.entity.EvalResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvalResultRepository extends JpaRepository<EvalResult, Long> {
    List<EvalResult> findByEvalRunIdOrderByIndexNum(Long evalRunId);
}
