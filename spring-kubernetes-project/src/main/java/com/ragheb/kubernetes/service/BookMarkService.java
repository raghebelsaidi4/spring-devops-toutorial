package com.ragheb.kubernetes.service;

import com.ragheb.kubernetes.entity.BookMarker;
import com.ragheb.kubernetes.entity.repository.BookMarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookMarkService {

    private final BookMarkRepository bookMarkRepository;

    @Transactional(readOnly = true)
    public List<BookMarker> getBookmarks() {
        return bookMarkRepository.findAll();
    }
}
