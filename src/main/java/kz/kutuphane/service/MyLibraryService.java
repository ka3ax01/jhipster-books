package kz.kutuphane.service;

import kz.kutuphane.repository.BookRepository;
import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class MyLibraryService {

    private final LibraryEntryRepository libraryEntryRepositoty;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public MyLibraryService(LibraryEntryRepository libraryEntryRepository, UserRepository userRepository, BookRepository bookRepository) {
        this.libraryEntryRepositoty = libraryEntryRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }
}
