package com.ragheb.kubernetes.entity.repository;

import com.ragheb.kubernetes.dto.BookMarkDto;
import com.ragheb.kubernetes.entity.BookMarker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookMarkRepository extends JpaRepository<BookMarker,Long> {

    @Query("""
            select new com.ragheb.kubernetes.dto.BookMarkDto(b.id,b.title,b.url,b.createdAt)
                        from Bookmarks b
            """)

    Page<BookMarkDto> findBy(Pageable pageable);
}
