package com.ragheb.kubernetes.service;

import com.ragheb.kubernetes.common.BookMarkPage;
import com.ragheb.kubernetes.dto.BookMarkDto;
import com.ragheb.kubernetes.entity.BookMarker;
import com.ragheb.kubernetes.entity.repository.BookMarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookMarkService {

    private final BookMarkRepository bookMarkRepository;

    @Transactional(readOnly = true)
    public BookMarkPage getBookmarks(Integer page) {
        int pageNumber = page < 1 ? 0 : page - 1;
        org.springframework.data.domain.Pageable pageable = PageRequest.of(pageNumber, 10, Sort.Direction.DESC, "createdAt");
        org.springframework.data.domain.Page<BookMarkDto> bookmarkPage = bookMarkRepository.findBy(pageable);
        return new BookMarkPage(bookmarkPage);
    }
}
