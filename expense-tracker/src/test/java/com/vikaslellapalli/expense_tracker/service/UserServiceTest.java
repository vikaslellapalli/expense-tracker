package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.entity.User;
import com.vikaslellapalli.expense_tracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void rejectsDuplicateEmailWithoutSaving() {
        when(userRepository.findByEmail("asha@example.com"))
                .thenReturn(Optional.of(
                        new User("Asha", "asha@example.com")));

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser("Another Asha", "asha@example.com")
        );

        verify(userRepository, never()).save(any(User.class));
    }
}