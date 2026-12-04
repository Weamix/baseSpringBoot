package com.basespringboot.service;

import com.basespringboot.dto.PostDto;
import com.basespringboot.entity.Post;
import com.basespringboot.entity.User;
import com.basespringboot.repository.PostRepository;
import com.basespringboot.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    void createPost_shouldSavePostWithAuthor_whenValid() {
        PostDto dto = new PostDto();
        dto.setContent("Bonjour l'équipe");
        dto.setUserId(1L);

        User author = new User();
        author.setId(1L);
        author.setUsername("theo.duriez");

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post created = postService.createPost(dto);

        assertNotNull(created);
        assertEquals("Bonjour l'équipe", created.getContent());
        assertEquals(author, created.getAuthor());
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void createPost_shouldThrowBadRequest_whenContentIsBlank() {
        PostDto dto = new PostDto();
        dto.setContent("   ");
        dto.setUserId(1L);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> postService.createPost(dto)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(postRepository, never()).save(any());
    }

    @Test
    void createPost_shouldThrowNotFound_whenAuthorDoesNotExist() {
        PostDto dto = new PostDto();
        dto.setContent("Salut");
        dto.setUserId(99L);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> postService.createPost(dto)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(postRepository, never()).save(any());
    }

    @Test
    void getAllPosts_shouldReturnPosts() {
        when(postRepository.findAll()).thenReturn(List.of(new Post()));

        List<Post> posts = postService.getAllPosts();

        assertEquals(1, posts.size());
        verify(postRepository).findAll();
    }

    @Test
    void getPostById_shouldThrowNotFound_whenPostDoesNotExist() {
        when(postRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> postService.getPostById(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deletePost_shouldDeleteExistingPost() {
        Post post = new Post();
        post.setId(1L);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        postService.deletePost(1L);

        verify(postRepository).delete(post);
    }
}