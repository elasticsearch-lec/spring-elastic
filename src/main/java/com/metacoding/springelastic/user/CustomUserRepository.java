package com.metacoding.springelastic.user;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class CustomUserRepository {

    // Elasticsearch Java Client 인스턴스, 엘라스틱서치 서버와의 통신용
    private final ElasticsearchClient client;

    // 생성자를 통해 ElasticsearchClient 주입 (DI)
    public CustomUserRepository(ElasticsearchClient client) {
        this.client = client;
    }

    /**
     * 새로운 User 문서 저장 또는 기존 문서 업데이트
     *
     * @param user 저장할 User 도메인 객체
     * @return 저장 후 Elasticsearch에서 부여된 문서 ID가 셋팅된 User 객체
     * @throws IOException 네트워크 오류 또는 통신 실패시 발생 가능
     */
    public User save(User user) throws IOException {
        // 인덱스 API 호출, user 객체를 "users" 인덱스에 저장
        IndexResponse response = client.index(i -> i
                .index("users")       // 인덱스 명 지정
                .id(user.getId())     // 문서 ID가 null이면 자동 생성
                .document(user)       // 저장할 객체 JSON 변환해 전송
        );

        // 저장 결과로 생성된 문서 ID를 User 객체에 설정
        user.setId(response.id());

        return user;
    }

    /**
     * ID로 User 문서 조회
     *
     * @param id 조회할 문서 ID
     * @return User 도메인 객체, 존재하지 않으면 null
     * @throws IOException
     */
    public User findById(String id) throws IOException {
        // get API 호출해 인덱스 "users"에서 id 문서 조회
        return client.get(g -> g
                        .index("users")
                        .id(id), User.class)
                .source();
    }

    /**
     * ID 기반 문서 삭제
     *
     * @param id 삭제할 문서 ID
     * @return 삭제 성공시 true, 아니면 false
     * @throws IOException
     */
    public boolean deleteById(String id) throws IOException {
        return client.delete(d -> d
                        .index("users")
                        .id(id))
                .result()
                .name()
                .equalsIgnoreCase("deleted");
    }

    /**
     * 모든 User 문서 조회 (match_all 쿼리 사용)
     *
     * @return User 객체 리스트
     * @throws IOException
     */
    public List<User> findAll() throws IOException {
        // 검색 API 호출, match_all 쿼리로 모든 문서 조회
        SearchResponse<User> response = client.search(s -> s
                        .index("users")                // 인덱스 지정
                        .query(q -> q.matchAll(m -> m)),  // match_all 쿼리 지정
                User.class);                  // 반환 타입 지정

        // 반환된 SearchHits에서 User 객체만 추출해 리스트로 변환
        return response.hits().hits().stream()
                .map(hit -> hit.source())  // 각 hit에서 User 도메인 추출
                .collect(Collectors.toList());
    }

    /**
     * name 필드에 대해 키워드 검색 (match 쿼리)
     *
     * @param keyword 검색어
     * @return 일치하는 User 리스트
     * @throws IOException
     */
    public List<User> searchByNameKeyword(String keyword) throws IOException {
        // match 쿼리 사용해 name 필드에 keyword 포함하는 문서 검색
        SearchResponse<User> response = client.search(s -> s
                        .index("users")                    // 인덱스 지정
                        .query(q -> q
                                .match(m -> m
                                        .field("name")    // 키워드 검색 대상 필드
                                        .query(keyword)   // 검색어
                                )),
                User.class);

        // 검색된 결과에서 User 객체 리스트로 변환해 반환
        return response.hits().hits().stream()
                .map(hit -> hit.source())
                .collect(Collectors.toList());
    }
}
