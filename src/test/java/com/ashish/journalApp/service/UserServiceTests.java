package com.ashish.journalApp.service;

import com.ashish.journalApp.dto.SignupRequest;
import com.ashish.journalApp.dto.UpdateUserRequest;
import com.ashish.journalApp.dto.UserResponse;
import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.exception.ConflictException;
import com.ashish.journalApp.exception.ResourceNotFoundException;
import com.ashish.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUser_ValidRequest_NormalizesHashesAndAssignsUserRole() {
        SignupRequest request = new SignupRequest("  Ashish  ", "Ashish@Test.com", "secret123", "Hyderabad", true);

        when(userRepository.existsByUserName("ashish")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(new ObjectId());
            return u;
        });

        UserResponse response = userService.registerUser(request);

        assertThat(response.userName()).isEqualTo("ashish");
        assertThat(response.email()).isEqualTo("ashish@test.com");
        assertThat(response.city()).isEqualTo("Hyderabad");
        assertThat(response.sentimentAnalysis()).isTrue();
        assertThat(response.roles()).containsExactly("USER");
        assertThat(response.id()).hasSize(24);
    }

    @Test
    void registerUser_WhenUsernameExists_ThrowsConflictException() {
        SignupRequest request = new SignupRequest("ashish", null, "secret123", null, null);
        when(userRepository.existsByUserName("ashish")).thenReturn(true);

        assertThatThrownBy(() -> userService.registerUser(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already taken");

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_PartialUpdate_PreservesUnchangedFields() {
        User existing = User.builder()
                .id(new ObjectId())
                .userName("ashish")
                .email("old@test.com")
                .password("$2a$10$oldHash")
                .city("Lucknow")
                .sentimentAnalysis(true)
                .roles(List.of("USER"))
                .build();

        when(userRepository.findByUserName("ashish")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));


        UpdateUserRequest partial = new UpdateUserRequest(null, null, "Hyderabad", null);
        UserResponse updated = userService.updateUser("ashish", partial);

        assertThat(updated.city()).isEqualTo("Hyderabad");
        assertThat(updated.email()).isEqualTo("old@test.com");
        assertThat(updated.sentimentAnalysis()).isTrue();
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void deleteUser_WhenMissing_ThrowsResourceNotFound() {
        when(userRepository.findByUserName("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser("ghost"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}