package org.example.service;

import org.example.model.entity.Category;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryServiceTest {

    private CategoryService categoryService;
    private User admin;
    private User customer;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService();
        admin = new User("U-ADMIN", "Shop Admin", new Email("admin@example.com"),
                null, "test-hash", UserRole.ADMIN);
        customer = new User("U-CUSTOMER", "Shop Customer", new Email("customer@example.com"),
                null, "test-hash", UserRole.CUSTOMER);
    }

    @Test
    void createsCategoryAndTrimsItsName() {
        Category category = categoryService.createCategory(admin, "  Electronics  ");

        assertEquals("Electronics", category.getName());
        assertTrue(category.isActive());
        assertEquals(1, categoryService.getActiveCategories().size());
    }

    @Test
    void rejectsExactDuplicateName() {
        categoryService.createCategory(admin, "Electronics");

        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, "Electronics"));
    }

    @Test
    void rejectsDuplicateNameIgnoringCase() {
        categoryService.createCategory(admin, "Electronics");

        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, "eLeCtRoNiCs"));
    }

    @Test
    void rejectsDuplicateNameAfterTrimmingWhitespace() {
        categoryService.createCategory(admin, "Electronics");

        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, "  Electronics  "));
    }

    @Test
    void inactiveCategoryNameStillRemainsReserved() {
        Category category = categoryService.createCategory(admin, "Electronics");
        category.deactivate();

        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, "electronics"));
    }

    @Test
    void rejectsNullName() {
        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, null));
    }

    @Test
    void rejectsBlankName() {
        assertThrows(ValidationException.class,
                () -> categoryService.createCategory(admin, "   "));
    }

    @Test
    void rejectsNonAdminUser() {
        assertThrows(AccessDeniedException.class,
                () -> categoryService.createCategory(customer, "Electronics"));
    }
}
