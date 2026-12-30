package com.projects.complaintManagementSystem.dto.response.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Standard paginated response envelope wrapping page items and metadata")
public class PagedResponse<T> {

    @Schema(description = "Page content items")
    private List<T> content;

    @Schema(description = "Pagination metadata (number, size, totalElements, totalPages, first, last, empty)")
    private PageMetadataDto page;

    public static <T> PagedResponse<T> from(Page<T> springPage) {
        return PagedResponse.<T>builder()
                .content(springPage.getContent())
                .page(PageMetadataDto.from(springPage))
                .build();
    }
}
