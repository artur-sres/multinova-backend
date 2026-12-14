package com.artur_sres.multinova.service;

import com.artur_sres.multinova.domain.User;
import com.artur_sres.multinova.domain.UserVerificationCode;
import com.artur_sres.multinova.dto.auth.ResetPasswordRequestDTO;
import com.artur_sres.multinova.dto.auth.VerifyRequestDTO;
import com.artur_sres.multinova.exception.InvalidCredentialsException;
import com.artur_sres.multinova.exception.InvalidVerificationCodeException;
import com.artur_sres.multinova.repository.UserRepository;
import com.artur_sres.multinova.repository.UserVerificationCodeRepository;
import com.artur_sres.multinova.util.VerificationCodeGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthSecurityTests {
    private final UserRepository users = mock(UserRepository.class);
    private final UserVerificationCodeRepository codes = mock(UserVerificationCodeRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final AuthService service = new AuthService(users, codes, encoder, mock(JwtService.class),
            mock(EmailService.class), mock(VerificationCodeGenerator.class));

    @Test
    void verificationCodeIsRemovedAfterFiveFailedAttempts() {
        User user = new User();
        user.setId(1L);
        UserVerificationCode code = activeCode();
        when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(codes.findLockedByUserIdAndPurpose(1L, "ACCOUNT_VERIFICATION")).thenReturn(Optional.of(code));
        VerifyRequestDTO request = new VerifyRequestDTO();
        request.email = "test@example.com";
        request.code = "wrong";

        for (int i = 0; i < 5; i++) {
            assertThrows(InvalidVerificationCodeException.class, () -> service.verify(request));
        }
        assertEquals(5, code.getFailedAttempts());
        verify(codes, times(1)).delete(code);
    }

    @Test
    void resetCodeIsRemovedAfterFiveFailedAttempts() {
        User user = new User();
        user.setId(1L);
        UserVerificationCode code = activeCode();
        when(users.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(codes.findLockedByUserIdAndPurpose(1L, "PASSWORD_RESET")).thenReturn(Optional.of(code));
        ResetPasswordRequestDTO request = new ResetPasswordRequestDTO();
        request.setEmail("test@example.com");
        request.setCode("wrong");

        for (int i = 0; i < 5; i++) {
            assertThrows(InvalidCredentialsException.class, () -> service.resetPassword(request));
        }
        assertEquals(5, code.getFailedAttempts());
        verify(codes, times(1)).delete(code);
        verify(users, never()).save(any());
    }

    @Test
    void resetDoesNotRevealWhetherAnAccountExists() {
        ResetPasswordRequestDTO request = new ResetPasswordRequestDTO();
        request.setEmail("missing@example.com");
        InvalidCredentialsException error = assertThrows(InvalidCredentialsException.class, () -> service.resetPassword(request));
        assertEquals("Código inválido, expirado ou bloqueado. Confira o código ou solicite outro.", error.getMessage());
    }

    private UserVerificationCode activeCode() {
        UserVerificationCode code = new UserVerificationCode();
        code.setCode("encoded");
        code.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        return code;
    }
}
