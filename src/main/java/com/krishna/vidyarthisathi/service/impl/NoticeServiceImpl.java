package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.entity.Notice;
import com.krishna.vidyarthisathi.repository.NoticeRepository;
import com.krishna.vidyarthisathi.service.NoticeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeRepository noticeRepository;

    public NoticeServiceImpl(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    @Override
    public Notice createNotice(Notice notice) {
        return noticeRepository.save(notice);
    }

    @Override
    public Notice updateNotice(Long id, Notice notice) {
        Notice n = noticeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notice not found"));
        n.setTitle(notice.getTitle());
        n.setContent(notice.getContent());
        n.setCategory(notice.getCategory());
        return noticeRepository.save(n);
    }

    @Override
    public void deleteNotice(Long id) {
        noticeRepository.deleteById(id);
    }

    @Override
    public Optional<Notice> findById(Long id) {
        return noticeRepository.findById(id);
    }

    @Override
    public Page<Notice> searchNotices(String search, String category, Pageable pageable) {
        return noticeRepository.searchNotices(search, category, pageable);
    }

    @Override
    public List<Notice> findRecentNotices(int limit) {
        return noticeRepository.findRecentNotices(PageRequest.of(0, limit));
    }

    @Override
    public long count() {
        return noticeRepository.count();
    }
}
