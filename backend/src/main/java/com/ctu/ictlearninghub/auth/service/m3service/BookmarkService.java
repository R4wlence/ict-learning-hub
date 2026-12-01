package com.ctu.ictlearninghub.auth.service.m3service;

import com.ctu.ictlearninghub.auth.dto.m3dto.BookmarkResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;

import java.util.List;

public interface BookmarkService {
    List<BookmarkResponse> getBookmarks(User currentUser);
    BookmarkResponse addBookmark(Long materialId, User currentUser);
    void removeBookmark(Long materialId, User currentUser);
}
