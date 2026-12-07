package com.ragheb.kubernetes.controller;

import com.ragheb.kubernetes.entity.BookMarker;
import com.ragheb.kubernetes.service.BookMarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/bookmarks")
@RequiredArgsConstructor
public class BookMarkController {

    private final BookMarkService bookMarkService;

    @GetMapping
    public List<BookMarker> getBookmarks() {
        return bookMarkService.getBookmarks();
    }
}
