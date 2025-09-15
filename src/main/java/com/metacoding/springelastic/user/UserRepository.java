package com.metacoding.springelastic.user;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends ElasticsearchRepository<User, String> {
    // 기본 CRUD 메서드 제공, 필요시 커스텀 메서드 선언 가능
}