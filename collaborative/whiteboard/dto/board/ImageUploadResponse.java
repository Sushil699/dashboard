package com.collaborative.whiteboard.dto.board;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Public URL path to embed in canvas JSON as an IMAGE element { src}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadResponse {

    private String url;
    private String originalFilename;
    private long sizeBytes;
}
