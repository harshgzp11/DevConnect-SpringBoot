package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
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
class ProjectControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private final List<Long> createdProjectIds = new ArrayList<>();
    private final List<Long> createdDeveloperIds = new ArrayList<>();
    private final List<Long> createdSkillIds = new ArrayList<>();

    @AfterEach
    void cleanupTestRecordsOnly() {
        for (int i = createdProjectIds.size() - 1; i >= 0; i--) {
            Long id = createdProjectIds.get(i);
            if (projectRepository.existsById(id)) {
                projectRepository.deleteById(id);
            }
        }
        createdProjectIds.clear();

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
    void createRetrieveListAndProjectsByDeveloper_returnsDistinctOwnedAndEnrolledProjects() throws Exception {
        long ownerId = createDeveloper("Owner Lab01", "owner." + shortUid() + "@devconnect.test");
        long contributorId = createDeveloper("Member Lab01", "member." + shortUid() + "@devconnect.test");
        long idleDevId = createDeveloper("Idle Lab01", "idle." + shortUid() + "@devconnect.test");

        Skill javaSkill = createSkill("ProjJava-" + shortUid(), "Language");
        Skill postgresSkill = createSkill("ProjPostgres-" + shortUid(), "Database");
        String description = "Collaborative developer project built with Spring Boot";

        String createProjectPayload = String.format("""
                {
                  "projectTitle": "DevConnect API %s",
                  "description": "%s",
                  "ownerId": %d,
                  "githubUrl": "https://github.com/devconnect/%s",
                  "techStackIds": [%d, %d, %d]
                }
                """, shortUid(), description, ownerId, shortUid(),
                postgresSkill.getId(), javaSkill.getId(), javaSkill.getId());

        MvcResult createResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectPayload))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long projectId = createdJson.get("id").asLong();
        createdProjectIds.add(projectId);

        // Controlled DB fixture: enroll both owner and contributor in project_members
        enrollMemberFixture(projectId, ownerId, ProjectMemberRole.OWNER);
        enrollMemberFixture(projectId, contributorId, ProjectMemberRole.CONTRIBUTOR);

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.description").value(description))
                .andExpect(jsonPath("$.ownerId").value(ownerId))
                .andExpect(jsonPath("$.owner").doesNotExist())
                .andExpect(jsonPath("$.members").doesNotExist())
                .andExpect(jsonPath("$.techStack", containsInAnyOrder(javaSkill.getName(), postgresSkill.getName())))
                .andExpect(jsonPath("$.techStack", hasSize(2)))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) projectId)));

        // Owner is also enrolled in project_members -> query must return projectId once (DISTINCT)
        mockMvc.perform(get("/api/v1/projects/developers/{id}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(projectId));

        // Enrolled non-owner contributor receives the project
        mockMvc.perform(get("/api/v1/projects/developers/{id}", contributorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(projectId));

        mockMvc.perform(get("/api/v1/projects/developers/{id}", idleDevId))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        mockMvc.perform(get("/api/v1/projects/developers/{id}", 99999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/{id}", 99999999L))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/developers/{id}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeProjectCount").value(1));
    }

    @Test
    void searchProjectsBySkill_allowsSameTitleForOwner_andValidatesRelationships() throws Exception {
        long ownerId = createDeveloper("Search Owner", "searchowner." + shortUid() + "@devconnect.test");
        String skillName = "ProjFastAPI-" + shortUid();
        Skill fastApiSkill = createSkill(skillName, "Framework");
        String sharedTitle = "Shared Project " + shortUid();

        String firstPayload = String.format("""
                {
                  "projectTitle": "%s",
                  "description": "First semantic search service",
                  "ownerId": %d,
                  "githubUrl": "https://github.com/devconnect/ai-search-1",
                  "techStackIds": [%d]
                }
                """, sharedTitle, ownerId, fastApiSkill.getId());

        MvcResult firstCreated = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstPayload))
                .andExpect(status().isCreated())
                .andReturn();
        createdProjectIds.add(objectMapper.readTree(firstCreated.getResponse().getContentAsString()).get("id").asLong());

        // No instructor constraint prohibits same title for the same owner
        String secondPayload = String.format("""
                {
                  "projectTitle": "%s",
                  "description": "Second project with same title",
                  "ownerId": %d
                }
                """, sharedTitle, ownerId);

        MvcResult secondCreated = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondPayload))
                .andExpect(status().isCreated())
                .andReturn();
        createdProjectIds.add(objectMapper.readTree(secondCreated.getResponse().getContentAsString()).get("id").asLong());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", skillName.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectTitle").value(sharedTitle));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "NoSuchProjectSkill-" + shortUid()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        // Invalid ownerId -> 400 Bad Request
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Orphan Project",
                                  "description": "Invalid owner",
                                  "ownerId": 99999999
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Invalid skill ID in techStackIds -> 400 Bad Request
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "projectTitle": "Bad Skill Project %s",
                                  "description": "Invalid techStackId",
                                  "ownerId": %d,
                                  "techStackIds": [99999999]
                                }
                                """, shortUid(), ownerId)))
                .andExpect(status().isBadRequest());

        // Missing/blank required fields -> 400 Bad Request
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "projectTitle": "   ",
                                  "description": "Missing title",
                                  "ownerId": %d
                                }
                                """, ownerId)))
                .andExpect(status().isBadRequest());

        // Oversized strings exceeding varchar(255) column capacity -> 400 Bad Request
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "projectTitle": "%s",
                                  "description": "Valid description",
                                  "ownerId": %d
                                }
                                """, "t".repeat(256), ownerId)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("""
                                {
                                  "projectTitle": "Oversized Desc Project",
                                  "description": "%s",
                                  "ownerId": %d
                                }
                                """, "d".repeat(256), ownerId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void putAndPatchProject_preservesIdCreatedAtExistingMembersAndHandlesNulls() throws Exception {
        long dev1 = createDeveloper("Put Dev One", "projdev1." + shortUid() + "@devconnect.test");
        long dev2 = createDeveloper("Put Dev Two", "projdev2." + shortUid() + "@devconnect.test");
        long memberDev = createDeveloper("Enrolled Member", "projmember." + shortUid() + "@devconnect.test");
        Skill skillA = createSkill("ProjGo-" + shortUid(), "Language");
        Skill skillB = createSkill("ProjDocker-" + shortUid(), "DevOps");

        String createPayload = String.format("""
                {
                  "projectTitle": "Initial Title %s",
                  "description": "Initial description",
                  "ownerId": %d,
                  "githubUrl": "https://github.com/devconnect/initial-%s",
                  "techStackIds": [%d]
                }
                """, shortUid(), dev1, shortUid(), skillA.getId());

        MvcResult created = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode createdJson = objectMapper.readTree(created.getResponse().getContentAsString());
        long projectId = createdJson.get("id").asLong();
        createdProjectIds.add(projectId);
        String originalCreatedAt = createdJson.get("createdAt").asString();

        // Attach enrolled member via DB fixture; PUT and PATCH must not delete it
        enrollMemberFixture(projectId, memberDev, ProjectMemberRole.MENTOR);

        String replacedTitle = "Replaced Title " + shortUid();
        String replacedGithub = "https://github.com/devconnect/replaced-" + shortUid();
        String putPayload = String.format("""
                {
                  "projectTitle": "%s",
                  "description": "Replaced description",
                  "ownerId": %d,
                  "githubUrl": "%s",
                  "techStackIds": [%d]
                }
                """, replacedTitle, dev2, replacedGithub, skillB.getId());

        MvcResult putResult = mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.projectTitle").value(replacedTitle))
                .andExpect(jsonPath("$.ownerId").value(dev2))
                .andExpect(jsonPath("$.techStack", contains(skillB.getName())))
                .andReturn();
        String putCreatedAt = objectMapper.readTree(putResult.getResponse().getContentAsString())
                .get("createdAt").asString();
        assertTrue(Math.abs(Duration.between(
                LocalDateTime.parse(originalCreatedAt), LocalDateTime.parse(putCreatedAt)).toMillis()) <= 1);

        // PATCH description only -> omitted fields stay unchanged
        MvcResult patch1 = mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"Patched description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(projectId))
                .andExpect(jsonPath("$.projectTitle").value(replacedTitle))
                .andExpect(jsonPath("$.description").value("Patched description"))
                .andExpect(jsonPath("$.githubUrl").value(replacedGithub))
                .andExpect(jsonPath("$.ownerId").value(dev2))
                .andExpect(jsonPath("$.techStack", contains(skillB.getName())))
                .andReturn();
        String patchCreatedAt = objectMapper.readTree(patch1.getResponse().getContentAsString())
                .get("createdAt").asString();
        assertTrue(Math.abs(Duration.between(
                LocalDateTime.parse(originalCreatedAt), LocalDateTime.parse(patchCreatedAt)).toMillis()) <= 1);

        // Existing ProjectMember enrollment must survive PUT and PATCH
        assertEquals(1L, countProjectMembers(projectId));
        mockMvc.perform(get("/api/v1/projects/developers/{id}", memberDev))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(projectId));

        // Explicit null on optional fields clears them
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"githubUrl\": null, \"techStackIds\": null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.techStack", empty()));

        // Explicit null or blank on required fields -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectTitle\": null}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\": \"   \"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerId\": null}"))
                .andExpect(status().isBadRequest());

        // Oversized PUT/PATCH fields exceeding varchar(255) -> 400 Bad Request
        String oversizedUrlPut = String.format("""
                {
                  "projectTitle": "Valid PUT Title",
                  "description": "Valid PUT description",
                  "ownerId": %d,
                  "githubUrl": "%s"
                }
                """, dev2, "https://github.com/devconnect/" + "g".repeat(240));
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(oversizedUrlPut))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"description\": \"%s\"}", "p".repeat(256))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/projects/{id}", 99999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isNotFound());
    }

    private void enrollMemberFixture(Long projectId, Long developerId, ProjectMemberRole role) {
        transactionTemplate.executeWithoutResult(status -> {
            Project projectRef = entityManager.getReference(Project.class, projectId);
            Developer developerRef = entityManager.getReference(Developer.class, developerId);
            entityManager.persist(new ProjectMember(developerRef, projectRef, role));
        });
    }

    private long countProjectMembers(Long projectId) {
        Long count = transactionTemplate.execute(status -> entityManager.createQuery(
                        "SELECT COUNT(pm) FROM ProjectMember pm WHERE pm.project.projectId = :projectId", Long.class)
                .setParameter("projectId", projectId)
                .getSingleResult());
        return count == null ? 0L : count;
    }

    private long createDeveloper(String name, String email) throws Exception {
        String payload = String.format("""
                {
                  "name": "%s",
                  "email": "%s",
                  "phoneNumber": "%s",
                  "bio": "Developer bio",
                  "yearsOfExperience": 2.5
                }
                """, name, email, uniquePhone());

        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        createdDeveloperIds.add(id);
        return id;
    }

    private Skill createSkill(String name, String category) {
        Skill saved = skillRepository.save(new Skill(name, category));
        createdSkillIds.add(saved.getId());
        return saved;
    }

    private String shortUid() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String uniquePhone() {
        long digits = Math.abs(UUID.randomUUID().getMostSignificantBits()) % 9_000_000_000L + 1_000_000_000L;
        return "+91" + digits;
    }
}
