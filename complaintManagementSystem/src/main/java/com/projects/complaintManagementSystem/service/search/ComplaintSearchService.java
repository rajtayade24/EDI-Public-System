package com.projects.complaintManagementSystem.service.search;

import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintSearchResultDto;
import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import com.projects.complaintManagementSystem.repository.search.ComplaintSearchRepository;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintSearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final ComplaintSearchRepository complaintSearchRepository;

    public Page<ComplaintSearchResultDto> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return Page.empty(pageable);
        }

        String q = keyword.trim();

        NativeQuery query = NativeQuery.builder()
                .withQuery(elasticQuery -> elasticQuery.multiMatch(multiMatch -> multiMatch
                        .query(q)
                        .fields(
                                "complaintId^8",
                                "title^6",
                                "description^4",
                                "category^4",
                                "status^3",
                                "priority^3",
                                "citizenName^4",
                                "departmentName^4",
                                "department^3",
                                "officerName^4",
                                "locationHint^2"
                        )
                        .operator(Operator.Or)
                        .fuzziness("AUTO")
                ))
                .withPageable(pageable)
                .build();

        SearchHits<ComplaintSearchDocument> hits =
                elasticsearchOperations.search(query, ComplaintSearchDocument.class);

        List<ComplaintSearchResultDto> content = hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .map(ComplaintSearchResultDto::from)
                .toList();

        return new PageImpl<>(content, pageable, hits.getTotalHits());
    }

    public void indexComplaint(ComplaintSearchDocument document) {
        complaintSearchRepository.save(document);
    }

    public void deleteByComplaintDbId(Long complaintDbId) {
        complaintSearchRepository.findById(complaintDbId.toString())
                .ifPresent(complaintSearchRepository::delete);
    }

    public void saveAll(List<ComplaintSearchDocument> documents) {
        complaintSearchRepository.saveAll(documents);
    }
}