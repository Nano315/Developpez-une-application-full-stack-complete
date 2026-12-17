package com.openclassrooms.mddapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.openclassrooms.mddapi.model.Comment;
import com.openclassrooms.mddapi.model.Post;
import com.openclassrooms.mddapi.model.Topic;
import com.openclassrooms.mddapi.model.User;
import com.openclassrooms.mddapi.repository.CommentRepository;
import com.openclassrooms.mddapi.repository.PostRepository;
import com.openclassrooms.mddapi.repository.TopicRepository;
import com.openclassrooms.mddapi.repository.UserRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MddApiApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private TopicRepository topicRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private CommentRepository commentRepository;

	@Test
	void shouldListTheTopicsInsertedAtStartup() throws Exception {
		mockMvc.perform(get("/api/topics").with(jwt()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(8))
				.andExpect(jsonPath("$[6].name").value("Bases de données"));
	}

	@Test
	void shouldSaveACommentedPostAndItsSubscribedAuthor() {
		Topic topic = topicRepository.findById(1L).orElseThrow();

		User author = new User();
		author.setUsername("dave");
		author.setEmail("dave@example.com");
		author.setPassword("hash");
		author.getSubscriptions().add(topic);
		userRepository.save(author);

		Post post = new Post();
		post.setTopic(topic);
		post.setAuthor(author);
		post.setTitle("Title");
		post.setContent("Content");
		postRepository.save(post);

		Comment comment = new Comment();
		comment.setPost(post);
		comment.setAuthor(author);
		comment.setContent("Comment");
		commentRepository.save(comment);

		entityManager.flush();
		entityManager.clear();

		Comment saved = commentRepository.findById(comment.getId()).orElseThrow();
		assertThat(saved.getCreatedAt()).isNotNull();
		assertThat(saved.getPost().getCreatedAt()).isNotNull();
		assertThat(saved.getPost().getAuthor().getSubscriptions()).extracting(Topic::getName).containsExactly("Java");
	}

}
