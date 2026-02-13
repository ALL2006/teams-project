package com.teams.usermanagement.query;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Pagination Query Base Class
 *
 * @author Teams
 * @since 1.0.0
 */
@Data
public class PageQuery implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Current page number (default: 1)
     */
    private Long current = 1L;

    /**
     * Page size (default: 10)
     */
    private Long size = 10L;

    /**
     * Sort field
     */
    private String sortField;

    /**
     * Sort order (asc/desc)
     */
    private String sortOrder;

    /**
     * Get offset
     */
    public long getOffset() {
        return (this.current - 1) * this.size;
    }
}
