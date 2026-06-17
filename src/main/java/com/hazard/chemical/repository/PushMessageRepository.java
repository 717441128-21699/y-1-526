package com.hazard.chemical.repository;

import com.hazard.chemical.entity.PushMessage;
import com.hazard.chemical.entity.PushMessage.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PushMessageRepository extends JpaRepository<PushMessage, Long> {

    @Query("SELECT p FROM PushMessage p WHERE p.targetType = :type AND (:targetId IS NULL AND p.targetId IS NULL OR p.targetId = :targetId) ORDER BY p.createTime DESC")
    List<PushMessage> findByTargetTypeAndTargetIdOrderByCreateTimeDesc(@Param("type") TargetType type, @Param("targetId") Long targetId);

    @Query("SELECT p FROM PushMessage p WHERE p.targetType = :type AND (:targetId IS NULL AND p.targetId IS NULL OR p.targetId = :targetId) AND p.hasRead = :hasRead")
    List<PushMessage> findByTargetTypeAndTargetIdAndHasRead(@Param("type") TargetType type, @Param("targetId") Long targetId, @Param("hasRead") Boolean hasRead);
}
