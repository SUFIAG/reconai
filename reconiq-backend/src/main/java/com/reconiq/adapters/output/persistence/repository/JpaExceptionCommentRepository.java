package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.ExceptionCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository for Exception Comments
 */
@Repository
public interface JpaExceptionCommentRepository extends JpaRepository<ExceptionCommentEntity, String> {

    /**
     * Find all comments for a specific exception
     * Ordered by creation time (oldest first)
     */
    List<ExceptionCommentEntity> findByExceptionIdOrderByCreatedAtAsc(String exceptionId);

    /**
     * Find comments by user
     */
    List<ExceptionCommentEntity> findByCommentedBy(String commentedBy);

    /**
     * Delete all comments for an exception
     */
    void deleteByExceptionId(String exceptionId);

    /**
     * Count comments for an exception
     */
    long countByExceptionId(String exceptionId);
}

