package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.ClassroomSyncLog;
import com.krishna.vidyarthisathi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassroomSyncLogRepository extends JpaRepository<ClassroomSyncLog, Long> {
    List<ClassroomSyncLog> findByUserOrderBySyncedAtDesc(User user);
    ClassroomSyncLog findTopByUserOrderBySyncedAtDesc(User user);
}
