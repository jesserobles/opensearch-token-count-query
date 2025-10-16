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
       { "match_phrase": { "title": "wi-fi router" } },
       {
         "token_count": {
           "field": "title.length",
           "text": "wi-fi router",
           "operator": "eq"
         }
       }
     ]
   }
 }
}
```

**Note:** For consistent scoring, it's recommended to use token count queries in a `filter` context rather than `must` context, as shown above.

## Query Parameters

The `token_count` query supports the following parameters:

- **`field`** (required): The token_count field to query against
- **`text`** (required): The text to analyze for token counting
- **`operator`** (optional, default: `eq`): The comparison operator to use:
  - `eq`: Equal to the token count
  - `gt`: Greater than the token count
  - `lt`: Less than the token count
  - `gte`: Greater than or equal to the token count
  - `lte`: Less than or equal to the token count
- **`analyzer`** (optional): The analyzer to use. If not specified, uses the analyzer from the parent field
- **`enable_position_increments`** (optional, default: `true`): Whether to count token positions or raw tokens
  - `true`: Counts positions (recommended). Properly handles synonyms and stop words
  - `false`: Counts raw tokens (legacy behavior, not recommended)
  - **Default behavior**: If not specified, the plugin automatically reads this setting from the field mapping. If the field is a `token_count` field, it uses the field's `enable_position_increments` setting. Otherwise, defaults to `true`
  - You can explicitly set this parameter to override the field's setting

### Example with `enable_position_increments`

The plugin automatically reads the `enable_position_increments` setting from the field mapping. For example, if your field mapping has `enable_position_increments: false`:

```json
PUT my_index
{
  "mappings": {
    "properties": {
      "content": {
        "type": "text",
        "fields": {
          "token_count": {
            "type": "token_count",
            "analyzer": "standard",
            "enable_position_increments": false
          }
        }
      }
    }
  }
}
```

The query will automatically use the same setting from the field mapping:

```json
GET my_index/_search
{
  "query": {
    "token_count": {
      "field": "content.token_count",
      "text": "search query text",
      "operator": "eq"
    }
  }
}
```

Or you can explicitly override it:

```json
GET my_index/_search
{
  "query": {
    "token_count": {
      "field": "content.token_count",
      "text": "search query text",
      "operator": "eq",
      "enable_position_increments": true
    }
  }
}
```

## License


This code is licensed under the Apache 2.0 License. See [LICENSE.txt](LICENSE.txt).


## Copyright


Copyright OpenSearch Contributors. See [NOTICE](NOTICE.txt) for details.
