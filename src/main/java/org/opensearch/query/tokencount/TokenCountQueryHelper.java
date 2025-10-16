/*
 * SPDX-License-Identifier: Apache-2.0
 *
 * The OpenSearch Contributors require contributions made to
 * this file be licensed under the Apache-2.0 license or a
 * compatible open source license.
 */
package org.opensearch.query.tokencount;

import org.apache.lucene.document.IntPoint;
import org.apache.lucene.search.Query;
import org.opensearch.index.mapper.MappedFieldType;
import org.opensearch.index.query.QueryShardContext;

import java.io.IOException;

/**
 * Helper class for creating Lucene queries based on token count comparisons.
 */
public class TokenCountQueryHelper {

    /**
     * Creates a Lucene query for the given field, token count, and operator.
     * Uses the field type's termQuery or rangeQuery methods to ensure consistent
     * scoring behavior with standard numeric field queries.
     *
     * @param fieldName The field to query
     * @param tokenCount The token count to compare against
     * @param operator The comparison operator
     * @param context The query shard context
     * @return A Lucene query
     */
    public static Query createQuery(String fieldName, int tokenCount, TokenCountQueryBuilder.Operator operator, QueryShardContext context) throws IOException {
        MappedFieldType fieldType = context.getMapperService().fieldType(fieldName);

        if (fieldType == null) {
            // Field doesn't exist, use IntPoint as fallback
            return createIntPointQuery(fieldName, tokenCount, operator);
        }

        // Use the field type's query methods which handle scoring correctly
        switch (operator) {
            case EQ:
                // For equality, use termQuery which behaves like term queries
                return fieldType.termQuery(tokenCount, context);
            case GT:
                return fieldType.rangeQuery(tokenCount, null, false, false, null, null, null, context);
            case LT:
                return fieldType.rangeQuery(null, tokenCount, false, false, null, null, null, context);
            case GTE:
                return fieldType.rangeQuery(tokenCount, null, true, false, null, null, null, context);
            case LTE:
                return fieldType.rangeQuery(null, tokenCount, false, true, null, null, null, context);
            default:
                throw new IllegalArgumentException("Unknown operator: " + operator);
        }
    }

    private static Query createIntPointQuery(String fieldName, int tokenCount, TokenCountQueryBuilder.Operator operator) {
        switch (operator) {
            case EQ:
                return IntPoint.newExactQuery(fieldName, tokenCount);
            case GT:
                return IntPoint.newRangeQuery(fieldName, tokenCount + 1, Integer.MAX_VALUE);
            case LT:
                return IntPoint.newRangeQuery(fieldName, Integer.MIN_VALUE, tokenCount - 1);
            case GTE:
                return IntPoint.newRangeQuery(fieldName, tokenCount, Integer.MAX_VALUE);
            case LTE:
                return IntPoint.newRangeQuery(fieldName, Integer.MIN_VALUE, tokenCount);
            default:
                throw new IllegalArgumentException("Unknown operator: " + operator);
        }
    }
}
