package com.nutriplan.backend;

import com.jayway.jsonpath.JsonPath;
import com.nutriplan.backend.user.User;
import com.nutriplan.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests: the WHOLE app runs (security, controllers, services, database),
 * and we send real HTTP requests to it, like the Angular app does.
 *
 * The database is the in-memory H2 test database (application-test.properties),
 * so the real MySQL data is never touched. The meals are added by MealSeeder when the test app starts.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    // ---------- Register and login ----------

    @Test
    void registerSavesTheUserWithAHashedPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON)
                        .content(registerBody("mona@test.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("mona@test.com"))
                .andExpect(jsonPath("$.user.password").doesNotExist());  // never sent back

        // Check the database: the password is stored as a BCrypt hash, not as plain text
        User saved = userRepository.findByEmail("mona@test.com").orElseThrow();
        assertNotEquals("password123", saved.getPassword());
        assertTrue(saved.getPassword().startsWith("$2"), "BCrypt hashes start with $2");
    }

    @Test
    void registeringTheSameEmailTwiceGives409() throws Exception {
        register("twice@test.com");

        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON)
                        .content(registerBody("twice@test.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Email is already registered"));
    }

    @Test
    void registerWithAShortPasswordGives400() throws Exception {
        String body = """
                {"fullName": "Test User", "email": "short@test.com", "password": "123"}
                """;
        mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void loginWorksWithTheRightPasswordOnly() throws Exception {
        register("login@test.com");

        String right = """
                {"email": "login@test.com", "password": "password123"}
                """;
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(right))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        String wrong = """
                {"email": "login@test.com", "password": "wrong-password"}
                """;
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(wrong))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedPagesNeedAToken() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());

        String token = register("me@test.com");
        mockMvc.perform(get("/api/users/me").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("me@test.com"));
    }

    // ---------- Profile, plan, shopping list ----------

    @Test
    void generatingAPlanWithoutAProfileGives400() throws Exception {
        String token = register("noprofile@test.com");

        mockMvc.perform(post("/api/plans/generate").header("Authorization", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("health profile")));
    }

    @Test
    void fullFlowFromProfileToShoppingList() throws Exception {
        String token = register("flow@test.com");

        // 1. Save the profile → the calories are calculated
        saveProfile(token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complete").value(true))
                .andExpect(jsonPath("$.dailyCalories").value(greaterThan(1200)));

        // 2. Before generating, there is no plan yet (204 No Content)
        mockMvc.perform(get("/api/plans/current").header("Authorization", token))
                .andExpect(status().isNoContent());

        // 3. Generate → 7 days, 4 meals each
        mockMvc.perform(post("/api/plans/generate").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(7))
                .andExpect(jsonPath("$.days[0].meals.length()").value(4));

        // 4. Now the plan exists
        mockMvc.perform(get("/api/plans/current").header("Authorization", token))
                .andExpect(status().isOk());

        // 5. The shopping list is made from the plan
        mockMvc.perform(get("/api/shopping-list").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(greaterThan(0)))
                .andExpect(jsonPath("$.checkedItems").value(0));
    }

    @Test
    void swapChangesOnlyOneMeal() throws Exception {
        String token = register("swap@test.com");
        saveProfile(token);
        String plan = mockMvc.perform(post("/api/plans/generate").header("Authorization", token))
                .andReturn().getResponse().getContentAsString();

        List<Integer> mealsBefore = JsonPath.read(plan, "$.days[*].meals[*].mealId");
        Integer itemId = JsonPath.read(plan, "$.days[0].meals[0].itemId");

        String swapped = mockMvc.perform(post("/api/plans/items/" + itemId + "/swap").header("Authorization", token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Integer> mealsAfter = JsonPath.read(swapped, "$.days[*].meals[*].mealId");

        // Monday's breakfast (the first meal) changed; the other 27 meals are the same
        assertNotEquals(mealsBefore.get(0), mealsAfter.get(0));
        assertEquals(mealsBefore.subList(1, 28), mealsAfter.subList(1, 28));
    }

    @Test
    void youCannotSwapSomeoneElsesMeal() throws Exception {
        String owner = register("owner@test.com");
        saveProfile(owner);
        String plan = mockMvc.perform(post("/api/plans/generate").header("Authorization", owner))
                .andReturn().getResponse().getContentAsString();
        Integer ownersItemId = JsonPath.read(plan, "$.days[0].meals[0].itemId");

        String other = register("other@test.com");
        saveProfile(other);
        mockMvc.perform(post("/api/plans/generate").header("Authorization", other));

        mockMvc.perform(post("/api/plans/items/" + ownersItemId + "/swap").header("Authorization", other))
                .andExpect(status().isNotFound());
    }

    // ---------- Error messages in the user's language ----------

    @Test
    void errorMessagesAreInCzechWhenTheAppAsksForCzech() throws Exception {
        register("czech@test.com");

        mockMvc.perform(post("/api/auth/register").header("Accept-Language", "cs")
                        .contentType(APPLICATION_JSON).content(registerBody("czech@test.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tento e-mail je už zaregistrovaný"));
    }

    @Test
    void validationMessagesAreInCzechToo() throws Exception {
        String body = """
                {"fullName": "Test User", "email": "short-cs@test.com", "password": "123"}
                """;
        mockMvc.perform(post("/api/auth/register").header("Accept-Language", "cs")
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Zkontrolujte prosím označená pole."))
                .andExpect(jsonPath("$.errors.password").value("musí mít 8 až 72 znaků"));
    }

    @Test
    void errorMessagesAreInEnglishByDefault() throws Exception {
        String wrong = """
                {"email": "nobody@test.com", "password": "password123"}
                """;
        mockMvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(wrong))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    // ---------- Weight tracking ----------

    @Test
    void savingTheWeightTwiceInOneWeekKeepsOneEntry() throws Exception {
        String token = register("weight@test.com");

        mockMvc.perform(put("/api/weights").header("Authorization", token)
                        .contentType(APPLICATION_JSON).content("{\"weightKg\": 70.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].weightKg").value(70.5));

        // Same week again: the weight is replaced, not added
        mockMvc.perform(put("/api/weights").header("Authorization", token)
                        .contentType(APPLICATION_JSON).content("{\"weightKg\": 69.8}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/weights").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].weightKg").value(69.8));
    }

    @Test
    void aWrongWeightGives400() throws Exception {
        String token = register("badweight@test.com");

        mockMvc.perform(put("/api/weights").header("Authorization", token)
                        .contentType(APPLICATION_JSON).content("{\"weightKg\": 700}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Meal reminders ----------

    @Test
    void remindersHaveDefaultsAndCanBeSaved() throws Exception {
        String token = register("remind@test.com");

        // Nothing saved yet: 4 meals, all off
        mockMvc.perform(get("/api/reminders").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].mealType").value("BREAKFAST"))
                .andExpect(jsonPath("$[0].enabled").value(false));

        String body = """
                [{"mealType": "LUNCH", "time": "12:15", "enabled": true}]
                """;
        mockMvc.perform(put("/api/reminders").header("Authorization", token)
                        .contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/reminders").header("Authorization", token))
                .andExpect(jsonPath("$[1].mealType").value("LUNCH"))
                .andExpect(jsonPath("$[1].time").value(containsString("12:15")))
                .andExpect(jsonPath("$[1].enabled").value(true))
                .andExpect(jsonPath("$[0].enabled").value(false));  // breakfast did not change
    }

    @Test
    void aReminderWithoutATimeGives400() throws Exception {
        String token = register("badremind@test.com");

        mockMvc.perform(put("/api/reminders").header("Authorization", token)
                        .contentType(APPLICATION_JSON).content("[{\"mealType\": \"LUNCH\", \"enabled\": true}]"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Swagger ----------

    @Test
    void swaggerApiDescriptionIsOpenWithoutLogin() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("NutriPlan API"))
                .andExpect(jsonPath("$.paths['/api/auth/login']").exists());
    }

    // ---------- Helpers ----------

    private static String registerBody(String email) {
        return """
                {"fullName": "Test User", "email": "%s", "password": "password123"}
                """.formatted(email);
    }

    /** Registers a user and returns "Bearer <token>", ready for the Authorization header. */
    private String register(String email) throws Exception {
        String response = mockMvc.perform(post("/api/auth/register").contentType(APPLICATION_JSON)
                        .content(registerBody(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(response, "$.token");
        return "Bearer " + token;
    }

    private org.springframework.test.web.servlet.ResultActions saveProfile(String token) throws Exception {
        String profile = """
                {"gender": "FEMALE", "age": 25, "heightCm": 165, "weightKg": 70,
                 "activityLevel": "LIGHT", "goal": "LOSE_WEIGHT"}
                """;
        return mockMvc.perform(put("/api/profile").header("Authorization", token)
                .contentType(APPLICATION_JSON).content(profile));
    }
}
