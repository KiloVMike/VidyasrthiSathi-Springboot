package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface NoticeService {
    Notice createNotice(Notice notice);
    Notice updateNotice(Long id, Notice notice);
    void deleteNotice(Long id);
    Optional<Notice> findById(Long id);
    Page<Notice> searchNotices(String search, String category, Pageable pageable);
    List<Notice> findRecentNotices(int limit);
    long count();
}
