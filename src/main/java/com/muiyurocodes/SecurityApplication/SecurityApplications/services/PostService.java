package com.muiyurocodes.SecurityApplication.SecurityApplications.services;

import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.PostDTO;

import java.util.List;

public interface PostService {
    List<PostDTO> getAllPosts();

    PostDTO getPostById(Long postId);

    PostDTO createNewPost(PostDTO inputPost);
}
