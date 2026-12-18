package kz.kutuphane.service.impl;

import kz.kutuphane.repository.LibraryEntryRepository;
import kz.kutuphane.security.AuthoritiesConstants;
import kz.kutuphane.service.LibraryEntryService;
import kz.kutuphane.service.dto.LibraryEntryDTO;
import kz.kutuphane.service.mapper.LibraryEntryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link kz.kutuphane.domain.LibraryEntry}.
 */
@Service
@Transactional
@PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
public class LibraryEntryServiceImpl implements LibraryEntryService {

    private static final Logger LOG = LoggerFactory.getLogger(LibraryEntryServiceImpl.class);

    private final LibraryEntryRepository libraryEntryRepository;

    private final LibraryEntryMapper libraryEntryMapper;

    public LibraryEntryServiceImpl(LibraryEntryRepository libraryEntryRepository, LibraryEntryMapper libraryEntryMapper) {
        this.libraryEntryRepository = libraryEntryRepository;
        this.libraryEntryMapper = libraryEntryMapper;
    }

    @Override
    public Mono<LibraryEntryDTO> save(LibraryEntryDTO libraryEntryDTO) {
        LOG.debug("Request to save LibraryEntry : {}", libraryEntryDTO);
        return libraryEntryRepository.save(libraryEntryMapper.toEntity(libraryEntryDTO)).map(libraryEntryMapper::toDto);
    }

    @Override
    public Mono<LibraryEntryDTO> update(LibraryEntryDTO libraryEntryDTO) {
        LOG.debug("Request to update LibraryEntry : {}", libraryEntryDTO);
        return libraryEntryRepository.save(libraryEntryMapper.toEntity(libraryEntryDTO)).map(libraryEntryMapper::toDto);
    }

    @Override
    public Mono<LibraryEntryDTO> partialUpdate(LibraryEntryDTO libraryEntryDTO) {
        LOG.debug("Request to partially update LibraryEntry : {}", libraryEntryDTO);

        return libraryEntryRepository
            .findById(libraryEntryDTO.getId())
            .map(existingLibraryEntry -> {
                libraryEntryMapper.partialUpdate(existingLibraryEntry, libraryEntryDTO);

                return existingLibraryEntry;
            })
            .flatMap(libraryEntryRepository::save)
            .map(libraryEntryMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<LibraryEntryDTO> findAll() {
        LOG.debug("Request to get all LibraryEntries");
        return libraryEntryRepository.findAll().map(libraryEntryMapper::toDto);
    }

    public Flux<LibraryEntryDTO> findAllWithEagerRelationships() {
        return libraryEntryRepository.findAllWithEagerRelationships().map(libraryEntryMapper::toDto);
    }

    public Mono<Long> countAll() {
        return libraryEntryRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<LibraryEntryDTO> findOne(Long id) {
        LOG.debug("Request to get LibraryEntry : {}", id);
        return libraryEntryRepository.findOneWithEagerRelationships(id).map(libraryEntryMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete LibraryEntry : {}", id);
        return libraryEntryRepository.removeAllShelfLinks(id).then(libraryEntryRepository.deleteById(id));
    }
}
