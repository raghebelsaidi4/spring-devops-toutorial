package com.ragheb.kubernetes.entity.repository;

import com.ragheb.kubernetes.entity.BookMarker;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookMarkRepository extends JpaRepository<BookMarker,Long> {
}
