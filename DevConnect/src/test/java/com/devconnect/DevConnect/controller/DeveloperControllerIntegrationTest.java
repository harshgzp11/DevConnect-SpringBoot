package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.jpa.open-in-view=false")
@AutoConfigureMockMvc
class DeveloperControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    private final List<Long> createdDeveloperIds = new ArrayList<>();
    private final List<Long> createdSkillIds = new ArrayList<>();

    @AfterEach
    void cleanupTestRecordsOnly() {
        for (int i = createdDeveloperIds.size() - 1; i >= 0; i--) {
            Long id = createdDeveloperIds.get(i);
            if (developerRepository.existsById(id)) {
                developerRepository.deleteById(id);
            }
        }
        createdDeveloperIds.clear();

        for (int i = createdSkillIds.size() - 1; i >= 0; i--) {
            Long id = createdSkillIds.get(i);
            if (skillRepository.existsById(id)) {
                skillRepository.deleteById(id);
            }
        }
        createdSkillIds.clear();
    }

    @Test
    void createRetrieveAndListDeveloper_persistsDtoAndHandlesLongBio() throws Exception {
        Skill javaSkill = createSkill("TestJava-" + shortUid(), "Backend");
        Skill springSkill = createSkill("TestSpring-" + shortUid(), "Framework");
        String email = "alice." + shortUid() + "@devconnect.test";
        String phone = uniquePhone();
        String longBio = "Backend engineer ".repeat(20).trim(); // > 255 chars, <= 2000 chars

        String createPayload = String.format("""
                {
                  "name": "Alice Lab01 Test",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "%s",
                  "githubUrl": "https://github.com/alicelab01",
                  "linkedInUrl": "https://linkedin.com/in/alicelab01",
                  "yearsOfExperience": 4.5,
                  "skillIds": [%d, %d, %d]
                }
                """, email, phone, longBio, springSkill.getId(), javaSkill.getId(), javaSkill.getId());

        MvcResult createResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andReturn();

        long devId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();
        createdDeveloperIds.add(devId);

        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(devId))
                .andExpect(jsonPath("$.name").value("Alice Lab01 Test"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.bio").value(longBio))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/alicelab01"))
                .andExpect(jsonPath("$.linkedinUrl").value("https://linkedin.com/in/alicelab01"))
                .andExpect(jsonPath("$.yearsOfExperience").value(4.5))
                .andExpect(jsonPath("$.skills", containsInAnyOrder(javaSkill.getName(), springSkill.getName())))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andExpect(jsonPath("$.activeProjectCount").value(0))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.phoneNumber").doesNotExist())
                .andExpect(jsonPath("$.projectsOwned").doesNotExist())
                .andExpect(jsonPath("$.projectsEnrolled").doesNotExist());

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", isA(List.class)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.empty").value(false));

        mockMvc.perform(get("/api/v1/developers")
                        .param("page", "0")
                        .param("size", "5")
                        .param("sortBy", "developerId")
                        .param("order", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id", hasItem((int) devId)))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(5));

        mockMvc.perform(get("/api/v1/developers").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/v1/developers"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        mockMvc.perform(get("/api/v1/developers").param("sortBy", "unknownField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/v1/developers"));

        mockMvc.perform(get("/api/v1/developers/{id}", 99999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("99999999")))
                .andExpect(jsonPath("$.path").value("/api/v1/developers/99999999"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void createDeveloper_duplicateEmailPhoneOrInvalidSkillIds_returnsClientErrors() throws Exception {
        String email = "bob." + shortUid() + "@devconnect.test";
        String phone = uniquePhone();
        createDeveloperViaApi("Bob Lab01 Test", email, phone, List.of());

        String dupEmailPayload = String.format("""
                {
                  "name": "Bob Duplicate Email",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Duplicate email check",
                  "yearsOfExperience": 2.0
                }
                """, email, uniquePhone());
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dupEmailPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString(email)))
                .andExpect(jsonPath("$.path").value("/api/v1/developers"));

        String dupPhonePayload = String.format("""
                {
                  "name": "Bob Duplicate Phone",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Duplicate phone check",
                  "yearsOfExperience": 2.0
                }
                """, "bob2." + shortUid() + "@devconnect.test", phone);
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dupPhonePayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString(phone)));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "A",
                                  "email": "invalid-email",
                                  "phoneNumber": "123",
                                  "bio": "",
                                  "yearsOfExperience": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").isNotEmpty())
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.phoneNumber").isNotEmpty())
                .andExpect(jsonPath("$.errors.bio").isNotEmpty())
                .andExpect(jsonPath("$.errors.yearsOfExperience").isNotEmpty());

        String invalidSkillPayload = String.format("""
                {
                  "name": "Invalid Skill Dev",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Invalid skill ID check",
                  "yearsOfExperience": 2.0,
                  "skillIds": [99999999]
                }
                """, "badskill." + shortUid() + "@devconnect.test", uniquePhone());
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidSkillPayload))
                .andExpect(status().isBadRequest());

        String oversizedUrl = "https://github.com/" + "a".repeat(250);
        String oversizedUrlPayload = String.format("""
                {
                  "name": "Oversized URL Dev",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "URL capacity check",
                  "githubUrl": "%s",
                  "yearsOfExperience": 2.0
                }
                """, "longurl." + shortUid() + "@devconnect.test", uniquePhone(), oversizedUrl);
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(oversizedUrlPayload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchDevelopersBySkill_matchesCaseInsensitivelyAndReturnsEmptyListWhenNoMatch() throws Exception {
        String skillName = "TestKotlin-" + shortUid();
        Skill kotlinSkill = createSkill(skillName, "Language");
        String email = "search." + shortUid() + "@devconnect.test";
        createDeveloperViaApi("Search Dev Test", email, uniquePhone(), List.of(kotlinSkill.getId()));

        mockMvc.perform(get("/api/v1/developers/search")
                        .param("skill", skillName.toLowerCase())
                        .param("name", "ignored")
                        .param("count", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value(email));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "NoSuchSkill-" + shortUid()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void putAndPatchDeveloper_preserveIdAndCreatedAtAndHandleNullsAndConflicts() throws Exception {
        Skill skillA = createSkill("TestGo-" + shortUid(), "Language");
        Skill skillB = createSkill("TestDocker-" + shortUid(), "DevOps");

        String email1 = "put1." + shortUid() + "@devconnect.test";
        String phone1 = uniquePhone();
        JsonNode created1 = createDeveloperViaApi("Put Dev One", email1, phone1, List.of(skillA.getId()));
        long dev1Id = created1.get("id").asLong();
        String originalCreatedAt = created1.get("createdAt").asString();

        String email2 = "put2." + shortUid() + "@devconnect.test";
        String phone2 = uniquePhone();
        createDeveloperViaApi("Put Dev Two", email2, phone2, List.of());

        String putPayload = String.format("""
                {
                  "name": "Put Dev One Replaced",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Replaced full bio",
                  "githubUrl": null,
                  "linkedInUrl": null,
                  "yearsOfExperience": 7.0,
                  "skillIds": [%d]
                }
                """, email1, phone1, skillB.getId());

        MvcResult putResult = mockMvc.perform(put("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dev1Id))
                .andExpect(jsonPath("$.name").value("Put Dev One Replaced"))
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.linkedinUrl").value(nullValue()))
                .andExpect(jsonPath("$.yearsOfExperience").value(7.0))
                .andExpect(jsonPath("$.skills", contains(skillB.getName())))
                .andReturn();
        String putCreatedAt = objectMapper.readTree(putResult.getResponse().getContentAsString())
                .get("createdAt").asString();
        String putUpdatedAt = objectMapper.readTree(putResult.getResponse().getContentAsString())
                .get("updatedAt").asString();
        assertTrue(Math.abs(Duration.between(
                LocalDateTime.parse(originalCreatedAt), LocalDateTime.parse(putCreatedAt)).toMillis()) <= 1);
        String afterPutGetUpdatedAt = objectMapper.readTree(
                mockMvc.perform(get("/api/v1/developers/{id}", dev1Id))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()).get("updatedAt").asString();
        assertTrue(Math.abs(ChronoUnit.MICROS.between(
                LocalDateTime.parse(putUpdatedAt), LocalDateTime.parse(afterPutGetUpdatedAt))) <= 1);

        String conflictPut = String.format("""
                {
                  "name": "Conflict Put",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Conflict test",
                  "yearsOfExperience": 5.0
                }
                """, email2, phone1);
        mockMvc.perform(put("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conflictPut))
                .andExpect(status().isConflict());

        String conflictPhonePatch = String.format("{\"phoneNumber\": \"%s\"}", phone2);
        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conflictPhonePatch))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"email\": \"%s\"}", email1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email1));

        String patchBioOnly = """
                {
                  "bio": "Patched bio only",
                  "githubUrl": "https://github.com/patched-dev"
                }
                """;
        MvcResult patchResult1 = mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBioOnly))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dev1Id))
                .andExpect(jsonPath("$.name").value("Put Dev One Replaced"))
                .andExpect(jsonPath("$.email").value(email1))
                .andExpect(jsonPath("$.bio").value("Patched bio only"))
                .andExpect(jsonPath("$.githubUrl").value("https://github.com/patched-dev"))
                .andExpect(jsonPath("$.skills", contains(skillB.getName())))
                .andReturn();
        String patchCreatedAt = objectMapper.readTree(patchResult1.getResponse().getContentAsString())
                .get("createdAt").asString();
        assertTrue(Math.abs(Duration.between(
                LocalDateTime.parse(originalCreatedAt), LocalDateTime.parse(patchCreatedAt)).toMillis()) <= 1);

        String patchClearOptional = """
                {
                  "githubUrl": null,
                  "skillIds": null
                }
                """;
        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchClearOptional))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Patched bio only"))
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.skills", empty()));

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bio\": \"   \"}"))
                .andExpect(status().isBadRequest());

        // Inherited Developer field validation on PATCH
        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"not-an-email\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\": \"12345\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"A\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"githubUrl\": \"not-a-valid-url\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"yearsOfExperience\": -1.0}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"linkedInUrl\": \"https://linkedin.com/in/%s\"}", "u".repeat(240))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"bio\": \"%s\"}", "b".repeat(2001))))
                .andExpect(status().isBadRequest());

        // Empty PATCH must not modify updatedAt
        String beforeEmptyUpdatedAt = objectMapper.readTree(
                mockMvc.perform(get("/api/v1/developers/{id}", dev1Id))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()).get("updatedAt").asString();
        String emptyPatchUpdatedAt = objectMapper.readTree(
                mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()).get("updatedAt").asString();
        assertEquals(
                LocalDateTime.parse(beforeEmptyUpdatedAt).truncatedTo(ChronoUnit.MICROS),
                LocalDateTime.parse(emptyPatchUpdatedAt).truncatedTo(ChronoUnit.MICROS));
        String afterEmptyGetUpdatedAt = objectMapper.readTree(
                mockMvc.perform(get("/api/v1/developers/{id}", dev1Id))
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString()).get("updatedAt").asString();
        assertEquals(beforeEmptyUpdatedAt, afterEmptyGetUpdatedAt);

        // Relationship-only PATCH persists skills and updates updatedAt consistently with DB
        MvcResult relPatchResult = mockMvc.perform(patch("/api/v1/developers/{id}", dev1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"skillIds\": [%d]}", skillA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills", contains(skillA.getName())))
                .andReturn();
        String relUpdatedAt = objectMapper.readTree(relPatchResult.getResponse().getContentAsString())
                .get("updatedAt").asString();
        String afterRelGetJson = mockMvc.perform(get("/api/v1/developers/{id}", dev1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.skills", contains(skillA.getName())))
                .andReturn().getResponse().getContentAsString();
        String afterRelGetUpdatedAt = objectMapper.readTree(afterRelGetJson).get("updatedAt").asString();
        assertTrue(Math.abs(ChronoUnit.MICROS.between(
                LocalDateTime.parse(relUpdatedAt), LocalDateTime.parse(afterRelGetUpdatedAt))) <= 1);
        assertTrue(LocalDateTime.parse(afterRelGetUpdatedAt).isAfter(LocalDateTime.parse(beforeEmptyUpdatedAt)));

        mockMvc.perform(patch("/api/v1/developers/{id}", 99999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchBioOnly))
                .andExpect(status().isNotFound());
    }

    @Test
    void listDevelopers_supportsPaginationAndSortingAcrossPages() throws Exception {
        long olderId = createDeveloperViaApi("Page Old " + shortUid(), "page.old." + shortUid() + "@devconnect.test", uniquePhone(), List.of())
                .get("id").asLong();
        long newerId = createDeveloperViaApi("Page New " + shortUid(), "page.new." + shortUid() + "@devconnect.test", uniquePhone(), List.of())
                .get("id").asLong();

        mockMvc.perform(get("/api/v1/developers")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sortBy", "developerId")
                        .param("order", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(newerId))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false))
                .andExpect(jsonPath("$.empty").value(false));

        mockMvc.perform(get("/api/v1/developers")
                        .param("page", "1")
                        .param("size", "1")
                        .param("sortBy", "developerId")
                        .param("order", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(olderId))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.first").value(false));
    }

    private Skill createSkill(String name, String category) {
        Skill saved = skillRepository.save(new Skill(name, category));
        createdSkillIds.add(saved.getId());
        return saved;
    }

    private JsonNode createDeveloperViaApi(String name, String email, String phone, List<Long> skillIds) throws Exception {
        String payload = String.format("""
                {
                  "name": "%s",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Integration test bio",
                  "githubUrl": "https://github.com/testdev",
                  "linkedInUrl": "https://linkedin.com/in/testdev",
                  "yearsOfExperience": 3.0,
                  "skillIds": %s
                }
                """, name, email, phone, objectMapper.writeValueAsString(skillIds));

        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        createdDeveloperIds.add(json.get("id").asLong());
        return json;
    }

    private String shortUid() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String uniquePhone() {
        long digits = Math.abs(UUID.randomUUID().getMostSignificantBits()) % 9_000_000_000L + 1_000_000_000L;
        return "+91" + digits;
    }
}
