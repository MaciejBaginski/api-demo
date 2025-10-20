package com.codetask.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class ProjectIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("project_db")
            .withUsername("test")
            .withPassword("test");

    private static WireMockServer wireMockServer;

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("employee.service.url", () -> "http://localhost:" + wireMockServer.port() + "/employees");
    }

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(0); // auto-assign port
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        if (wireMockServer != null) wireMockServer.stop();
    }

    @Test
    void shouldReturnProjectWithEmployees() throws Exception {
        //Record is: (1002, 'Project Echo'), with employees ids: 101, 104
        wireMockServer.stubFor(WireMock.get("/employees/101")
                .willReturn(okJson("""
                        {
                            "id":101,
                            "name":"John",
                            "surname":"Doe",
                            "hiringDate":"2021-11-09",
                            "role":"Developer"
                        }
                        """)));
        wireMockServer.stubFor(WireMock.get("/employees/104")
                .willReturn(okJson("""
                        {
                            "id":104,
                            "name":"Jane",
                            "surname":"Smith",
                            "hiringDate": "2020-10-06",
                            "role":"Manager"
                        }
                        """)));

        mockMvc.perform(get("/projects/{projectId}", 1002).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                            "id":1002,
                            "name":"Project Echo",
                            "employees": [
                                {
                                   "id": 101,
                                   "name": "John",
                                   "surname": "Doe",
                                   "hiringDate": "2021-11-09",
                                   "role": "Developer"
                                },
                                {
                                    "id":104,
                                    "name":"Jane",
                                    "surname":"Smith",
                                    "hiringDate": "2020-10-06",
                                    "role":"Manager"
                                }
                            ]
                        }
                        """));
    }

    @Test
    void shouldHandleExternalServiceError() throws Exception {
        wireMockServer.stubFor(WireMock.get("/employees/101").willReturn(serverError()));
        wireMockServer.stubFor(WireMock.get("/employees/104")
                .willReturn(okJson("""
                        {
                            "id":104,
                            "name":"Jane",
                            "surname":"Smith",
                            "hiringDate": "2020-10-06",
                            "role":"Manager"
                        }
                        """)));

        mockMvc.perform(get("/projects/{projectId}", 1002L))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Error happened when trying to fetch data from external service"))
                .andExpect(jsonPath("$.requestedId").value(1002L))
                .andExpect(jsonPath("$.details").value("Some employee data could not be retrieved for requested project"));
    }

    @Test
    void shouldHandleMissingProject() throws Exception {
        mockMvc.perform(get("/projects/{projectId}", 0L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Project not found"))
                .andExpect(jsonPath("$.requestedId").value(0));
    }
}
