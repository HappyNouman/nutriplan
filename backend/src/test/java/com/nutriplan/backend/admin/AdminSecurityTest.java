package com.nutriplan.backend.admin;

import com.nutriplan.backend.auth.JwtService;
import com.nutriplan.backend.user.Role;
import com.nutriplan.backend.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Checks that only admins can open the admin panel API.
 * Uses REAL tokens from JwtService, so the "role" claim → ROLE_ADMIN step in SecurityConfig is tested too.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")  // use the in-memory test database, not the real MySQL
class AdminSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String tokenFor(Role role) {
        User user = User.builder().id(1L).fullName("Test").email("test@nutriplan.test").role(role).build();
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void withoutLoginYouGet401() throws Exception {
        mockMvc.perform(get("/api/admin/meals"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserGets403() throws Exception {
        mockMvc.perform(get("/api/admin/meals").header("Authorization", tokenFor(Role.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminGets200() throws Exception {
        mockMvc.perform(get("/api/admin/meals").header("Authorization", tokenFor(Role.ADMIN)))
                .andExpect(status().isOk());
    }
}
