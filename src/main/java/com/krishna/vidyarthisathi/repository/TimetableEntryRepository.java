package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, Long> {
    List<TimetableEntry> findByDayOfWeekOrderByStartTime(String dayOfWeek);
    List<TimetableEntry> findAllByOrderByDayOfWeekAscStartTimeAsc();
    List<TimetableEntry> findBySubjectSemesterOrderByDayOfWeekAscStartTimeAsc(Integer semester);
}
