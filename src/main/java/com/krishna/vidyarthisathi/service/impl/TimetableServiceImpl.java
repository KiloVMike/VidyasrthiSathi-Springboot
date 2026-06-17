package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.entity.TimetableEntry;
import com.krishna.vidyarthisathi.repository.TimetableEntryRepository;
import com.krishna.vidyarthisathi.service.TimetableService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class TimetableServiceImpl implements TimetableService {

    private final TimetableEntryRepository timetableEntryRepository;

    public TimetableServiceImpl(TimetableEntryRepository timetableEntryRepository) {
        this.timetableEntryRepository = timetableEntryRepository;
    }

    @Override
    public TimetableEntry createEntry(TimetableEntry entry) {
        return timetableEntryRepository.save(entry);
    }

    @Override
    public TimetableEntry updateEntry(Long id, TimetableEntry entry) {
        TimetableEntry e = timetableEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Timetable entry not found"));
        e.setDayOfWeek(entry.getDayOfWeek());
        e.setStartTime(entry.getStartTime());
        e.setEndTime(entry.getEndTime());
        e.setSubject(entry.getSubject());
        e.setFaculty(entry.getFaculty());
        e.setRoom(entry.getRoom());
        return timetableEntryRepository.save(e);
    }

    @Override
    public void deleteEntry(Long id) {
        timetableEntryRepository.deleteById(id);
    }

    @Override
    public Optional<TimetableEntry> findById(Long id) {
        return timetableEntryRepository.findById(id);
    }

    @Override
    public List<TimetableEntry> findAll() {
        return timetableEntryRepository.findAllByOrderByDayOfWeekAscStartTimeAsc();
    }

    @Override
    public List<TimetableEntry> getDaySchedule(String dayOfWeek) {
        return timetableEntryRepository.findByDayOfWeekOrderByStartTime(dayOfWeek);
    }

    @Override
    public Map<String, List<TimetableEntry>> getWeeklySchedule() {
        List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");
        Map<String, List<TimetableEntry>> schedule = new LinkedHashMap<>();
        for (String day : days) {
            List<TimetableEntry> entries = timetableEntryRepository.findByDayOfWeekOrderByStartTime(day);
            if (!entries.isEmpty()) {
                schedule.put(day, entries);
            }
        }
        return schedule;
    }

    @Override
    public List<TimetableEntry> getScheduleForSemester(Integer semester) {
        return timetableEntryRepository.findBySubjectSemesterOrderByDayOfWeekAscStartTimeAsc(semester);
    }
}
