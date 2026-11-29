package com.example.student_service;

import com.example.student_service.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class StudentServiceApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private StudentRepository repository;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
		repository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void crudFlowAndErrorHandlingWork() throws Exception {
		String createBody = """
				{
				  "name": "Alice",
				  "email": "alice@example.com",
				  "phone": "01700000001"
				}
				""";

		mockMvc.perform(post("/api/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content(createBody))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Alice"))
				.andExpect(jsonPath("$.email").value("alice@example.com"));

		Long id = repository.findByEmail("alice@example.com").orElseThrow().getId();

		mockMvc.perform(get("/api/student"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));

		mockMvc.perform(get("/api/student/{id}", id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Alice"));

		// Duplicate email should return 409 Conflict
		mockMvc.perform(post("/api/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Bob",
								  "email": "alice@example.com",
								  "phone": "01700000002"
								}
								"""))
				.andExpect(status().isConflict());

		// Updating the same student keeping its own email/phone should succeed via PUT
		mockMvc.perform(put("/api/student/{id}", id)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Alice Updated",
								  "email": "alice@example.com",
								  "phone": "01700000001"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Alice Updated"));

		// Invalid input should return 400 Bad Request with field errors
		mockMvc.perform(post("/api/student")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "",
								  "email": "not-an-email",
								  "phone": ""
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.name").exists())
				.andExpect(jsonPath("$.errors.email").exists())
				.andExpect(jsonPath("$.errors.phone").exists());

		mockMvc.perform(delete("/api/student/{id}", id))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/student/{id}", id))
				.andExpect(status().isNotFound());
	}
}
