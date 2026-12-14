package com.artur_sres.multinova.service;

import com.artur_sres.multinova.controller.UserController;
import com.artur_sres.multinova.domain.User;
import com.artur_sres.multinova.dto.user.UserPatchDTO;
import com.artur_sres.multinova.security.AuthenticatedUserProvider;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ProfileControllerTests {
    @Test void profileChangesOnlyTheAuthenticatedUsersName() {
        var users = mock(UserService.class);
        var auth = mock(AuthenticatedUserProvider.class);
        var user = new User(); user.setId(42L);
        when(auth.getCurrentUser()).thenReturn(user);
        var controller = new UserController(users, auth);
        controller.getMyProfile();
        controller.updateMyProfile(new UserController.ProfileName("  Nome novo  "));
        verify(users).searchByID(42L);
        var patch = ArgumentCaptor.forClass(UserPatchDTO.class);
        verify(users).update(eq(42L), patch.capture());
        assertEquals("Nome novo", patch.getValue().getName());
        org.junit.jupiter.api.Assertions.assertNull(patch.getValue().getEmail());
    }
}
