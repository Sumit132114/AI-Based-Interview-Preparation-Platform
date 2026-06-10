package com.interviewprep.repository;

import com.interviewprep.model.SessionDetail;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionDetailRepository extends MongoRepository<SessionDetail, String> {
    Optional<SessionDetail> findByPostgresSessionId(Long postgresSessionId);
    List<SessionDetail> findByUserId(Long userId);
}
