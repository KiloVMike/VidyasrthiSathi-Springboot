package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.TimetableEntry;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface TimetableService {
    TimetableEntry createEntry(TimetableEntry entry);
    TimetableEntry updateEntry(Long id, TimetableEntry entry);
    void deleteEntry(Long id);
    Optional<TimetableEntry> findById(Long id);
    List<TimetableEntry> findAll();
    List<TimetableEntry> getDaySchedule(String dayOfWeek);
    Map<String, List<TimetableEntry>> getWeeklySchedule();
    List<TimetableEntry> getScheduleForSemester(Integer semester);
}
