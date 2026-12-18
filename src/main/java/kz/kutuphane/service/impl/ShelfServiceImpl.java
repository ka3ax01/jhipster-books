package kz.kutuphane.service.impl;

import kz.kutuphane.repository.ShelfRepository;
import kz.kutuphane.security.AuthoritiesConstants;
import kz.kutuphane.service.ShelfService;
import kz.kutuphane.service.dto.ShelfDTO;
import kz.kutuphane.service.mapper.ShelfMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link kz.kutuphane.domain.Shelf}.
 */
@Service
@Transactional
@PreAuthorize("hasAuthority('" + AuthoritiesConstants.ADMIN + "')")
public class ShelfServiceImpl implements ShelfService {

    private static final Logger LOG = LoggerFactory.getLogger(ShelfServiceImpl.class);

    private final ShelfRepository shelfRepository;

    private final ShelfMapper shelfMapper;

    public ShelfServiceImpl(ShelfRepository shelfRepository, ShelfMapper shelfMapper) {
        this.shelfRepository = shelfRepository;
        this.shelfMapper = shelfMapper;
    }

    @Override
    public Mono<ShelfDTO> save(ShelfDTO shelfDTO) {
        LOG.debug("Request to save Shelf : {}", shelfDTO);
        return shelfRepository.save(shelfMapper.toEntity(shelfDTO)).map(shelfMapper::toDto);
    }

    @Override
    public Mono<ShelfDTO> update(ShelfDTO shelfDTO) {
        LOG.debug("Request to update Shelf : {}", shelfDTO);
        return shelfRepository.save(shelfMapper.toEntity(shelfDTO)).map(shelfMapper::toDto);
    }

    @Override
    public Mono<ShelfDTO> partialUpdate(ShelfDTO shelfDTO) {
        LOG.debug("Request to partially update Shelf : {}", shelfDTO);

        return shelfRepository
            .findById(shelfDTO.getId())
            .map(existingShelf -> {
                shelfMapper.partialUpdate(existingShelf, shelfDTO);

                return existingShelf;
            })
            .flatMap(shelfRepository::save)
            .map(shelfMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ShelfDTO> findAll() {
        LOG.debug("Request to get all Shelves");
        return shelfRepository.findAll().map(shelfMapper::toDto);
    }

    public Flux<ShelfDTO> findAllWithEagerRelationships() {
        return shelfRepository.findAllWithEagerRelationships().map(shelfMapper::toDto);
    }

    public Mono<Long> countAll() {
        return shelfRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ShelfDTO> findOne(Long id) {
        LOG.debug("Request to get Shelf : {}", id);
        return shelfRepository.findOneWithEagerRelationships(id).map(shelfMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Shelf : {}", id);
        return shelfRepository.deleteById(id);
    }
}
