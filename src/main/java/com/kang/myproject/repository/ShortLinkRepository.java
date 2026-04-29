package com.kang.myproject.repository;

import com.kang.myproject.entity.ShortLink;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShortLinkRepository extends JpaRepository<ShortLink,Long> {
    ShortLink findByShortCode(String shortCode);

    Page<ShortLink> findByUserId(Long userId,Pageable pageable);
}
