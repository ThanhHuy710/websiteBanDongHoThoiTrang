package com.stu.edu.vn.Backend.domain.service;

import com.stu.edu.vn.Backend.domain.exception.BusinessException;
import com.stu.edu.vn.Backend.domain.exception.ErrorCode;
import com.stu.edu.vn.Backend.domain.model.Style;
import com.stu.edu.vn.Backend.domain.repository.StyleRepository;

public class StyleDomainService {

    private final StyleRepository styleRepository;

    public StyleDomainService(StyleRepository styleRepository) {
        this.styleRepository = styleRepository;
    }

    public void validateForCreation(Style style) {

        checkNameUniqueness(style.getName());
    }

    public void validateForUpdate(Style existingStyle, Style updatedStyle) {
        boolean nameChanged = !existingStyle.getName().equalsIgnoreCase(updatedStyle.getName());
        if (nameChanged) {
            checkNameUniqueness(updatedStyle.getName());
        }
    }

    private void checkNameUniqueness(String name) {
        if (styleRepository.existsByName(name)) {
            throw new BusinessException(ErrorCode.STYLE_NAME_DUPLICATED);
        }
    }
}
