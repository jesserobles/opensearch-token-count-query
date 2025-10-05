# OpenSearch Token Count Query Plugin

An OpenSearch plugin that implements a new `token_count` query for server-side text analysis.

This plugin is based on opensearch’s [token_count](https://docs.opensearch.org/latest/field-types/supported-field-types/token-count/) data type, and extends it to queries.

## Quick Example

```json
PUT token_count_test
{
  "mappings": {
    "properties": {
      "title": {
        "type": "text",
        "fields": {
          "length": {
            "type": "token_count",
            "analyzer": "standard"
          }
        }
      }
    }
  }
}

PUT token_count_test/_doc/1
{
  "title": "Wi-fi router"
}

PUT token_count_test/_doc/2
{
  "title": "Wi-fi router under $150"
}

```

Without this plugin, you would need to either tokenize the text on the client side or make an API call to the `_analyze` endpoint to calculate the correct number of tokens and pass them to the query. The query below is ambiguous in that it will be tokenized differently depending on the analyzer (i.e., `["wi", "fi", "router"]` vs `["wi-fi", "router"]`):

```json
GET token_count_test/_search
{
 "query": {
   "bool": {
     "must": [
       { "match_phrase": { "title": "wi-fi router" } },
       { "term": { "title.length": 2 } }
     ]
   }
 }
}
```

With this plugin, no client-side processing is required. Just pass the text into the `token_count` query:

```json
GET token_count_test/_search
{
 "query": {
   "bool": {
     "must": [
       { "match_phrase": { "title": "brown fox" } },
       {
         "token_count": {
           "field": "title.length",
           "text": "brown fox",
           "operator": "eq"
         }
       }
     ]
   }
 }
}
```

The plugin translates token count queries into Lucene `IntPoint` range queries, so the following operators can be used:


- `eq`: `IntPoint.newExactQuery()`
- `gt`: `IntPoint.newRangeQuery(count + 1, MAX_VALUE)`
- `lt`: `IntPoint.newRangeQuery(MIN_VALUE, count - 1)`
- `gte`: `IntPoint.newRangeQuery(count, MAX_VALUE)`
- `lte`: `IntPoint.newRangeQuery(MIN_VALUE, count)`


## License


This code is licensed under the Apache 2.0 License. See [LICENSE.txt](LICENSE.txt).


## Copyright


Copyright OpenSearch Contributors. See [NOTICE](NOTICE.txt) for details.
