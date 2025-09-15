package com.metacoding.springelastic.user;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

@Data
@Document(indexName = "users")
public class User {

    @Id
    private String id;
    private String name;
    private int age;

    // 생성자, getter, setter 생략없이 작성
}