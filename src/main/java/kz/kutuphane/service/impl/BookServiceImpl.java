package kz.kutuphane.service.impl;

import java.net.URI;
import java.net.URISyntaxException;
import kz.kutuphane.domain.criteria.BookCriteria;
import kz.kutuphane.repository.BookRepository;
import kz.kutuphane.security.AuthoritiesConstants;
import kz.kutuphane.service.BookService;
import kz.kutuphane.service.dto.BookDTO;
import kz.kutuphane.service.mapper.BookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link kz.kutuphane.domain.Book}.
 */
@Service
@Transactional
public class BookServiceImpl implements BookService {

    private static final Logger LOG = LoggerFactory.getLogger(BookServiceImpl.class);

    private final BookRepository bookRepository;

    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
    public Mono<BookDTO> save(BookDTO bookDTO) {
        validateBookUrl(bookDTO.getUrl());
        LOG.debug("Request to save Book : {}", bookDTO);
        return bookRepository.save(bookMapper.toEntity(bookDTO)).map(bookMapper::toDto);
    }

    @Override
    @PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
    public Mono<BookDTO> update(BookDTO bookDTO) {
        validateBookUrl(bookDTO.getUrl());
        LOG.debug("Request to update Book : {}", bookDTO);
        return bookRepository.save(bookMapper.toEntity(bookDTO)).map(bookMapper::toDto);
    }

    @Override
    @PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
    public Mono<BookDTO> partialUpdate(BookDTO bookDTO) {
        validateBookUrl(bookDTO.getUrl());
        LOG.debug("Request to partially update Book : {}", bookDTO);

        return bookRepository
            .findById(bookDTO.getId())
            .map(existingBook -> {
                bookMapper.partialUpdate(existingBook, bookDTO);

                return existingBook;
            })
            .flatMap(bookRepository::save)
            .map(bookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<BookDTO> findByCriteria(BookCriteria criteria, Pageable pageable) {
        LOG.debug("Request to get all Books by Criteria");
        return bookRepository.findByCriteria(criteria, pageable).map(bookMapper::toDto);
    }

    /**
     * Find the count of books by criteria.
     * @param criteria filtering criteria
     * @return the count of books
     */
    public Mono<Long> countByCriteria(BookCriteria criteria) {
        LOG.debug("Request to get the count of all Books by Criteria");
        return bookRepository.countByCriteria(criteria);
    }

    public Mono<Long> countAll() {
        return bookRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<BookDTO> findOne(Long id) {
        LOG.debug("Request to get Book : {}", id);
        return bookRepository.findById(id).map(bookMapper::toDto);
    }

    @Override
    @PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Book : {}", id);
        return bookRepository.deleteById(id);
    }

    private static void validateBookUrl(String url) {
        if (url == null || url.isEmpty()) {
            return;
        }
        try {
            URI uri = new URI(url);
            if (
                url.length() <= 2048 &&
                ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) &&
                uri.getHost() != null &&
                uri.getRawUserInfo() == null &&
                uri.getPort() <= 65535 &&
                !url.chars().anyMatch(Character::isWhitespace)
            ) {
                return;
            }
        } catch (URISyntaxException ignored) {
            // Invalid syntax and unsupported schemes share the same validation message.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use an HTTP or HTTPS URL without credentials.");
    }
}
