package com.as.simplewallet.util;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PageResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

public class PageUtil {

    private PageUtil() {
    }

    // checks page, size, sort field and sort direction, and builds the Pageable
    public static Pageable pageable(int page, int size, String sortBy, String sortDir,
                                    Map<String, String> sortableFields, String tieBreaker)
            throws WalletException {
        if (page < 0 || size <= 0 || size > Constants.MAX_PAGE_SIZE) {
            throw GenericExceptions.invalidPagination(page, size);
        }

        String sortField = sortableFields.get(sortBy);
        if (sortField == null) {
            throw GenericExceptions.invalidSortField(sortBy, String.join(", ", sortableFields.keySet()));
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException e) {
            throw GenericExceptions.invalidSortDirection(sortDir);
        }

        Sort sort = Sort.by(direction, sortField).and(Sort.by(direction, tieBreaker));
        return PageRequest.of(page, size, sort);
    }

    public static <T> PageResponseDTO<T> toResponse(Page<?> page, List<T> content, String sortBy) {
        String sortDir = page.getPageable().getSort().stream()
                .findFirst()
                .map(order -> order.getDirection().name())
                .orElse("DESC");

        return PageResponseDTO.<T>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();
    }
}