package kz.kutuphane.service.impl;

import kz.kutuphane.repository.ShelfBookRepository;
import kz.kutuphane.service.ShelfBookService;
import kz.kutuphane.service.dto.ShelfBookDTO;
import kz.kutuphane.service.mapper.ShelfBookMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link kz.kutuphane.domain.ShelfBook}.
 */
@Service
@Transactional
public class ShelfBookServiceImpl implements ShelfBookService {

    private static final Logger LOG = LoggerFactory.getLogger(ShelfBookServiceImpl.class);

    private final ShelfBookRepository shelfBookRepository;

    private final ShelfBookMapper shelfBookMapper;

    public ShelfBookServiceImpl(ShelfBookRepository shelfBookRepository, ShelfBookMapper shelfBookMapper) {
        this.shelfBookRepository = shelfBookRepository;
        this.shelfBookMapper = shelfBookMapper;
    }

    @Override
    public Mono<ShelfBookDTO> save(ShelfBookDTO shelfBookDTO) {
        LOG.debug("Request to save ShelfBook : {}", shelfBookDTO);
        return shelfBookRepository.save(shelfBookMapper.toEntity(shelfBookDTO)).map(shelfBookMapper::toDto);
    }

    @Override
    public Mono<ShelfBookDTO> update(ShelfBookDTO shelfBookDTO) {
        LOG.debug("Request to update ShelfBook : {}", shelfBookDTO);
        return shelfBookRepository.save(shelfBookMapper.toEntity(shelfBookDTO)).map(shelfBookMapper::toDto);
    }

    @Override
    public Mono<ShelfBookDTO> partialUpdate(ShelfBookDTO shelfBookDTO) {
        LOG.debug("Request to partially update ShelfBook : {}", shelfBookDTO);

        return shelfBookRepository
            .findById(shelfBookDTO.getId())
            .map(existingShelfBook -> {
                shelfBookMapper.partialUpdate(existingShelfBook, shelfBookDTO);

                return existingShelfBook;
            })
            .flatMap(shelfBookRepository::save)
            .map(shelfBookMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ShelfBookDTO> findAll() {
        LOG.debug("Request to get all ShelfBooks");
        return shelfBookRepository.findAll().map(shelfBookMapper::toDto);
    }

    public Flux<ShelfBookDTO> findAllWithEagerRelationships() {
        return shelfBookRepository.findAllWithEagerRelationships().map(shelfBookMapper::toDto);
    }

    public Mono<Long> countAll() {
        return shelfBookRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ShelfBookDTO> findOne(Long id) {
        LOG.debug("Request to get ShelfBook : {}", id);
        return shelfBookRepository.findOneWithEagerRelationships(id).map(shelfBookMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete ShelfBook : {}", id);
        return shelfBookRepository.deleteById(id);
    }
}
