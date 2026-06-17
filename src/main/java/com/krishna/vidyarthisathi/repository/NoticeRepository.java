package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.Notice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByPostedById(Long userId);

    @Query("SELECT n FROM Notice n WHERE " +
           "(:search IS NULL OR LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:category IS NULL OR n.category = :category) " +
           "ORDER BY n.postedDate DESC")
    Page<Notice> searchNotices(@Param("search") String search,
                               @Param("category") String category,
                               Pageable pageable);

    @Query("SELECT n FROM Notice n ORDER BY n.postedDate DESC")
    List<Notice> findRecentNotices(Pageable pageable);
}
